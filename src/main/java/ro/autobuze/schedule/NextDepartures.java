package ro.autobuze.schedule;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import ro.autobuze.gtfs.FeedImported;

/**
 * Următoarele plecări dintr-o stație (punctul 8). Fereastra ține de acum până la sfârșitul zilei de
 * mâine, după calendarul fiecărei zile (D-018); cursele de după miezul nopții ale zilei de serviciu
 * anterioare intră prin {@link Departures}. Se scot cursele care se termină în stație (D-048), iar
 * grupurile sunt pe linie + capăt (D-051), cu primele 3 plecări.
 */
@Service
public class NextDepartures {

    static final int PER_GROUP = 3;
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    /** Ultimul stop_sequence al fiecărei curse din listă: acolo cursa se termină (D-048). */
    private static final String LAST_STOPS = """
            select trip_id, max(stop_sequence) as last_sequence
            from stop_times
            where feed_version_id = :fv and trip_id in (:trips)
            group by trip_id""";

    private static final String COLORS = """
            select route_short_name, route_color, route_text_color
            from routes
            where feed_version_id = :fv""";

    private final ServiceCalendar calendar;
    private final Stations stations;
    private final Departures departures;
    private final NamedParameterJdbcTemplate jdbc;
    private final Deviations deviations;
    private final PerFeedVersion<Map<String, LineColors>> colors = new PerFeedVersion<>();

    public NextDepartures(ServiceCalendar calendar, Stations stations, Departures departures,
            NamedParameterJdbcTemplate jdbc, Deviations deviations) {
        this.deviations = deviations;
        this.calendar = calendar;
        this.stations = stations;
        this.departures = departures;
        this.jdbc = jdbc;
    }

    /**
     * Lista stației lui {@code stopId} la ora {@code now} (ora de pe ceas, D-047). Gol dacă rândul nu
     * există în versiunea de feed activă; fără versiune activă, o listă goală cu {@code feedImported} fals.
     */
    public Optional<StationBoard> at(String stopId, LocalDateTime now) {
        String dayLabel = calendar.dayLabel(now.toLocalDate());
        Optional<Long> active = calendar.activeFeedVersion();
        if (active.isEmpty()) {
            return Optional.of(new StationBoard(null, now, dayLabel, false, List.of()));
        }
        long fv = active.get();
        Optional<StationBoard.Station> station = stations.of(fv, stopId);
        if (station.isEmpty()) {
            return Optional.empty();
        }
        LocalDateTime until = now.toLocalDate().plusDays(2).atStartOfDay();
        // D-070: o singură interogare, cu 15 minute mai devreme; viitoarele fac grupurile, cele trecute rândul „recent”
        List<Departure> found = withoutTripEnds(fv,
                departures.between(fv, station.get().stopIds(), now.minusMinutes(RECENT_MINUTES), until));
        List<Departure> future = found.stream().filter(d -> !d.time().isBefore(now)).toList();
        Map<String, LineColors> colors = colors(fv);
        List<StationBoard.Group> groups = withRecent(groups(future, colors, now), found, colors, now);
        return Optional.of(new StationBoard(station.get(), now, dayLabel, true, groups));
    }

    /**
     * Grupurile cu plecarea lor de acum 1–15 minute (D-070), cea mai recentă pe grup; un grup fără plecări viitoare,
     * dar cu una recentă, apare doar cu ea, înaintea celorlalte (pleca primul).
     */
    private List<StationBoard.Group> withRecent(List<StationBoard.Group> groups, List<Departure> found,
            Map<String, LineColors> colors, LocalDateTime now) {
        Map<List<String>, Departure> latest = new LinkedHashMap<>();
        for (Departure d : found) {
            long ago = Duration.between(d.time(), now).toMinutes();
            if (ago >= 1 && ago < RECENT_MINUTES) {
                latest.put(List.of(Objects.toString(d.routeShortName(), ""), Objects.toString(d.headsign(), "")), d);
            }
        }
        if (latest.isEmpty()) {
            return groups;
        }
        Map<Deviations.UsualKey, Deviations.Usual> usual = deviations.usual(
                latest.keySet().stream().map(k -> k.get(0)).collect(Collectors.toSet()));
        Map<List<String>, StationBoard.Recent> recent = new LinkedHashMap<>();
        latest.forEach((key, d) -> {
            Deviations.Usual u = usual.get(new Deviations.UsualKey(key.get(0), d.time().getHour(),
                    calendar.dayType(d.serviceDate())));
            recent.put(key, new StationBoard.Recent(d.time().format(HH_MM), d.time(),
                    (int) Duration.between(d.time(), now).toMinutes(), usualText(u == null ? null : u.minutes(),
                            u == null ? 0 : u.reports()), u == null ? null : u.minutes(), u == null ? 0 : u.reports()));
        });
        List<StationBoard.Group> result = new ArrayList<>();
        Set<List<String>> withFuture = new HashSet<>();
        for (StationBoard.Group g : groups) {
            withFuture.add(List.of(g.line(), g.headsign()));
        }
        recent.forEach((key, r) -> {
            if (!withFuture.contains(key)) {
                LineColors c = colors.getOrDefault(key.get(0), LineColors.of(null, null));
                result.add(new StationBoard.Group(key.get(0), key.get(1), c.background(), c.text(), List.of(), r));
            }
        });
        for (StationBoard.Group g : groups) {
            result.add(new StationBoard.Group(g.line(), g.headsign(), g.color(), g.textColor(), g.departures(),
                    recent.get(List.of(g.line(), g.headsign()))));
        }
        return result;
    }

