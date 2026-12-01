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
 * Amendamentul din 2026-12-01: ora principală ≈ 1,7× orele 2 și 3 (700 față de 400, acestea estompate), „în X min”
 * principal 600 în culoarea textului; la 360 și 1280 px nimic nu trece pe două rânduri.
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
                      minContrast: Math.min(...texts),
                      typo: (() => {
                        const s = sel => { const e = g.querySelector(sel); return e ? getComputedStyle(e) : null; };
                        const main = s('.urmatoarea .ora'), mainWhen = s('.urmatoarea .cand'), other = s('.altele .ora'),
                              otherWhen = s('.altele .cand');
                        const oneLine = [...g.querySelectorAll('.urmatoarea .ora, .altele .ora, .cand')]
                          .every(e => e.getClientRects().length > 0 && e.getBoundingClientRect().height
                            < parseFloat(getComputedStyle(e).lineHeight) * 1.5);
                        return {
                          mainWeight: main.fontWeight,
                          mainWhenWeight: mainWhen.fontWeight,
                          mainWhenIsText: rgb(mainWhen.color).join() === color('var(--color-text)').join(),
                          ratio: other ? parseFloat(main.fontSize) / parseFloat(other.fontSize) : null,
                          otherWeight: other ? other.fontWeight : null,
                          otherMuted: other ? rgb(other.color).join() === color('var(--color-text-muted)').join() : null,
                          otherWhenMuted: otherWhen ? rgb(otherWhen.color).join() === color('var(--color-text-muted)').join() : null,
                          oneLine
                        };
                      })()
                    };
                  });
                  probe.remove();
                  return out;
                }""", percent);
    }

    @Test
    void theCardIsTintedWithTheLineColorAndTheMainTimeStandsOutByTypography() {
        Map<ColorScheme, Integer> percent = Map.of(ColorScheme.LIGHT, 5, ColorScheme.DARK, 4);
        for (ColorScheme scheme : new ColorScheme[] {ColorScheme.LIGHT, ColorScheme.DARK}) {
          for (int width : new int[] {360, 1280}) {
            try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(scheme)
                    .setViewportSize(width, 800))) {
                Page page = context.newPage();
                page.navigate(BASE_URL + "/statie/1051");
                List<Map<String, Object>> cards = cards(page, percent.get(scheme));
                Assumptions.assumeFalse(cards.isEmpty(), "acum nu sunt plecări în stația Gară");
                for (Map<String, Object> c : cards) {
                    String at = scheme + " " + width + "px ";
                    @SuppressWarnings("unchecked")
                    Map<String, Object> t = (Map<String, Object>) c.get("typo");
                    // amendamentul D-078: ierarhia orelor doar prin tipografie
                    assertThat(t.get("mainWeight")).as(at + "grosimea orei principale").isEqualTo("700");
                    assertThat(t.get("mainWhenWeight")).as(at + "grosimea „în X min” principal").isEqualTo("600");
                    assertThat(t.get("mainWhenIsText")).as(at + "„în X min” principal în culoarea textului").isEqualTo(true);
                    if (t.get("ratio") != null) {
                        assertThat(((Number) t.get("ratio")).doubleValue()).as(at + "ora principală față de celelalte")
                                .isBetween(1.6, 1.8);
                        assertThat(t.get("otherWeight")).as(at + "grosimea orelor 2 și 3").isEqualTo("400");
                        assertThat(t.get("otherMuted")).as(at + "orele 2 și 3 estompate").isEqualTo(true);
                    }
                    if (t.get("otherWhenMuted") != null) {
                        assertThat(t.get("otherWhenMuted")).as(at + "„în X min” la orele 2 și 3 estompat").isEqualTo(true);
                    }
                    assertThat(t.get("oneLine")).as(at + "orele și „în X min” pe un singur rând").isEqualTo(true);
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
}
