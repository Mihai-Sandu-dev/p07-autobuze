package ro.autobuze.schedule;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Rapoartele de abatere (D-009): salvarea unui raport (D-017, D-069), media pe ora din orar și tip de zi
 * (D-016, D-061), ultimele rapoarte cu sursa (D-025, D-035), lista adminului și ștergerea definitivă (D-045).
 * Rapoartele nu au chei spre feed (D-044): numele stației și capătul vin din versiunea activă, dacă le găsesc.
 */
@Repository
public class Deviations {

    /** Câte rapoarte arată pagina de linie (D-035). */
    static final int LATEST = 20;

    /** Un raport nou al unui utilizator logat. */
    public record NewReport(String userEmail, String line, String stopKey, Integer directionId, LocalDate serviceDate,
            int feedTimeSec, int actualTimeSec, int deviationMin) {
    }

    /** Un raport, pentru liste: sursa, linia, capătul și stația (din feed-ul activ, dacă le găsește), orele. */
    public record Entry(long id, String source, String line, String headsign, String stopName, LocalDate serviceDate,
            String feedTime, String actualTime, int deviationMin) {

        public String deviationText() {
            return signed(deviationMin);
        }
    }

    /** O celulă din tabelul mediilor: media cu o zecimală și numărul de rapoarte. */
    public record Cell(String average, int count) {
    }

    /** Un rând din tabelul mediilor: ora din orar și celulele pe tipuri de zi (null fără rapoarte). */
    public record HourRow(String label, List<Cell> cells) {
    }

    /** Abaterile unei linii: mediile pe ore și tipuri de zi, ultimele 20 de rapoarte. */
    public record LineDeviations(List<HourRow> hours, List<Entry> latest) {
    }

    private static final String INSERT = """
            insert into deviation_reports (source, user_id, route_short_name, stop_key, direction_id, service_date,
                feed_time_sec, actual_time_sec, deviation_min)
            select 'utilizator', id, :line, :stop, :direction, :date, :feed, :actual, :deviation
            from users where lower(email) = lower(:email)""";

    /**
     * Rapoartele, cele mai noi primele. Capătul, din versiunea activă: al cursei liniei, pe sensul raportului, care
     * pleacă din stația raportului la minutul din orar; altfel, cel mai des din stația aceea.
     */
    private static final String ENTRIES = """
            select d.id, d.source, d.route_short_name, d.stop_key, d.service_date, d.feed_time_sec,
                   d.actual_time_sec, d.deviation_min, s.stop_name,
                   (select t.trip_headsign from trips t
                    join routes r on r.feed_version_id = t.feed_version_id and r.route_id = t.route_id
                    join stop_times st on st.feed_version_id = t.feed_version_id and st.trip_id = t.trip_id
                                      and st.stop_id = d.stop_key
                    where t.feed_version_id = :fv and r.route_short_name = d.route_short_name
                      and t.direction_id is not distinct from d.direction_id
                    group by t.trip_headsign
                    order by bool_or(st.departure_sec / 60 = d.feed_time_sec / 60) desc, count(*) desc, t.trip_headsign
                    limit 1) as headsign
            from deviation_reports d
            left join stops s on s.feed_version_id = :fv and s.stop_id = d.stop_key
            where cast(:line as text) is null or d.route_short_name = :line
            order by d.service_date desc, d.feed_time_sec desc, d.id desc
            limit :limit""";

    private final NamedParameterJdbcTemplate jdbc;
    private final ServiceCalendar calendar;

    public Deviations(NamedParameterJdbcTemplate jdbc, ServiceCalendar calendar) {
        this.jdbc = jdbc;
        this.calendar = calendar;
    }

    public void save(NewReport r) {
        jdbc.update(INSERT, new MapSqlParameterSource()
                .addValue("email", r.userEmail())
                .addValue("line", r.line())
                .addValue("stop", r.stopKey())
                .addValue("direction", r.directionId())
                .addValue("date", r.serviceDate())
                .addValue("feed", r.feedTimeSec())
                .addValue("actual", r.actualTimeSec())
                .addValue("deviation", r.deviationMin()));
    }