    private List<Departure> withoutTripEnds(long fv, List<Departure> found) {
        if (found.isEmpty()) {
            return found;
        }
        Set<String> trips = found.stream().map(Departure::tripId).collect(Collectors.toSet());
        Map<String, Integer> last = new HashMap<>();
        jdbc.query(LAST_STOPS, new MapSqlParameterSource().addValue("fv", fv).addValue("trips", trips),
                rs -> {
                    last.put(rs.getString("trip_id"), rs.getInt("last_sequence"));
                });
        return found.stream().filter(d -> !Integer.valueOf(d.stopSequence()).equals(last.get(d.tripId()))).toList();
    }

    /** Culorile etichetei unei linii (din memorie, D-066); albe cu negru dacă linia nu e în feed. */
    public LineColors colorsOf(long fv, String line) {
        return colors(fv).getOrDefault(line, LineColors.of(null, null));
    }

    /** Culorile liniilor, în memorie per versiune, golite la import (D-066). */
    private Map<String, LineColors> colors(long fv) {
        return colors.get(fv, this::loadColors);
    }

    @EventListener
    void clear(FeedImported imported) {
        colors.clear();
    }

    private Map<String, LineColors> loadColors(long fv) {
        Map<String, LineColors> colors = new HashMap<>();
        jdbc.query(COLORS, new MapSqlParameterSource("fv", fv), rs -> {
            colors.putIfAbsent(rs.getString("route_short_name"),
                    LineColors.of(rs.getString("route_color"), rs.getString("route_text_color")));
        });
        return Map.copyOf(colors);
    }

    /**
     * „de obicei +6 min la ora asta (4 rapoarte)”, „de obicei la timp (4 rapoarte)” când media rotunjită e 0, sau
     * „poate întârzia” fără rapoarte (D-073).
     */
    public static String usualText(Integer minutes, int reports) {
        if (minutes == null) {
            return "poate întârzia";
        }
        if (minutes == 0) {
            return "de obicei la timp (" + reportsText(reports) + ")";
        }
        return "de obicei " + Deviations.signed(minutes) + " min la ora asta (" + reportsText(reports) + ")";
    }

    /** „1 raport”, „4 rapoarte”, „20 de rapoarte”, „101 rapoarte”. */
    static String reportsText(int n) {
        if (n == 1) {
            return "1 raport";
        }
        int rest = n % 100;
        return n + (rest >= 1 && rest <= 19 ? " rapoarte" : " de rapoarte");
    }

    /** Cât timp rămâne vizibilă o plecare trecută (D-070). */
    static final int RECENT_MINUTES = 15;

    /** Numărul de la începutul liniei („11b” → 11); fără număr, după toate liniile cu număr. */
    private static final Pattern LINE = Pattern.compile("(\\d+)(.*)");

    private static final Comparator<String> LINE_ORDER = Comparator
            .comparing((String line) -> LINE.matcher(line).matches() ? 0 : 1)
            .thenComparingLong(line -> {
                Matcher m = LINE.matcher(line);
                return m.matches() ? Long.parseLong(m.group(1)) : 0;
            })
            .thenComparing(line -> {
                Matcher m = LINE.matcher(line);
                return m.matches() ? m.group(2) : line;
            }, String.CASE_INSENSITIVE_ORDER);

    /**
     * Pagina de stație „După linie” (?ordine=linie): grupurile după numărul liniei (2 &lt; 11 &lt; 11b &lt; 19 &lt; 118);
     * variantele aceleiași linii rămân una lângă alta, în ordinea primei plecări (sortare stabilă peste
     * {@link #groups}, care vin în ordinea primei plecări).
     */
    public static List<StationBoard.Group> byLine(List<StationBoard.Group> groups) {
        return groups.stream().sorted(Comparator.comparing(StationBoard.Group::line, LINE_ORDER)).toList();
    }

    /**
     * Grupurile pe linie + capăt, cu primele 3 plecări, ordonate după prima plecare.
     * {@code departures} vine în ordinea orei ({@link Departures#between}).
     */
    static List<StationBoard.Group> groups(List<Departure> departures, Map<String, LineColors> colors,
            LocalDateTime now) {
        Map<List<String>, List<Departure>> byGroup = new LinkedHashMap<>();
        for (Departure d : departures) {
            List<String> key = List.of(Objects.toString(d.routeShortName(), ""), Objects.toString(d.headsign(), ""));
            List<Departure> group = byGroup.computeIfAbsent(key, k -> new ArrayList<>());
            if (group.size() < PER_GROUP) {
                group.add(d);
            }
        }
        LocalDate tomorrow = now.toLocalDate().plusDays(1);
        List<StationBoard.Group> result = new ArrayList<>();
        byGroup.forEach((key, group) -> {
            LineColors c = colors.getOrDefault(key.get(0), LineColors.of(null, null));
            result.add(new StationBoard.Group(key.get(0), key.get(1), c.background(), c.text(),
                    group.stream().map(d -> new StationBoard.Entry(d.time().format(HH_MM), d.time(),
                            d.time().toLocalDate().equals(tomorrow),
                            (int) Duration.between(now, d.time()).toMinutes())).toList()));
        });
        // LinkedHashMap păstrează ordinea primei plecări a fiecărui grup
        return result;
    }
}
