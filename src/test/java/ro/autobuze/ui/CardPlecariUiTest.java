package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ColorScheme;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * Cardul de plecări (D-078): fără bandă sus, fundal plat cu 5% (light) / 4% (dark) culoarea liniei peste
 * --color-surface, fără cutie în jurul orei principale, ceasul doar la ora principală, textul la ≥ 4,5:1.
 */
class CardPlecariUiTest extends UiTest {

    /** Pentru fiecare card: grosimea bordurii de sus, fundalul real și cel așteptat, cutia orei, ceasurile, contrastul minim. */
    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> cards(Page page, int percent) {
        return (List<Map<String, Object>>) page.evaluate("""
                (p) => {
                  const rgb = c => c.startsWith('color(')
                    ? c.match(/[\\d.]+/g).slice(0, 3).map(v => Math.round(Number(v) * 255))
                    : c.match(/[\\d.]+/g).slice(0, 3).map(Number);
                  const lum = ([r, g, b]) => [r, g, b].map(v => { v /= 255; return v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4; })
                    .reduce((s, v, i) => s + v * [0.2126, 0.7152, 0.0722][i], 0);
                  const contrast = (a, b) => { const x = lum(a), y = lum(b); return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05); };
                  const probe = document.createElement('span');
                  document.body.append(probe);
                  const color = v => { probe.style.color = v; return rgb(getComputedStyle(probe).color); };
                  const surface = color('var(--color-surface)');
                  const out = [...document.querySelectorAll('.plecari .grup')].map(g => {
                    const line = color(g.style.getPropertyValue('--linie'));
                    const expected = line.map((v, i) => v * p / 100 + surface[i] * (100 - p) / 100);
                    const actual = rgb(getComputedStyle(g).backgroundColor);
                    const texts = [...g.querySelectorAll('.sens, .sens small, .ora, .cand, .chip-maine')]
                      .map(e => contrast(rgb(getComputedStyle(e).color), actual));
                    return {
                      border: getComputedStyle(g).borderTopWidth,
                      offBy: Math.max(...actual.map((v, i) => Math.abs(v - expected[i]))),
                      box: getComputedStyle(g.querySelector('.urmatoarea')).backgroundColor,
                      mainClock: g.querySelectorAll('.urmatoarea .ic').length + g.querySelectorAll('.urmatoarea .chip-maine').length,
                      otherClocks: g.querySelectorAll('.altele .ic').length,
                      minContrast: Math.min(...texts)
                    };
                  });
                  probe.remove();
                  return out;
                }""", percent);
    }

    @Test
    void theCardIsTintedWithTheLineColorWithoutTheBandOrTheInnerBox() {
        Map<ColorScheme, Integer> percent = Map.of(ColorScheme.LIGHT, 5, ColorScheme.DARK, 4);
        for (ColorScheme scheme : new ColorScheme[] {ColorScheme.LIGHT, ColorScheme.DARK}) {
            try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(scheme))) {
                Page page = context.newPage();
                page.navigate(BASE_URL + "/statie/1051");
                List<Map<String, Object>> cards = cards(page, percent.get(scheme));
                Assumptions.assumeFalse(cards.isEmpty(), "acum nu sunt plecări în stația Gară");
                for (Map<String, Object> c : cards) {
                    assertThat(c.get("border")).as(scheme + " banda de sus").isEqualTo("0px");
                    assertThat(((Number) c.get("offBy")).doubleValue()).as(scheme + " nuanța cardului").isLessThanOrEqualTo(1.5);
                    assertThat(c.get("box")).as(scheme + " cutia orei principale").isEqualTo("rgba(0, 0, 0, 0)");
                    assertThat(((Number) c.get("mainClock")).intValue()).as(scheme + " ceasul orei principale").isEqualTo(1);
                    assertThat(((Number) c.get("otherClocks")).intValue()).as(scheme + " ceasul celorlalte plecări").isZero();
                    assertThat(((Number) c.get("minContrast")).doubleValue()).as(scheme + " contrastul textului")
                            .isGreaterThanOrEqualTo(4.5);
                }
            }
        }
    }
}
