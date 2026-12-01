package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ColorScheme;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * D-078 pe tot site-ul: pe ecranele cu carduri ale unei linii (stația, linia) niciun card nu are bandă colorată pe
 * margine (bordură groasă, umbră inset sau pseudo-element îngust); cardul liniei (.sens-bloc) are nuanța plată ca
 * .grup (5% light / 4% dark) și textul din antetul lui rămâne la ≥ 4,5:1.
 */
class FaraBandaUiTest extends UiTest {

    static final String CARDURI = ".grup, .sens-bloc, .fav, .itin, .stare, .card, .trecute, .harta-mini";

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> cards(Page page, int percent) {
        return (List<Map<String, Object>>) page.evaluate("""
                ([sel, p]) => {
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
                  const out = [...document.querySelectorAll(sel)].map(el => {
                    const cs = getComputedStyle(el);
                    const band = ['Top', 'Right', 'Bottom', 'Left'].some(s => parseFloat(cs['border' + s + 'Width']) > 1)
                      || cs.boxShadow.includes('inset')
                      || ['::before', '::after'].some(pe => {
                        const ps = getComputedStyle(el, pe);
                        if (ps.content === 'none' || ps.display === 'none') return false;
                        const w = parseFloat(ps.width), h = parseFloat(ps.height);
                        return ps.backgroundColor !== 'rgba(0, 0, 0, 0)' && (w <= 8 || h <= 8);
                      });
                    const r = { cls: el.className, band };
                    if (el.matches('.sens-bloc')) {
                      const line = el.style.getPropertyValue('--linie') ? color(el.style.getPropertyValue('--linie')) : surface;
                      const expected = line.map((v, i) => v * p / 100 + surface[i] * (100 - p) / 100);
                      const actual = rgb(cs.backgroundColor);
                      r.offBy = Math.max(...actual.map((v, i) => Math.abs(v - expected[i])));
                      r.minContrast = Math.min(...[...el.querySelectorAll(':scope > summary, :scope > summary small')]
                        .map(e => contrast(rgb(getComputedStyle(e).color), actual)));
                    }
                    return r;
                  });
                  probe.remove();
                  return out;
                }""", List.of(CARDURI, percent));
    }

    @Test
    void noCardHasAColoredEdgeBandOnTheStationAndLinePages() {
        Map<ColorScheme, Integer> percent = Map.of(ColorScheme.LIGHT, 5, ColorScheme.DARK, 4);
        for (ColorScheme scheme : new ColorScheme[] {ColorScheme.LIGHT, ColorScheme.DARK}) {
            try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(scheme))) {
                Page page = context.newPage();
                for (String path : List.of("/statie/1051", "/linie/19", "/linie/117")) {
                    page.navigate(BASE_URL + path);
                    List<Map<String, Object>> cards = cards(page, percent.get(scheme));
                    assertThat(cards).as(scheme + " " + path + " carduri").isNotEmpty();
                    for (Map<String, Object> c : cards) {
                        String at = scheme + " " + path + " ." + c.get("cls") + " ";
                        assertThat(c.get("band")).as(at + "bandă colorată pe margine").isEqualTo(false);
                        if (c.containsKey("offBy")) {
                            assertThat(((Number) c.get("offBy")).doubleValue()).as(at + "nuanța cardului").isLessThanOrEqualTo(1.5);
                            assertThat(((Number) c.get("minContrast")).doubleValue()).as(at + "contrastul textului")
                                    .isGreaterThanOrEqualTo(4.5);
                        }
                    }
                }
            }
        }
    }
}
