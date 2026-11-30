package ro.autobuze.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Eticheta liniei (D-071, DESIGN.md): în light, text alb dacă albul are ≥ 4,5:1 pe culoarea liniei, altfel negru;
 * în dark, culoarea liniei amestecată 40% cu suprafața, text alb, procentul scade cu 5 până la ≥ 4,5:1.
 */
class LineColorsTest {

    @Test
    void feedColorsWithEnoughContrastStay() {
        assertThat(LineColors.of("0057A8", "FFFFFF")).isEqualTo(new LineColors("0057A8", "FFFFFF"));
    }

    @Test
    void lowContrastTextSwitchesToBlackOrWhite() {
        // galben cu text alb: ~1,6:1 → negru
        assertThat(LineColors.of("F2C500", "FFFFFF")).isEqualTo(new LineColors("F2C500", "000000"));
        // roșu fără culoare de text (implicit GTFS: negru, ~3,4:1) → alb
        assertThat(LineColors.of("C4161C", null)).isEqualTo(new LineColors("C4161C", "FFFFFF"));
    }

    @Test
    void lineWithoutColorUsesTheGtfsDefaults() {
        assertThat(LineColors.of(null, null)).isEqualTo(new LineColors("FFFFFF", "000000"));
        assertThat(LineColors.of("", " ")).isEqualTo(new LineColors("FFFFFF", "000000"));
    }

    @Test
    void lowercaseHexIsNormalised() {
        assertThat(LineColors.of("0057a8", "ffffff")).isEqualTo(new LineColors("0057A8", "FFFFFF"));
    }

    @Test
    void lightTextIsWhiteFromFourAndAHalfToOneOtherwiseBlack() {
        // D-071: pragul e 4,5:1 pe alb; route_text_color din feed nu mai contează
        assertThat(LineColors.contrast("767676", LineColors.WHITE)).isGreaterThanOrEqualTo(4.5);
        assertThat(LineColors.of("767676", "000000").text()).isEqualTo("FFFFFF");
        assertThat(LineColors.contrast("777777", LineColors.WHITE)).isLessThan(4.5);
        assertThat(LineColors.of("777777", "FFFFFF").text()).isEqualTo("000000");
        // roșu cu text negru în feed (6,0:1 pe alb) → alb
        assertThat(LineColors.of("C4161C", "000000").text()).isEqualTo("FFFFFF");
        // verde: albul are ~3,5:1, sub prag (fără excepția de 3:1) → negru
        assertThat(LineColors.of("2E9E44", "FFFFFF").text()).isEqualTo("000000");
    }

    @Test
    void darkBackgroundIsFortyPercentLineColorOnTheDarkSurface() {
        assertThat(LineColors.of("C4161C", null).darkBackground()).isEqualTo("5E202A");
        assertThat(LineColors.of("0057A8", null).darkBackground()).isEqualTo("103A62");
        assertThat(LineColors.of("F2C500", null).darkBackground()).isEqualTo("70661F");
        assertThat(LineColors.contrast("70661F", LineColors.WHITE)).isGreaterThanOrEqualTo(4.5);
    }

    @Test
    void darkMixDropsByFivePointsUntilWhiteReachesFourAndAHalf() {
        // alb 40% → 767D85, ~4,2:1; 35% → 6A737B, ~4,8:1
        assertThat(LineColors.contrast("767D85", LineColors.WHITE)).isLessThan(4.5);
        assertThat(LineColors.of(null, null).darkBackground()).isEqualTo("6A737B");
        assertThat(LineColors.contrast("6A737B", LineColors.WHITE)).isGreaterThanOrEqualTo(4.5);
    }

    @Test
    void darkSurfaceIsTheDarkSurfaceToken() throws IOException {
        String tokens = Files.readString(Path.of("src/main/resources/static/css/tokens.css"));
        String dark = tokens.substring(tokens.indexOf(":root[data-theme=\"dark\"]"));
        assertThat(dark).contains("--color-surface: #" + LineColors.DARK_SURFACE.toLowerCase() + ";");
    }
}
