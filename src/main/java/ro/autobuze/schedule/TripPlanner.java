package ro.autobuze.schedule;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Planificatorul (twist 3): de la o stație la alta, cu cel mult un transfer (D-002, D-012, D-013,
 * D-033, D-064). Nu citește toate cursele (D-063): pentru fiecare zi de serviciu care atinge fereastra,
 * doar cursele care pleacă din stația de plecare, cu opririle de după, și cele care ajung în stația
 * de sosire, cu opririle de dinainte, pe indecși; perechile de transfer vin precalculate din
 * {@code stop_transfers}. Combinarea e în {@link Itineraries}.
 */
@Service
public class TripPlanner {

    /** O cerere greșită: câmpul ({@code de}, {@code la}, {@code data} sau {@code ora}) și mesajul (D-065). */
    public static class PlanException extends RuntimeException {
        private final String field;

        public PlanException(String field, String message) {
            super(message);
            this.field = field;
        }

        public String field() {
            return field;
        }
    }

    /** Cursele care pleacă din stația de plecare în fereastră, cu oprirea de urcare și cele de după. */
    private static final String FROM_ORIGIN = """
            select o.trip_id, o.stop_sequence as key_sequence, st.stop_id, s.stop_name, st.stop_sequence,
                   st.arrival_sec, st.departure_sec, r.route_short_name, r.route_color, r.route_text_color,
                   t.trip_headsign
            from stop_times o
            join trips t on t.feed_version_id = o.feed_version_id and t.trip_id = o.trip_id
            join routes r on r.feed_version_id = t.feed_version_id and r.route_id = t.route_id
            join stop_times st on st.feed_version_id = o.feed_version_id and st.trip_id = o.trip_id
                              and st.stop_sequence >= o.stop_sequence
            join stops s on s.feed_version_id = st.feed_version_id and s.stop_id = st.stop_id
            where o.feed_version_id = :fv
              and o.stop_id in (:stops)
              and o.departure_sec >= :from and o.departure_sec < :until
              and t.service_id in (:services)
            order by o.trip_id, o.stop_sequence, st.stop_sequence""";

    /** Cursele care ajung în stația de sosire în fereastră, cu opririle de dinainte și coborârea. */
    private static final String TO_DESTINATION = """
            select d.trip_id, d.stop_sequence as key_sequence, st.stop_id, s.stop_name, st.stop_sequence,
                   st.arrival_sec, st.departure_sec, r.route_short_name, r.route_color, r.route_text_color,
                   t.trip_headsign
            from stop_times d
            join trips t on t.feed_version_id = d.feed_version_id and t.trip_id = d.trip_id
            join routes r on r.feed_version_id = t.feed_version_id and r.route_id = t.route_id
            join stop_times st on st.feed_version_id = d.feed_version_id and st.trip_id = d.trip_id
                              and st.stop_sequence <= d.stop_sequence
            join stops s on s.feed_version_id = st.feed_version_id and s.stop_id = st.stop_id
            where d.feed_version_id = :fv
              and d.stop_id in (:stops)
              and d.departure_sec >= :from and d.departure_sec < :until
              and t.service_id in (:services)
            order by d.trip_id, d.stop_sequence, st.stop_sequence""";

