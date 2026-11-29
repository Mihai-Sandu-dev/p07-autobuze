package ro.autobuze.schedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import ro.autobuze.schedule.Itineraries.Run;
import ro.autobuze.schedule.Itineraries.Stop;

/**
 * Combinarea curselor în itinerarii, fără DB: fezabilitatea transferului (D-012), itinerariile
 * dominate, egalitățile și limita de 3 (D-013, D-064). Stația de plecare e {@code O}, cea de sosire
 * {@code D}; orele sunt miercuri 25.11.2026.
 */
class ItinerariesTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 25);
    static final Set<String> DEST = Set.of("D");

    /** Perechile de transfer: fiecare stop cu el însuși la 0 m, plus cele date (în ambele sensuri). */
    final Map<String, Map<String, Double>> walk = new HashMap<>();

    static LocalDateTime at(String hhmm) {
        String[] p = hhmm.split(":");
        return TODAY.atTime(Integer.parseInt(p[0]), Integer.parseInt(p[1]), p.length > 2 ? Integer.parseInt(p[2]) : 0);
    }

    /** O cursă: perechi stop, oră („HH:mm” sau „HH:mm:ss”), cu sosirea = plecarea. */
    static Run run(String key, String line, String... stopsAndTimes) {
        List<Stop> stops = new ArrayList<>();
        for (int i = 0; i < stopsAndTimes.length; i += 2) {
            LocalDateTime t = at(stopsAndTimes[i + 1]);
            stops.add(new Stop(stopsAndTimes[i], "Stația " + stopsAndTimes[i], i / 2 + 1, t, t));
        }
        return new Run(key, line, "Capăt " + line, LineColors.of(null, null), stops);
    }

    void near(String a, String b, double meters) {
        walk.computeIfAbsent(a, k -> new HashMap<>()).put(b, meters);
        walk.computeIfAbsent(b, k -> new HashMap<>()).put(a, meters);
    }

    List<Plan.Itinerary> best(List<Run> fromOrigin, List<Run> toDestination) {
        for (String s : List.of("O", "D", "X", "Y", "Z")) {
            walk.computeIfAbsent(s, k -> new HashMap<>()).put(s, 0.0);
        }
        return Itineraries.best(fromOrigin, DEST, toDestination, walk, TODAY);
    }

    @Test
    void aDirectTripIsOneLegWithoutTransfer() {
        Run direct = run("A", "1", "O", "07:00", "X", "07:05", "D", "07:10");

        List<Plan.Itinerary> found = best(List.of(direct), List.of());

        assertThat(found).hasSize(1);
        Plan.Itinerary it = found.get(0);
        assertThat(it.transfers()).isZero();
        assertThat(it.transfer()).isNull();
        assertThat(it.departure()).isEqualTo(at("07:00"));
        assertThat(it.arrival()).isEqualTo(at("07:10"));
        assertThat(it.tomorrow()).isFalse();
        assertThat(it.legs()).extracting(Plan.Leg::line, l -> l.from().stopId(), l -> l.to().stopId())
                .containsExactly(tuple("1", "O", "D"));
    }

    @Test
    void aTransferAtTheSameStopNeedsOnlyTwoMinutes() {
        Run first = run("A", "1", "O", "07:00", "X", "07:10");
        Run tooSoon = run("B", "2", "X", "07:11:59", "D", "07:20");
        Run inTime = run("C", "3", "X", "07:12", "D", "07:25");

        List<Plan.Itinerary> found = best(List.of(first), List.of(tooSoon, inTime));

        assertThat(found).hasSize(1);
        Plan.Itinerary it = found.get(0);
        assertThat(it.transfers()).isEqualTo(1);
        assertThat(it.legs()).extracting(Plan.Leg::line).containsExactly("1", "3");
        assertThat(it.transfer()).isEqualTo(new Plan.Transfer(new Plan.Place("X", "Stația X"),
                new Plan.Place("X", "Stația X"), 0, 0, 2));
    }

    @Test
    void walkingAddsTheDistanceAt1Point2MetresPerSecondRoundedUp() {
        // 100 m → 84 s (83,3 rotunjit în sus); transferul cere 120 + 84 = 204 s după 07:10
        near("X", "Y", 100);
        Run first = run("A", "1", "O", "07:00", "X", "07:10");
        Run tooSoon = run("B", "2", "Y", "07:13:23", "D", "07:20");
        Run inTime = run("C", "3", "Y", "07:13:24", "D", "07:21");

        List<Plan.Itinerary> found = best(List.of(first), List.of(tooSoon, inTime));

        assertThat(found).extracting(it -> it.legs().get(1).line()).containsExactly("3");
        // mers: 84 s → 2 min; așteptare: 07:13:24 − 07:10 − 84 s = 120 s → 2 min
        assertThat(found.get(0).transfer()).isEqualTo(new Plan.Transfer(new Plan.Place("X", "Stația X"),
                new Plan.Place("Y", "Stația Y"), 100, 2, 2));
    }

    @Test
    void stopsWithoutAPairAreNoTransfer() {
        // Z nu e în perechi cu X (de ex. 200 m, D-012)
        Run first = run("A", "1", "O", "07:00", "X", "07:10");
        Run second = run("B", "2", "Z", "07:30", "D", "07:40");

        assertThat(best(List.of(first), List.of(second))).isEmpty();
    }

    @Test
    void theSameRunIsNeverATransferOntoItself() {
        Run loop = run("A", "1", "O", "07:00", "X", "07:10", "D", "07:20");

        List<Plan.Itinerary> found = best(List.of(loop), List.of(loop));

        assertThat(found).extracting(Plan.Itinerary::transfers).containsExactly(0);
    }

    @Test
    void anItineraryThatLeavesEarlierAndArrivesLaterIsHidden() {
        Run early = run("A", "1", "O", "07:00", "D", "07:40");
        Run late = run("B", "2", "O", "07:10", "D", "07:30");
        Run later = run("C", "3", "O", "07:20", "D", "07:50");

        List<Plan.Itinerary> found = best(List.of(early, late, later), List.of());

        // 07:00 → 07:40 e dominat de 07:10 → 07:30
        assertThat(found).extracting(it -> it.legs().get(0).line()).containsExactly("2", "3");
    }

    @Test
    void forTheSameLastTripOnlyTheLatestDepartureStays() {
        Run first = run("A", "1", "O", "07:00", "X", "07:05");
        Run second = run("B", "2", "O", "07:10", "X", "07:15");
        Run last = run("C", "3", "X", "07:30", "D", "07:40");

        List<Plan.Itinerary> found = best(List.of(first, second), List.of(last));

        assertThat(found).hasSize(1);
        assertThat(found.get(0).departure()).isEqualTo(at("07:10"));
    }

    @Test
    void onATieTheDirectTripComesBeforeTheTransfer() {
        Run direct = run("A", "1", "O", "07:00", "D", "07:30");
        Run first = run("B", "2", "O", "07:00", "X", "07:10");
        Run second = run("C", "3", "X", "07:20", "D", "07:30");

        List<Plan.Itinerary> found = best(List.of(direct, first), List.of(second));

        assertThat(found).extracting(Plan.Itinerary::transfers).containsExactly(0);
    }

    @Test
    void onATieTheShorterWalkWins() {
        near("X", "Y", 120);
        Run first = run("A", "1", "O", "07:00", "X", "07:05", "Y", "07:06");
        Run second = run("B", "2", "Y", "07:20", "X", "07:21", "D", "07:30");

        List<Plan.Itinerary> found = best(List.of(first), List.of(second));

        // coborâri posibile: X → Y (120 m), X → X, Y → Y, Y → X (120 m); câștigă un transfer fără mers
        assertThat(found).hasSize(1);
        assertThat(found.get(0).transfer().walkM()).isZero();
    }

    @Test
    void atMostThreeOrderedByArrival() {
        List<Run> runs = List.of(
                run("A", "1", "O", "07:00", "D", "07:10"),
                run("B", "2", "O", "07:30", "D", "07:40"),
                run("C", "3", "O", "07:15", "D", "07:25"),
                run("E", "4", "O", "07:45", "D", "07:55"));

        assertThat(best(runs, List.of())).extracting(Plan.Itinerary::arrival)
                .containsExactly(at("07:10"), at("07:25"), at("07:40"));
    }

    @Test
    void aDepartureOnTheNextDayIsTomorrow() {
        LocalDateTime t1 = TODAY.plusDays(1).atTime(7, 0);
        LocalDateTime t2 = TODAY.plusDays(1).atTime(7, 10);
        Run tomorrow = new Run("A", "1", "Capăt 1", LineColors.of(null, null), List.of(
                new Stop("O", "Stația O", 1, t1, t1), new Stop("D", "Stația D", 2, t2, t2)));

        assertThat(best(List.of(tomorrow), List.of())).extracting(Plan.Itinerary::tomorrow).containsExactly(true);
    }
}
