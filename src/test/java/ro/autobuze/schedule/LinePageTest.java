package ro.autobuze.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import ro.autobuze.schedule.LinePage.Day;
import ro.autobuze.schedule.LinePage.Hour;
import ro.autobuze.schedule.LinePage.Minute;
import ro.autobuze.schedule.LinePage.Timetable;

/** Orarul de pe pagina de linie (D-075): coloana de azi, tab-ul implicit, ora curentă și următoarea plecare. */
class LinePageTest {

    static final LocalDate WED = LocalDate.of(2026, 11, 25);
    static final LocalDate SAT = LocalDate.of(2026, 11, 28);
    static final LocalDate SUN = LocalDate.of(2026, 11, 29);

    static List<Minute> m(String... minutes) {
        return List.of(minutes).stream().map(x -> new Minute(x, false)).toList();
    }

    /** Lucrătoare 25.11, sâmbătă 28.11, duminică 29.11; rânduri 07, 22, 23 și 24 („00”). */
    static Timetable week() {
        return new Timetable(List.of(new Day("Lucrătoare", WED, true), new Day("Sâmbătă", SAT, false),
                new Day("Duminică", SUN, false)), List.of(
                        new Hour(7, "07", List.of(m("15"), m("10"), m())),
                        new Hour(22, "22", List.of(m("10", "40"), m("30"), m("50"))),
                        new Hour(23, "23", List.of(m("50"), m(), m())),
                        new Hour(24, "00", List.of(m("10"), m(), m()))));
    }

    @Test
    void theColumnOfTodayIsTheDefaultTab() {
        assertThat(week().todayIndex(WED)).isZero();
        assertThat(week().defaultTab(WED)).isZero();
        assertThat(week().todayIndex(SAT)).isEqualTo(1);
        assertThat(week().defaultTab(SAT)).isEqualTo(1);
    }

    @Test
    void withoutAColumnForTodayTheNearestDateIsTheDefaultTab() {
        // vineri 4.12, după sărbători: lucrătoarea e luni 7.12, sâmbăta 5.12 e cea mai apropiată
        Timetable t = new Timetable(List.of(new Day("Lucrătoare", LocalDate.of(2026, 12, 7), true),
                new Day("Sâmbătă", LocalDate.of(2026, 12, 5), false), new Day("Duminică", LocalDate.of(2026, 12, 6), false)),
                List.of());
        LocalDate friday = LocalDate.of(2026, 12, 4);
        assertThat(t.todayIndex(friday)).isEqualTo(-1);
        assertThat(t.defaultTab(friday)).isEqualTo(1);
    }

    @Test
    void theCurrentHourAndTheNextDepartureAreMarkedOnlyInTodaysColumn() {
        Timetable t = week();
        LocalDateTime now = LocalDateTime.of(2026, 11, 25, 22, 20);
        assertThat(t.hours()).filteredOn(h -> t.isCurrentHour(h, now)).extracting(Hour::label).containsExactly("22");
        // 22:40 în coloana de azi (0); nu 22:30 de sâmbătă și nici 22:10, care a trecut
        assertThat(t.isNext(t.hours().get(1), 0, 1, now)).isTrue();
        assertThat(t.isNext(t.hours().get(1), 0, 0, now)).isFalse();
        assertThat(t.isNext(t.hours().get(1), 1, 0, now)).isFalse();
        assertThat(t.isNext(t.hours().get(1), 2, 0, now)).isFalse();
    }

    @Test
    void lateInTheEveningTheNextDepartureIsAfterMidnightAndThenThereIsNone() {
        Timetable t = week();
        LocalDateTime late = LocalDateTime.of(2026, 11, 25, 23, 55);
        assertThat(t.isNext(t.hours().get(3), 0, 0, late)).as("00:10, după miezul nopții").isTrue();
        assertThat(t.hours()).filteredOn(h -> t.isCurrentHour(h, late)).extracting(Hour::label).containsExactly("23");

        LocalDateTime afterLast = LocalDateTime.of(2026, 11, 26, 0, 30);
        // altă zi: coloana de miercuri nu mai e azi, deci nimic marcat
        assertThat(t.hours()).noneMatch(h -> t.isCurrentHour(h, afterLast));
        assertThat(t.isNext(t.hours().get(3), 0, 0, afterLast)).isFalse();
    }

    @Test
    void withoutAColumnForTodayNothingIsMarked() {
        Timetable t = week();
        LocalDateTime monday = LocalDateTime.of(2026, 11, 30, 22, 0);
        assertThat(t.hours()).noneMatch(h -> t.isCurrentHour(h, monday));
        assertThat(t.isNext(t.hours().get(1), 0, 1, monday)).isFalse();
    }

    @Test
    void theTabSlugsMapToColumns() {
        assertThat(Timetable.tabOf("sambata")).isEqualTo(1);
        assertThat(Timetable.tabOf("duminica")).isEqualTo(2);
        assertThat(Timetable.tabOf("lucratoare")).isZero();
        assertThat(Timetable.tabOf("altceva")).isEqualTo(-1);
        assertThat(Timetable.tabOf(null)).isEqualTo(-1);
        assertThat(Timetable.SLUGS).containsExactly("lucratoare", "sambata", "duminica");
    }
}