    private static final String TRANSFERS = """
            select from_stop_id, to_stop_id, distance_m from stop_transfers
            where feed_version_id = :fv and from_stop_id in (:from) and to_stop_id in (:to)""";

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.of("ro"));

    private final NamedParameterJdbcTemplate jdbc;
    private final ServiceCalendar calendar;
    private final Stations stations;

    public TripPlanner(NamedParameterJdbcTemplate jdbc, ServiceCalendar calendar, Stations stations) {
        this.jdbc = jdbc;
        this.calendar = calendar;
        this.stations = stations;
    }

    /**
     * Primele 3 itinerarii de la {@code fromStopId} la {@code toStopId} (orice {@code stop_id} al
     * stației, D-031), plecând de la {@code at}.
     *
     * @throws PlanException pentru o stație necunoscută, aceeași stație de două ori sau o dată în
     *         afara perioadei de valabilitate a feed-ului (D-033)
     */
    public Plan plan(String fromStopId, String toStopId, LocalDateTime at) {
        String dayLabel = calendar.dayLabel(at.toLocalDate());
        Optional<Long> active = calendar.activeFeedVersion();
        if (active.isEmpty()) {
            return new Plan(null, null, at, dayLabel, false, List.of());
        }
        long fv = active.get();
        StationBoard.Station from = station(fv, fromStopId, "de");
        StationBoard.Station to = station(fv, toStopId, "la");
        if (from.stopIds().equals(to.stopIds())) {
            throw new PlanException("la", "Alege două stații diferite.");
        }
        ServiceCalendar.Validity validity = calendar.validity(fv);
        if (!validity.contains(at.toLocalDate())) {
            throw new PlanException("data", outsideValidity(validity));
        }

        // D-064: de la ora aleasă până la sfârșitul zilei următoare
        LocalDateTime until = at.toLocalDate().plusDays(2).atStartOfDay();
        List<Itineraries.Run> fromOrigin = new ArrayList<>();
        List<Itineraries.Run> toDestination = new ArrayList<>();
        for (LocalDate day = at.toLocalDate().minusDays(1); day.isBefore(until.toLocalDate()); day = day.plusDays(1)) {
            Set<String> services = calendar.activeServices(fv, day);
            if (services.isEmpty()) {
                continue;
            }
            fromOrigin.addAll(runs(FROM_ORIGIN, fv, from.stopIds(), services, day, at, until));
            toDestination.addAll(runs(TO_DESTINATION, fv, to.stopIds(), services, day, at, until));
        }
        Map<String, Map<String, Double>> walk = transfers(fv, fromOrigin, toDestination);
        List<Plan.Itinerary> itineraries = Itineraries.best(fromOrigin, new HashSet<>(to.stopIds()), toDestination,
                walk, at.toLocalDate());
        return new Plan(place(from), place(to), at, dayLabel, true, itineraries);
    }

    /** „Alege o dată între 1 noiembrie 2026 și 30 iunie 2027.” (D-065) */
    public static String outsideValidity(ServiceCalendar.Validity validity) {
        return "Alege o dată între " + validity.first().format(DATE) + " și " + validity.last().format(DATE) + ".";
    }

    /** „Nu găsim stația „X”. Alege una din listă.” (D-065) */
    public static String unknownStation(String name) {
        return "Nu găsim stația „" + name + "”. Alege una din listă.";
    }

    private StationBoard.Station station(long fv, String stopId, String field) {
        return stations.of(fv, stopId).orElseThrow(() -> new PlanException(field, unknownStation(stopId)));
    }

    private static Plan.Place place(StationBoard.Station station) {
        return new Plan.Place(station.stopIds().get(0), station.name());
    }

    /**
     * Cursele unei zile de serviciu: orele din feed se adună la miezul nopții zilei (D-043, D-047), ca
     * în {@link Departures}. Fereastra e în secunde de la miezul nopții zilei de serviciu.
     */
    private List<Itineraries.Run> runs(String sql, long fv, Collection<String> stopIds, Set<String> services,
            LocalDate serviceDate, LocalDateTime from, LocalDateTime until) {
        LocalDateTime midnight = serviceDate.atStartOfDay();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("fv", fv)
                .addValue("stops", stopIds)
                .addValue("services", services)
                .addValue("from", Duration.between(midnight, from).toSeconds())
                .addValue("until", Duration.between(midnight, until).toSeconds());
        Map<String, Itineraries.Run> runs = new LinkedHashMap<>();
        jdbc.query(sql, params, rs -> {
            // aceeași cursă în altă zi de serviciu, sau urcată în alt rând al stației, e alt Run
            String key = rs.getString("trip_id") + "@" + serviceDate + "#" + rs.getInt("key_sequence");
            Itineraries.Run run = runs.get(key);
            if (run == null) {
                run = new Itineraries.Run(key, rs.getString("route_short_name"), rs.getString("trip_headsign"),
                        LineColors.of(rs.getString("route_color"), rs.getString("route_text_color")),
                        new ArrayList<>());
                runs.put(key, run);
            }
            Integer arrival = rs.getObject("arrival_sec", Integer.class);
            Integer departure = rs.getObject("departure_sec", Integer.class);
            if (arrival == null && departure == null) {
                return; // o oprire fără oră (GTFS o permite între punctele cu oră): nu se folosește
            }
            run.stops().add(new Itineraries.Stop(rs.getString("stop_id"), rs.getString("stop_name"),
                    rs.getInt("stop_sequence"),
                    midnight.plusSeconds(arrival != null ? arrival : departure),
                    midnight.plusSeconds(departure != null ? departure : arrival)));
        });
        // O cursă din stația de plecare fără oprire după urcare (sau spre sosire fără una înainte) nu ajută
        return runs.values().stream().filter(r -> r.stops().size() > 1).toList();
    }

    /** Perechile de transfer (D-063) dintre opririle primelor curse și cele ale celor de-a doua. */
    private Map<String, Map<String, Double>> transfers(long fv, List<Itineraries.Run> fromOrigin,
            List<Itineraries.Run> toDestination) {
        Set<String> from = new HashSet<>();
        fromOrigin.forEach(r -> r.stops().forEach(s -> from.add(s.stopId())));
        Set<String> to = new HashSet<>();
        toDestination.forEach(r -> r.stops().forEach(s -> to.add(s.stopId())));
        Map<String, Map<String, Double>> walk = new HashMap<>();
        if (from.isEmpty() || to.isEmpty()) {
            return walk;
        }
        jdbc.query(TRANSFERS, new MapSqlParameterSource().addValue("fv", fv).addValue("from", from).addValue("to", to),
                rs -> {
                    walk.computeIfAbsent(rs.getString("from_stop_id"), k -> new HashMap<>())
                            .put(rs.getString("to_stop_id"), rs.getDouble("distance_m"));
                });
        return walk;
    }
}
