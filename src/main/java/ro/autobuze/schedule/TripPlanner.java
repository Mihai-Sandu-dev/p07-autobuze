package ro.autobuze.schedule;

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
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import ro.autobuze.gtfs.FeedImported;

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
            select v.day, o.trip_id, o.stop_sequence as key_sequence, st.stop_id, s.stop_name, st.stop_sequence,
                   st.arrival_sec, st.departure_sec, r.route_short_name, r.route_color, r.route_text_color,
                   t.trip_headsign
            from stop_times o
            join trips t on t.feed_version_id = o.feed_version_id and t.trip_id = o.trip_id
            join routes r on r.feed_version_id = t.feed_version_id and r.route_id = t.route_id
            join stop_times st on st.feed_version_id = o.feed_version_id and st.trip_id = o.trip_id
                              and st.stop_sequence >= o.stop_sequence
            join stops s on s.feed_version_id = st.feed_version_id and s.stop_id = st.stop_id
            join %s on v.service_id = t.service_id and o.departure_sec >= v.f and o.departure_sec < v.u
            where o.feed_version_id = :fv
              and o.stop_id in (:stops)
              and o.departure_sec >= :minFrom and o.departure_sec < :maxUntil
            order by v.day, o.trip_id, o.stop_sequence, st.stop_sequence""";

    /** Cursele care ajung în stația de sosire în fereastră, cu opririle de dinainte și coborârea. */
    private static final String TO_DESTINATION = """
            select v.day, d.trip_id, d.stop_sequence as key_sequence, st.stop_id, s.stop_name, st.stop_sequence,
                   st.arrival_sec, st.departure_sec, r.route_short_name, r.route_color, r.route_text_color,
                   t.trip_headsign
            from stop_times d
            join trips t on t.feed_version_id = d.feed_version_id and t.trip_id = d.trip_id
            join routes r on r.feed_version_id = t.feed_version_id and r.route_id = t.route_id
            join stop_times st on st.feed_version_id = d.feed_version_id and st.trip_id = d.trip_id
                              and st.stop_sequence <= d.stop_sequence
            join stops s on s.feed_version_id = st.feed_version_id and s.stop_id = st.stop_id
            join %s on v.service_id = t.service_id and d.departure_sec >= v.f and d.departure_sec < v.u
            where d.feed_version_id = :fv
              and d.stop_id in (:stops)
              and d.departure_sec >= :minFrom and d.departure_sec < :maxUntil
            order by v.day, d.trip_id, d.stop_sequence, st.stop_sequence""";

    private static final String TRANSFERS = """
            select from_stop_id, to_stop_id, distance_m from stop_transfers
            where feed_version_id = :fv and from_stop_id in (:from) and to_stop_id in (:to)""";

    /** Fereastra scurtă, căutată întâi (D-066); pe Tursib, 3 itinerarii apar de obicei în mai puțin de o oră. */
    static final int SHORT_WINDOW_HOURS = 3;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.of("ro"));

    private final NamedParameterJdbcTemplate jdbc;
    private final ServiceCalendar calendar;
    private final Stations stations;
    private final PerFeedVersion<Long> maxDwell = new PerFeedVersion<>();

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
        LocalDateTime end = at.toLocalDate().plusDays(2).atStartOfDay();
        // Întâi o fereastră scurtă: cele care ajung înainte de capătul ei pleacă și ele în ea, iar tot ce
        // le-ar ascunde (ajunge la fel sau mai devreme) e citit și el. Deci, dacă sunt 3, sunt exact
        // primele 3 din fereastra completă. Spre sosire, capătul se mută cu D (cea mai mare diferență
        // plecare − sosire dintr-o oprire, D-066), fiindcă interogarea filtrează după plecare.
        LocalDateTime cutoff = at.plusHours(SHORT_WINDOW_HOURS);
        if (cutoff.isBefore(end)) {
            LocalDateTime destinationUntil = min(cutoff.plusSeconds(maxDwell(fv)), end);
            List<Plan.Itinerary> quick = search(fv, from, to, at, cutoff, destinationUntil).stream()
                    .filter(it -> it.arrival().isBefore(cutoff)).toList();
            if (quick.size() == Itineraries.LIMIT) {
                return new Plan(place(from), place(to), at, dayLabel, true, quick);
            }
        }
        // Sub 3: căutarea completă, ca D-064
        return new Plan(place(from), place(to), at, dayLabel, true, search(fv, from, to, at, end, end));
    }

    /**
     * Itinerariile cu prima cursă plecând în {@code [at, originUntil)} și coborârea în stația de sosire
     * (după ora de plecare din ea) în {@code [at, destinationUntil)}. O interogare pentru servicii, una
     * pentru plecare, una pentru sosire și una pentru perechi (D-066).
     */
    private List<Plan.Itinerary> search(long fv, StationBoard.Station from, StationBoard.Station to,
            LocalDateTime at, LocalDateTime originUntil, LocalDateTime destinationUntil) {
        List<ServiceDays.Day> days = ServiceDays.of(calendar, fv, at, destinationUntil);
        List<Itineraries.Run> fromOrigin = runs(FROM_ORIGIN, fv, from.stopIds(), ServiceDays.until(days, originUntil));
        List<Itineraries.Run> toDestination = runs(TO_DESTINATION, fv, to.stopIds(), days);
        Map<String, Map<String, Double>> walk = transfers(fv, fromOrigin, toDestination);
        return Itineraries.best(fromOrigin, new HashSet<>(to.stopIds()), toDestination, walk, at.toLocalDate());
    }

    private static LocalDateTime min(LocalDateTime a, LocalDateTime b) {
        return a.isBefore(b) ? a : b;
    }

    /** D: cea mai mare diferență plecare − sosire dintr-o oprire, în memorie per versiune (D-066). */
    private long maxDwell(long fv) {
        return maxDwell.get(fv, v -> jdbc.getJdbcTemplate().queryForObject(
                "select coalesce(max(departure_sec - arrival_sec), 0) from stop_times where feed_version_id = ?",
                Long.class, v));
    }

    @EventListener
    void clear(FeedImported imported) {
        maxDwell.clear();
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
     * Cursele din toate zilele de serviciu ale ferestrei: orele din feed se adună la miezul nopții zilei
     * de serviciu (D-043, D-047), ca în {@link Departures}.
     */
    private List<Itineraries.Run> runs(String sql, long fv, Collection<String> stopIds, List<ServiceDays.Day> days) {
        if (days.isEmpty()) {
            return List.of();
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("fv", fv)
                .addValue("stops", stopIds);
        Map<String, Itineraries.Run> runs = new LinkedHashMap<>();
        jdbc.query(sql.formatted(ServiceDays.values(days, params)), params, rs -> {
            LocalDate serviceDate = rs.getObject("day", LocalDate.class);
            LocalDateTime midnight = serviceDate.atStartOfDay();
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
