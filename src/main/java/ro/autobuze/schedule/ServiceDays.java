package ro.autobuze.schedule;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

/**
 * Zilele de serviciu care ating o fereastră {@code [from, until)}, cu serviciile lor active, pentru o
 * singură interogare pe toate zilele (D-066). O oră din feed se adună la miezul nopții zilei de serviciu
 * (D-043, D-047), deci fereastra se caută începând cu ziua de dinaintea lui {@code from}; presupune ore
 * din feed sub 48:00:00 (Tursib: maxim 24:21:10). Folosită de {@link Departures} și {@link TripPlanner}.
 */
final class ServiceDays {

    /** O zi de serviciu: fereastra în secunde de la miezul nopții ei și serviciile active. */
    record Day(LocalDate date, long fromSec, long untilSec, Set<String> services) {
    }

    private ServiceDays() {
    }

    /** Zilele cu servicii și cu fereastra nevidă; o singură interogare pentru servicii. */
    static List<Day> of(ServiceCalendar calendar, long feedVersionId, LocalDateTime from, LocalDateTime until) {
        List<Day> days = new ArrayList<>();
        if (!from.isBefore(until)) {
            return days;
        }
        Map<LocalDate, Set<String>> services = calendar.activeServices(feedVersionId,
                from.toLocalDate().minusDays(1), until.toLocalDate());
        services.forEach((date, active) -> {
            LocalDateTime midnight = date.atStartOfDay();
            long fromSec = Duration.between(midnight, from).toSeconds();
            long untilSec = Duration.between(midnight, until).toSeconds();
            if (!active.isEmpty() && untilSec > 0) {
                days.add(new Day(date, fromSec, untilSec, active));
            }
        });
        return days;
    }

    /** Aceleași zile, cu fereastra tăiată la {@code until}; zilele rămase fără fereastră ies. */
    static List<Day> until(List<Day> days, LocalDateTime until) {
        List<Day> result = new ArrayList<>();
        for (Day day : days) {
            long untilSec = Math.min(day.untilSec(), Duration.between(day.date().atStartOfDay(), until).toSeconds());
            if (untilSec > 0 && day.fromSec() < untilSec) {
                result.add(new Day(day.date(), day.fromSec(), untilSec, day.services()));
            }
        }
        return result;
    }

    /**
     * Fragmentul {@code (values (zi, de la, până la, serviciu), ...) as v(day, f, u, service_id)}, cu
     * parametrii adăugați în {@code params}; un rând pe zi și serviciu. Se leagă de o cursă cu
     * {@code v.service_id = t.service_id} și de o oră cu {@code v.f <= sec and sec < v.u}.
     */
    static String values(List<Day> days, MapSqlParameterSource params) {
        List<String> rows = new ArrayList<>();
        int i = 0;
        for (Day day : days) {
            for (String service : day.services()) {
                rows.add("(cast(:vd" + i + " as date), cast(:vf" + i + " as int), cast(:vu" + i + " as int), cast(:vs"
                        + i + " as text))");
                params.addValue("vd" + i, day.date())
                        .addValue("vf" + i, day.fromSec())
                        .addValue("vu" + i, day.untilSec())
                        .addValue("vs" + i, service);
                i++;
            }
        }
        params.addValue("minFrom", days.stream().mapToLong(Day::fromSec).min().orElseThrow())
                .addValue("maxUntil", days.stream().mapToLong(Day::untilSec).max().orElseThrow());
        return "(values " + String.join(", ", rows) + ") as v(day, f, u, service_id)";
    }
}
