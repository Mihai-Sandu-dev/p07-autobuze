package ro.autobuze.schedule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.autobuze.gtfs.FeedImported;

/**
 * Stația din aplicație a unui rând din stops.txt (D-031). Feed-ul Tursib nu are
 * {@code parent_station} (Q-019), deci stația = rândurile cu același nume aflate la cel mult 150 m
 * de rândul cerut. Poziția stației e media rândurilor ei (C-002).
 */
@Repository
public class Stations {

    /** Fiecare rând cu vecinii lui (inclusiv el însuși): același nume, la cel mult 150 m (D-031). */
    private static final String SQL = """
            select x.stop_id as key, s.stop_id, x.stop_name, s.stop_lat, s.stop_lon
            from stops x
            join stops s on s.feed_version_id = x.feed_version_id
                        and s.stop_name = x.stop_name
                        and ST_DWithin(s.geog, x.geog, 150)
            where x.feed_version_id = ?
            order by x.stop_id, s.stop_id""";

    private record Row(String stopId, String name, double lat, double lon) {
    }

    private final JdbcTemplate jdbc;
    /** Stația fiecărui rând, în memorie per versiune, golită la import (D-066). */
    private final PerFeedVersion<Map<String, StationBoard.Station>> byStop = new PerFeedVersion<>();

    public Stations(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Stația lui {@code stopId} în versiunea {@code feedVersionId}; gol dacă rândul nu există. */
    public Optional<StationBoard.Station> of(long feedVersionId, String stopId) {
        return Optional.ofNullable(byStop.get(feedVersionId, this::load).get(stopId));
    }

    @EventListener
    void clear(FeedImported imported) {
        byStop.clear();
    }

    private Map<String, StationBoard.Station> load(long feedVersionId) {
        Map<String, List<Row>> rows = new LinkedHashMap<>();
        jdbc.query(SQL, rs -> {
            rows.computeIfAbsent(rs.getString(1), k -> new ArrayList<>())
                    .add(new Row(rs.getString(2), rs.getString(3), rs.getDouble(4), rs.getDouble(5)));
        }, feedVersionId);
        Map<String, StationBoard.Station> stations = new HashMap<>();
        rows.forEach((key, members) -> stations.put(key, new StationBoard.Station(members.get(0).name(),
                members.stream().map(Row::stopId).toList(),
                members.stream().mapToDouble(Row::lat).average().orElseThrow(),
                members.stream().mapToDouble(Row::lon).average().orElseThrow())));
        return stations;
    }
}
