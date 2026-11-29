package ro.autobuze.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/** Calculul abaterii (D-017, D-069) și textele ei. */
class DeviationsTest {

    @Test
    void theDeviationIsActualMinusScheduled() {
        assertThat(Deviations.minutes(LocalDateTime.of(2026, 11, 25, 7, 15), LocalTime.of(7, 19))).isEqualTo(4);
        assertThat(Deviations.minutes(LocalDateTime.of(2026, 11, 25, 7, 15), LocalTime.of(7, 14))).isEqualTo(-1);
        assertThat(Deviations.minutes(LocalDateTime.of(2026, 11, 25, 7, 15), LocalTime.of(7, 15))).isZero();
    }

    @Test
    void theActualTimeNearestToTheScheduleWinsAcrossMidnight() {
        // 23:55 în orar, 00:05 pe ceas: +10, nu −1430
        assertThat(Deviations.minutes(LocalDateTime.of(2026, 11, 25, 23, 55), LocalTime.of(0, 5))).isEqualTo(10);
        // 00:05 în orar, 23:58 pe ceas: −7
        assertThat(Deviations.minutes(LocalDateTime.of(2026, 11, 26, 0, 5), LocalTime.of(23, 58))).isEqualTo(-7);
    }

    @Test
    void textsHaveASignAndOneDecimalForAverages() {
        assertThat(Deviations.signed(4)).isEqualTo("+4");
        assertThat(Deviations.signed(-1)).isEqualTo("−1");
        assertThat(Deviations.signed(0)).isEqualTo("0");
        assertThat(Deviations.average(4.5)).isEqualTo("+4,5");
        assertThat(Deviations.average(-1)).isEqualTo("−1,0");
        assertThat(Deviations.average(0)).isEqualTo("0,0");
        assertThat(Deviations.average(6.333)).isEqualTo("+6,3");
    }
}