    /** Media pe ora din orar, pe tip de zi (ziua de serviciu, D-061), și ultimele 20 de rapoarte ale liniei. */
    public LineDeviations forLine(String line) {
        // ora din orar (0–23) → sumele și numărul de rapoarte pe tipurile de zi, în ordinea DayType
        TreeMap<Integer, double[][]> byHour = new TreeMap<>();
        int days = DayType.values().length;
        jdbc.query("select service_date, feed_time_sec, deviation_min from deviation_reports where route_short_name = :line",
                new MapSqlParameterSource("line", line), rs -> {
                    int hour = rs.getInt("feed_time_sec") / 3600 % 24;
                    int day = calendar.dayType(rs.getObject("service_date", LocalDate.class)).ordinal();
                    double[][] cell = byHour.computeIfAbsent(hour, h -> new double[days][2]);
                    cell[day][0] += rs.getInt("deviation_min");
                    cell[day][1]++;
                });
        List<HourRow> hours = new ArrayList<>();
        byHour.forEach((hour, sums) -> hours.add(new HourRow(
                String.format(Locale.ROOT, "%02d:00–%02d:59", hour, hour),
                Arrays.stream(sums).map(c -> c[1] == 0 ? null : new Cell(average(c[0] / c[1]), (int) c[1])).toList())));
        return new LineDeviations(hours, entries(line, LATEST));
    }

    /** Cheia mediei obișnuite (D-070): linia, ora din orar (0–23) și tipul zilei de serviciu, ca la D-016. */
    public record UsualKey(String line, int hour, DayType day) {
    }

    /** Media rotunjită la minut și numărul de rapoarte. */
    public record Usual(int minutes, int reports) {
    }

    /**
     * Media rapoartelor pe linie, ora din orar și tipul zilei (D-016, D-061), pentru liniile date; calculată la
     * fiecare cerere, deci include mereu rapoartele noi (D-070). O singură interogare.
     */
    public Map<UsualKey, Usual> usual(Collection<String> lines) {
        Map<UsualKey, double[]> sums = new HashMap<>();
        if (lines.isEmpty()) {
            return Map.of();
        }
        jdbc.query("select route_short_name, service_date, feed_time_sec, deviation_min from deviation_reports"
                + " where route_short_name in (:lines)", new MapSqlParameterSource("lines", lines), rs -> {
                    UsualKey key = new UsualKey(rs.getString("route_short_name"), rs.getInt("feed_time_sec") / 3600 % 24,
                            calendar.dayType(rs.getObject("service_date", LocalDate.class)));
                    double[] s = sums.computeIfAbsent(key, k -> new double[2]);
                    s[0] += rs.getInt("deviation_min");
                    s[1]++;
                });
        Map<UsualKey, Usual> usual = new HashMap<>();
        sums.forEach((k, s) -> usual.put(k, new Usual((int) Math.round(s[0] / s[1]), (int) s[1])));
        return usual;
    }

    /** Toate rapoartele, cele mai noi primele (pagina de admin). */
    public List<Entry> all() {
        return entries(null, Integer.MAX_VALUE);
    }

    /** Ștergerea definitivă (D-045): raportul iese și din medii (D-016). */
    public boolean delete(long id) {
        return jdbc.update("delete from deviation_reports where id = :id", new MapSqlParameterSource("id", id)) == 1;
    }

    private List<Entry> entries(String line, int limit) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("fv", calendar.activeFeedVersion().orElse(-1L))
                .addValue("line", line)
                .addValue("limit", limit);
        return jdbc.query(ENTRIES, params, (rs, n) -> new Entry(
                rs.getLong("id"),
                rs.getString("source"),
                rs.getString("route_short_name"),
                rs.getString("headsign"),
                rs.getString("stop_name") != null ? rs.getString("stop_name") : rs.getString("stop_key"),
                rs.getObject("service_date", LocalDate.class),
                clock(rs.getInt("feed_time_sec")),
                clock(rs.getInt("actual_time_sec")),
                rs.getInt("deviation_min")));
    }

    /** Secundele de la începutul zilei de serviciu ca oră de pe ceas, „HH:MM” (D-024, D-043). */
    private static String clock(int seconds) {
        int minutes = Math.floorMod(seconds / 60, 24 * 60);
        return String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60);
    }

    /** Abaterea în minute: ora reală cea mai apropiată de ora din orar, minus ora din orar (D-069). */
    public static int minutes(LocalDateTime feed, LocalTime actual) {
        long best = Long.MAX_VALUE;
        for (int day = -1; day <= 1; day++) {
            long m = Duration.between(feed, feed.toLocalDate().plusDays(day).atTime(actual)).toMinutes();
            if (Math.abs(m) < Math.abs(best)) {
                best = m;
            }
        }
        return (int) best;
    }

    /** „+4”, „−1” (semnul minus tipografic), „0”. */
    public static String signed(int minutes) {
        return minutes > 0 ? "+" + minutes : minutes < 0 ? "−" + (-minutes) : "0";
    }

    /** „+4,5”, „−1,0”, „0,0”. */
    public static String average(double minutes) {
        double rounded = Math.round(minutes * 10) / 10.0;
        String text = String.format(Locale.ROOT, "%.1f", Math.abs(rounded)).replace('.', ',');
        return rounded > 0 ? "+" + text : rounded < 0 ? "−" + text : text;
    }
}
