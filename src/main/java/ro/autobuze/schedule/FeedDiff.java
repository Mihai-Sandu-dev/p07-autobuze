package ro.autobuze.schedule;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Raportul de diferențe (D-003, D-068), calculat la citire din cele două versiuni păstrate în DB (D-019): stații
 * noi și dispărute după {@code stop_id}; linie + capăt (D-051) noi, dispărute sau cu traseul cel mai des (șirul de
 * stații al celor mai multe curse, ca la D-060) schimbat.
 */
@Repository
public class FeedDiff {

    /** O linie + capăt din raport: {@code kind} e „nou”, „dispărut” sau „traseu schimbat”. */
    public record Route(String line, String headsign, String kind) {
    }

    /** Diferențele dintre versiunea activă și cea anterioară. */
    public record Report(long active, long previous, List<String> newStops, List<String> goneStops,
            List<Route> routes) {

        public boolean empty() {
            return newStops.isEmpty() && goneStops.isEmpty() && routes.isEmpty();
        }
    }

    private static final String STOPS = """
            select stop_name from stops a
            where a.feed_version_id = :in
              and not exists (select 1 from stops b where b.feed_version_id = :out and b.stop_id = a.stop_id)
            order by stop_name, stop_id""";

    /** Traseul cel mai des pe linie + capăt, în fiecare versiune; apoi ce diferă. */
    private static final String ROUTES = """
            with seq as (
              select t.feed_version_id as fv, r.route_short_name as line, coalesce(t.trip_headsign, '') as headsign,
                     string_agg(st.stop_id, '>' order by st.stop_sequence) as stops
              from trips t
              join routes r on r.feed_version_id = t.feed_version_id and r.route_id = t.route_id
              join stop_times st on st.feed_version_id = t.feed_version_id and st.trip_id = t.trip_id
              where t.feed_version_id in (:active, :previous)
              group by t.feed_version_id, r.route_short_name, t.trip_headsign, t.trip_id),
            top as (
              select distinct on (fv, line, headsign) fv, line, headsign, stops
              from (select fv, line, headsign, stops, count(*) as n from seq group by fv, line, headsign, stops) c
              order by fv, line, headsign, n desc, stops)
            select coalesce(a.line, b.line) as line, coalesce(a.headsign, b.headsign) as headsign,
                   case when b.stops is null then 'nou' when a.stops is null then 'dispărut' else 'traseu schimbat' end as kind
            from (select * from top where fv = :active) a
            full join (select * from top where fv = :previous) b on a.line = b.line and a.headsign = b.headsign
            where a.stops is distinct from b.stops
            order by 1, 2""";

    private final NamedParameterJdbcTemplate jdbc;

    public FeedDiff(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Gol dacă nu există versiune activă sau una anterioară. */
    public Optional<Report> latest() {
        List<Long> ids = jdbc.getJdbcTemplate().queryForList(
                "select id from feed_versions where id <= (select id from feed_versions where active)"
                        + " order by id desc limit 2", Long.class);
        if (ids.size() < 2) {
            return Optional.empty();
        }
        long active = ids.get(0);
        long previous = ids.get(1);
        MapSqlParameterSource p = new MapSqlParameterSource().addValue("active", active).addValue("previous", previous);
        List<String> added = jdbc.queryForList(STOPS, new MapSqlParameterSource().addValue("in", active)
                .addValue("out", previous), String.class);
        List<String> gone = jdbc.queryForList(STOPS, new MapSqlParameterSource().addValue("in", previous)
                .addValue("out", active), String.class);
        List<Route> routes = jdbc.query(ROUTES, p, (rs, n) -> new Route(rs.getString("line"), rs.getString("headsign"),
                rs.getString("kind")));
        return Optional.of(new Report(active, previous, added, gone, routes));
    }
}
