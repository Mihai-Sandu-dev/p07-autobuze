package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ColorScheme;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * „Trebuiau să treacă” (D-073): restul plecărilor se deschide din tastatură, iar textul are ≥ 4,5:1 pe --color-past.
 * Depinde de ora rulării: fără cel puțin 3 plecări trecute în stația Gară, testul se sare.
 */
class TrecuteUiTest extends UiTest {

    /** Contrastul WCAG între culoarea textului din chenar și fundalul lui. */
    static double contrast(Page page) {
        return ((Number) page.evaluate("""
                () => {
                  const z = document.querySelector('.trecute');
                  const rgb = c => c.match(/\\d+/g).slice(0, 3).map(Number);
                  const lum = ([r, g, b]) => [r, g, b].map(v => { v /= 255; return v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4; })
                    .reduce((s, v, i) => s + v * [0.2126, 0.7152, 0.0722][i], 0);
                  const a = lum(rgb(getComputedStyle(z.querySelector('.trecuta p')).color));
                  const b = lum(rgb(getComputedStyle(z).backgroundColor));
                  return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
                }""")).doubleValue();
    }

    @Test
    void theRestOpensFromTheKeyboardAndTheTextKeepsItsContrast() {
        for (ColorScheme scheme : new ColorScheme[] {ColorScheme.LIGHT, ColorScheme.DARK}) {
            try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(scheme))) {
                Page page = context.newPage();
                page.navigate(BASE_URL + "/statie/1051");
                Assumptions.assumeTrue(page.locator("details.trecute-rest").count() == 1,
                        "acum nu sunt cel puțin 3 plecări trecute în stația Gară");
                assertThat(contrast(page)).as(scheme.toString()).isGreaterThanOrEqualTo(4.5);

                assertThat(page.isVisible("details.trecute-rest .trecuta")).isFalse();
                assertThat(page.innerText("details.trecute-rest > summary")).startsWith("Arată încă ");
                page.focus("details.trecute-rest > summary");
                page.keyboard().press("Enter");
                assertThat(page.isVisible("details.trecute-rest .trecuta")).isTrue();
                assertThat(page.innerText("details.trecute-rest > summary")).isEqualTo("Arată mai puțin");
            }
        }
    }
}
