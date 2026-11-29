package ro.autobuze.schedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ro.autobuze.TestcontainersConfiguration;
import ro.autobuze.gtfs.FeedServer;
import ro.autobuze.gtfs.GtfsImportService;
import ro.autobuze.gtfs.MiniFeed;

/**
 * Twist 3, planificatorul, pe mini-feed (D-002, D-012, D-013, D-033, D-063, D-064). Pe mini-feed:
 * linia 1 ({@code T1_LV}, luni–vineri) Gară 07:00 → Piața Mică 07:10 → Hornbach 07:30; linia 2
 * ({@code T2_LV}) Turnul Sfatului 07:15 → Piața Cibin 07:25 și ({@code T2_NOAPTE}) 23:50 → 25:10.
 * Piața Mică și Turnul Sfatului sunt la ~100 m: transferul cere 120 s + 84 s de mers (D-012).
 * Bulevardul Victoriei (linia 3) e la ~200 m de Piața Mică: nu e transfer.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TripPlannerIT {

    static final FeedServer FEED = FeedServer.get();

    /** Miercuri 25.11.2026, zi lucrătoare. */
    static final LocalDateTime WEDNESDAY_0650 = LocalDateTime.of(2026, 11, 25, 6, 50);

    @DynamicPropertySource
    static void feedUrl(DynamicPropertyRegistry registry) {
        registry.add("autobuze.import.feed-url", FEED::feedUrl);
    }

    @Autowired
    GtfsImportService importer;

    @Autowired
    TripPlanner planner;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void importMiniFeed() {
        importFeed(MiniFeed.zip());
    }

    void importFeed(byte[] zip) {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(zip);
        importer.importNow();
    }

    /** Mini-feed-ul cu T2_LV plecând din Turnul Sfatului la {@code hhmmss} în loc de 07:15:00. */
    static byte[] withT2LeavingAt(String hhmmss) {
        return MiniFeed.zip(Map.of("stop_times.txt", MiniFeed.file("stop_times.txt")
                .replace("T2_LV,07:15:00,07:15:00,S_B,1", "T2_LV," + hhmmss + "," + hhmmss + ",S_B,1")));
    }

    @Test
    void aTransferOnFootWithin150m() {
        Plan plan = planner.plan("S_GARA", "S_CIBIN", WEDNESDAY_0650);

        assertThat(plan.feedImported()).isTrue();
        assertThat(plan.from()).isEqualTo(new Plan.Place("S_GARA", "Gară"));
        assertThat(plan.to()).isEqualTo(new Plan.Place("S_CIBIN", "Piața Cibin, peron 2"));
        assertThat(plan.dayLabel()).isEqualTo("Miercuri, 25 noiembrie · zi lucrătoare");
        // azi 07:00 → 07:25; mâine la fel (cele cu T2_NOAPTE pleacă la fel și ajung mai târziu: ascunse, D-064)
        assertThat(plan.itineraries())
                .extracting(Plan.Itinerary::departure, Plan.Itinerary::arrival, Plan.Itinerary::tomorrow)
                .containsExactly(
                        tuple(LocalDateTime.of(2026, 11, 25, 7, 0), LocalDateTime.of(2026, 11, 25, 7, 25), false),
                        tuple(LocalDateTime.of(2026, 11, 26, 7, 0), LocalDateTime.of(2026, 11, 26, 7, 25), true));
        Plan.Itinerary first = plan.itineraries().get(0);
        assertThat(first.transfers()).isEqualTo(1);
        assertThat(first.legs()).extracting(Plan.Leg::line, l -> l.from().name(), l -> l.to().name(),
                        Plan.Leg::departure, Plan.Leg::arrival)
                .containsExactly(
                        tuple("1", "Gară", "Piața Mică", LocalDateTime.of(2026, 11, 25, 7, 0),
                                LocalDateTime.of(2026, 11, 25, 7, 10)),
                        tuple("2", "Turnul Sfatului", "Piața Cibin, peron 2", LocalDateTime.of(2026, 11, 25, 7, 15),
                                LocalDateTime.of(2026, 11, 25, 7, 25)));
        // 100 m → 84 s → 2 min de mers; 07:15 − 07:10 − 84 s = 216 s → 3 min de așteptare
        assertThat(first.transfer()).isEqualTo(new Plan.Transfer(new Plan.Place("S_A", "Piața Mică"),
                new Plan.Place("S_B", "Turnul Sfatului"), 100, 2, 3));
    }

    @Test
    void directTripsIncludingAfterMidnightThenTomorrow() {
        Plan plan = planner.plan("S_B", "S_CIBIN", LocalDateTime.of(2026, 11, 25, 7, 0));

        // 07:15 → 07:25; 23:50 → 01:10 (25:10, ziua de serviciu de miercuri); joi 07:15 → 07:25
        assertThat(plan.itineraries())
                .extracting(Plan.Itinerary::departure, Plan.Itinerary::arrival, Plan.Itinerary::tomorrow,
                        Plan.Itinerary::transfers)
                .containsExactly(
                        tuple(LocalDateTime.of(2026, 11, 25, 7, 15), LocalDateTime.of(2026, 11, 25, 7, 25), false, 0),
                        tuple(LocalDateTime.of(2026, 11, 25, 23, 50), LocalDateTime.of(2026, 11, 26, 1, 10), false, 0),
                        tuple(LocalDateTime.of(2026, 11, 26, 7, 15), LocalDateTime.of(2026, 11, 26, 7, 25), true, 0));
    }

    @Test
    void lessThanTheMinimumTransferTimeIsNotFeasible() {
        // 07:10 + 120 s + 84 s = 07:13:24; la 07:13 nu se prinde, deci rămâne cursa de noapte
        importFeed(withT2LeavingAt("07:13:00"));

        Plan plan = planner.plan("S_GARA", "S_CIBIN", WEDNESDAY_0650);

        assertThat(plan.itineraries()).first().satisfies(it -> {
            assertThat(it.departure()).isEqualTo(LocalDateTime.of(2026, 11, 25, 7, 0));
            assertThat(it.legs().get(1).departure()).isEqualTo(LocalDateTime.of(2026, 11, 25, 23, 50));
        });
    }

    @Test
    void theMinimumTransferTimeIsEnough() {
        importFeed(withT2LeavingAt("07:14:00"));

        Plan plan = planner.plan("S_GARA", "S_CIBIN", WEDNESDAY_0650);

        assertThat(plan.itineraries()).first().satisfies(it -> {
            assertThat(it.legs().get(1).departure()).isEqualTo(LocalDateTime.of(2026, 11, 25, 7, 14));
            assertThat(it.transfer().waitMin()).isEqualTo(2);
        });
    }

    @Test
    void stopsFartherThan150mAreNoTransfer() {
        // o cursă a liniei 3 în zilele lucrătoare, din Bulevardul Victoriei (~200 m de Piața Mică)
        importFeed(MiniFeed.zip(Map.of(
                "trips.txt", MiniFeed.file("trips.txt") + "R3,LV,T3_LV,Turnișor,0,\n",
                "stop_times.txt", MiniFeed.file("stop_times.txt")
                        + "T3_LV,07:20:00,07:20:00,S_C,1\nT3_LV,07:40:00,07:40:00,S_TURNISOR,2\n")));

        Plan plan = planner.plan("S_GARA", "S_TURNISOR", WEDNESDAY_0650);

        assertThat(plan.feedImported()).isTrue();
        assertThat(plan.itineraries()).isEmpty();
    }

    @Test
    void nothingLeftOnFridayAndSaturdayHasNoWeekdayService() {
        assertThat(planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2026, 11, 27, 8, 0)).itineraries()).isEmpty();
    }

    @Test
    void afterTodaysLastTripTheSearchContinuesTomorrow() {
        Plan plan = planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2026, 11, 26, 8, 0));

        assertThat(plan.itineraries()).extracting(Plan.Itinerary::departure, Plan.Itinerary::tomorrow)
                .containsExactly(tuple(LocalDateTime.of(2026, 11, 27, 7, 0), true));
    }

    @Test
    void aPublicHolidayRemovedFromTheCalendarHasNoTrips() {
        // duminică seara; luni 30.11 (Sf. Andrei) LV e scos din calendar_dates
        assertThat(planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2026, 11, 29, 20, 0)).itineraries()).isEmpty();
    }

    @Test
    void aDateOutsideTheFeedValidityIsRejected() {
        // calendar: 01.11.2026 – 30.06.2027 (D-033)
        assertThatThrownBy(() -> planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2027, 7, 1, 8, 0)))
                .isInstanceOfSatisfying(TripPlanner.PlanException.class, e -> {
                    assertThat(e.field()).isEqualTo("data");
                    assertThat(e.getMessage()).isEqualTo("Alege o dată între 1 noiembrie 2026 și 30 iunie 2027.");
                });
        assertThatThrownBy(() -> planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2026, 10, 31, 8, 0)))
                .isInstanceOf(TripPlanner.PlanException.class);
        assertThat(planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2027, 6, 30, 8, 0)).feedImported()).isTrue();
    }

    @Test
    void anUnknownStopIsRejected() {
        assertThatThrownBy(() -> planner.plan("NU_EXISTA", "S_CIBIN", WEDNESDAY_0650))
                .isInstanceOfSatisfying(TripPlanner.PlanException.class, e -> {
                    assertThat(e.field()).isEqualTo("de");
                    assertThat(e.getMessage()).isEqualTo("Nu găsim stația „NU_EXISTA”. Alege una din listă.");
                });
    }

    @Test
    void theSameStationTwiceIsRejected() {
        assertThatThrownBy(() -> planner.plan("S_B", "S_B", WEDNESDAY_0650))
                .isInstanceOfSatisfying(TripPlanner.PlanException.class, e -> {
                    assertThat(e.field()).isEqualTo("la");
                    assertThat(e.getMessage()).isEqualTo("Alege două stații diferite.");
                });
    }

    @Test
    void withoutAnImportedFeedThereIsNothing() {
        jdbc.execute("truncate feed_versions restart identity cascade");

        Plan plan = planner.plan("S_GARA", "S_CIBIN", WEDNESDAY_0650);

        assertThat(plan.feedImported()).isFalse();
        assertThat(plan.from()).isNull();
        assertThat(plan.itineraries()).isEmpty();
    }

    @Test
    void afterANewImportTheValidityIsTheNewOne() {
        // D-066: perioada stă în memorie per versiune și se golește la import; id-ul 1 se refolosește aici
        assertThat(planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2027, 5, 3, 8, 0)).feedImported()).isTrue();
        importFeed(MiniFeed.zip(Map.of("calendar.txt", MiniFeed.file("calendar.txt").replace("20270630", "20270331"))));

        assertThatThrownBy(() -> planner.plan("S_GARA", "S_CIBIN", LocalDateTime.of(2027, 5, 3, 8, 0)))
                .hasMessage("Alege o dată între 1 noiembrie 2026 și 31 martie 2027.");
    }

    /** Mini-feed-ul cu curse în plus pe linia 2, în zilele lucrătoare, Turnul Sfatului → Piața Cibin. */
    static byte[] withLine2Trips(String... departureArrival) {
        StringBuilder trips = new StringBuilder(MiniFeed.file("trips.txt"));
        StringBuilder times = new StringBuilder(MiniFeed.file("stop_times.txt"));
        for (int i = 0; i < departureArrival.length; i += 2) {
            String id = "X" + i;
            trips.append("R2,LV,").append(id).append(",Piața Cibin,0,\n");
            times.append(id).append(',').append(departureArrival[i]).append(',').append(departureArrival[i])
                    .append(",S_B,1\n");
            times.append(id).append(',').append(departureArrival[i + 1]).append(',').append(departureArrival[i + 1])
                    .append(",S_CIBIN,2\n");
        }
        return MiniFeed.zip(Map.of("trips.txt", trips.toString(), "stop_times.txt", times.toString()));
    }

    @Test
    void fewerThanThreeInTheShortWindowFallsBackToTheFullWindow() {
        // De la 07:00, fereastra scurtă (3 h, până la 10:00) are 2 itinerarii care ajung la timp: 07:25 și 07:40.
        // 09:40 → 10:30 pleacă în fereastră, dar ajunge după ea; pe fereastra completă, 10:00 → 10:20 îl ascunde.
        importFeed(withLine2Trips("07:30:00", "07:40:00", "09:40:00", "10:30:00", "10:00:00", "10:20:00"));

        Plan plan = planner.plan("S_B", "S_CIBIN", LocalDateTime.of(2026, 11, 25, 7, 0));

        assertThat(plan.itineraries()).extracting(Plan.Itinerary::departure, Plan.Itinerary::arrival)
                .containsExactly(
                        tuple(LocalDateTime.of(2026, 11, 25, 7, 15), LocalDateTime.of(2026, 11, 25, 7, 25)),
                        tuple(LocalDateTime.of(2026, 11, 25, 7, 30), LocalDateTime.of(2026, 11, 25, 7, 40)),
                        tuple(LocalDateTime.of(2026, 11, 25, 10, 0), LocalDateTime.of(2026, 11, 25, 10, 20)));
    }

    @Test
    void threeInTheShortWindowAreTheAnswer() {
        importFeed(withLine2Trips("07:30:00", "07:40:00", "08:00:00", "08:10:00", "09:40:00", "10:30:00",
                "10:00:00", "10:20:00"));

        Plan plan = planner.plan("S_B", "S_CIBIN", LocalDateTime.of(2026, 11, 25, 7, 0));

        assertThat(plan.itineraries()).extracting(Plan.Itinerary::arrival).containsExactly(
                LocalDateTime.of(2026, 11, 25, 7, 25), LocalDateTime.of(2026, 11, 25, 7, 40),
                LocalDateTime.of(2026, 11, 25, 8, 10));
    }
}
