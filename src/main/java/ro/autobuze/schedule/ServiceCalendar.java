package ro.autobuze.schedule;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ro.autobuze.gtfs.FeedImported;

/**
 * Calendarul feed-ului (twist 1): ce servicii circulă într-o zi, după calendar.txt și
 * calendar_dates.txt. Sărbătorile legale din DB nu schimbă serviciile; dau doar tipul de zi (D-015).
 */
@Repository
public class ServiceCalendar {

    private final JdbcTemplate jdbc;
    private final PerFeedVersion<Validity> validity = new PerFeedVersion<>();
    private volatile Set<LocalDate> holidays;

    public ServiceCalendar(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Versiunea de feed activă (D-019), dacă s-a importat vreuna. */
    public Optional<Long> activeFeedVersion() {
        return jdbc.queryForList("select id from feed_versions where active", Long.class).stream().findFirst();
    }

    /**
     * Serviciile care circulă la {@code date}: cele din calendar valabile la data aceea și în ziua
     * aceea a săptămânii, plus cele adăugate în calendar_dates (tip 1), minus cele scoase (tip 2).
     */
    public Set<String> activeServices(long feedVersionId, LocalDate date) {
        return activeServices(feedVersionId, date, date).get(date);
    }

    /**
     * Serviciile active în fiecare zi din {@code [from, to]}, cu aceleași reguli, într-o singură
     * interogare (D-066); o zi fără servicii are setul gol.
     */
    public Map<LocalDate, Set<String>> activeServices(long feedVersionId, LocalDate from, LocalDate to) {
        Map<LocalDate, Set<String>> days = new LinkedHashMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            days.put(d, new LinkedHashSet<>());
        }
        // UNION și EXCEPT se aplică de la stânga la dreapta: (calendar ∪ adăugate) − scoase, pe zile
        jdbc.query(ACTIVE_SERVICES, rs -> {
            days.get(rs.getObject(1, LocalDate.class)).add(rs.getString(2));
        }, from, to, feedVersionId, feedVersionId, from, to, feedVersionId, from, to);
        return days;
    }

    private static final String ACTIVE_SERVICES = """
            select d::date as day, c.service_id
            from generate_series(?::date, ?::date, interval '1 day') d
            join calendar c on c.feed_version_id = ? and d::date between c.start_date and c.end_date
             and case extract(isodow from d)
                     when 1 then c.monday when 2 then c.tuesday when 3 then c.wednesday when 4 then c.thursday
                     when 5 then c.friday when 6 then c.saturday else c.sunday end
            union
            select date, service_id from calendar_dates
            where feed_version_id = ? and date between ? and ? and exception_type = 1
            except
            select date, service_id from calendar_dates
            where feed_version_id = ? and date between ? and ? and exception_type = 2
            order by 1, 2""";

    /** Perioada de valabilitate a unei versiuni de feed: prima și ultima zi cu servicii (D-033). */
    public record Validity(LocalDate first, LocalDate last) {

        public boolean contains(LocalDate date) {
            return !date.isBefore(first) && !date.isAfter(last);
        }
    }

    /**
     * Din calendar (start_date, end_date) și din zilele adăugate în calendar_dates (tip 1); în memorie
     * per versiune, golită la import (D-066).
     */
    public Validity validity(long feedVersionId) {
        return validity.get(feedVersionId, fv -> jdbc.queryForObject("""
                select min(d1), max(d2) from (
                    select start_date as d1, end_date as d2 from calendar where feed_version_id = ?
                    union all
                    select date, date from calendar_dates where feed_version_id = ? and exception_type = 1) d""",
                (rs, n) -> new Validity(rs.getObject(1, LocalDate.class), rs.getObject(2, LocalDate.class)),
                fv, fv));
    }

    @EventListener
    void clear(FeedImported imported) {
        validity.clear();
    }

    /**
     * Prima zi de la {@code from} încolo (inclusiv) din care pagina liniei își ia coloana (D-060): o zi
     * lucrătoare sau o sâmbătă care nu e sărbătoare legală (D-061), respectiv prima duminică.
     */
    public LocalDate nextOf(DayType type, LocalDate from) {
        for (LocalDate d = from; ; d = d.plusDays(1)) {
            boolean match = type == DayType.DUMINICA_SARBATOARE
                    ? d.getDayOfWeek() == java.time.DayOfWeek.SUNDAY
                    : dayType(d) == type;
            if (match) {
                return d;
            }
        }
    }

    /** Tipul zilei (D-061), cu sărbătorile legale din {@code public_holidays} (D-015). */
    public DayType dayType(LocalDate date) {
        return DayType.of(date, holiday(date));
    }

    /**
     * Eticheta zilei din capul paginii de stație, de ex. „Miercuri, 25 noiembrie · zi lucrătoare”;
     * o sărbătoare legală apare ca „sărbătoare legală”, nu ca duminică.
     */
    public String dayLabel(LocalDate date) {
        String day = date.format(DAY);
        String kind = holiday(date) ? "sărbătoare legală" : switch (DayType.of(date, false)) {
            case LUCRATOARE -> "zi lucrătoare";
            case SAMBATA -> "sâmbătă";
            case DUMINICA_SARBATOARE -> "duminică";
        };
        return Character.toUpperCase(day.charAt(0)) + day.substring(1) + " · " + kind;
    }

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.of("ro"));

    /** Sărbătorile legale se schimbă doar prin migrare (D-015), deci se citesc o dată pe pornire (D-066). */
    private boolean holiday(LocalDate date) {
        Set<LocalDate> known = holidays;
        if (known == null) {
            known = Set.copyOf(jdbc.queryForList("select date from public_holidays", LocalDate.class));
            holidays = known;
        }
        return known.contains(date);
    }
}
