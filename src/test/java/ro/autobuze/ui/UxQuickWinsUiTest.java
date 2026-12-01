package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * Quick win-urile din docs/design/UX-REVIEW.md alese de autor (D-080): QW1 (numele favoritei fără plecări nu se rupe
 * pe litere), QW2 (zoom-ul hărții ≥ 44 px pe touch), QW5 (ținte ≥ 24 px, „Arată încă N” ≥ 44 px), QW7 (erorile
 * raportului cu role="alert"). Pe feed-ul real din Compose; 2548 = IFM-Bilstein Sosire, fără plecări.
 */
class UxQuickWinsUiTest extends UiTest {

    static Browser.NewContextOptions phone() {
        return new Browser.NewContextOptions().setViewportSize(360, 780).setHasTouch(true);
    }

    /** Înălțimea și lățimea fiecărui element care se potrivește selectorului. */
    @SuppressWarnings("unchecked")
    static List<Map<String, Number>> boxes(Page page, String selector) {
        return (List<Map<String, Number>>) page.evaluate("s => [...document.querySelectorAll(s)]"
                + ".filter(e => e.getClientRects().length > 0)"
                + ".map(e => { const r = e.getBoundingClientRect(); return { w: r.width, h: r.height }; })", selector);
    }

    @Test
    void qw1TheNameOfAFavouriteWithoutDeparturesIsNotBrokenInsideAWord() {
        try (BrowserContext context = browser.newContext(phone())) {
            Page page = context.newPage();
            AuthUiTest.registerAndLogIn(page, "/statie/2548", AuthUiTest.newEmail());
            page.click("button:has-text('Adaugă la favorite')");
            page.navigate(BASE_URL + "/");
            assertThat(page.textContent(".fav-cap .nota")).contains("Nicio plecare azi sau mâine.");
            // fiecare cuvânt din nume stă pe un singur rând (un Range pe cuvânt are un singur dreptunghi)
            Object broken = page.evaluate("""
                    () => {
                      const a = document.querySelector('.fav-cap h2 a');
                      const text = a.firstChild.nodeType === 3 ? a.firstChild : [...a.childNodes].find(n => n.nodeType === 3);
                      const out = [];
                      for (const m of text.textContent.matchAll(/\\S+/g)) {
                        const r = document.createRange();
                        r.setStart(text, m.index); r.setEnd(text, m.index + m[0].length);
                        const lines = new Set([...r.getClientRects()].map(x => Math.round(x.top)));
                        if (lines.size > 1) out.push(m[0]);
                      }
                      return out;
                    }""");
            assertThat((List<?>) broken).as("cuvinte rupte în numele favoritei").isEmpty();
        }
    }

    @Test
    void qw2TheMapZoomButtonsAreAtLeast44PxOnTouch() {
        try (BrowserContext context = browser.newContext(phone())) {
            Page page = context.newPage();
            for (String path : List.of("/harta", "/linie/19")) {
                page.navigate(BASE_URL + path);
                page.waitForSelector(".leaflet-touch .leaflet-bar a");
                List<Map<String, Number>> zoom = boxes(page, ".leaflet-bar a");
                assertThat(zoom).as(path + " butoane de zoom").isNotEmpty();
                for (Map<String, Number> b : zoom) {
                    assertThat(b.get("w").doubleValue()).as(path + " lățimea zoom").isGreaterThanOrEqualTo(44);
                    assertThat(b.get("h").doubleValue()).as(path + " înălțimea zoom").isGreaterThanOrEqualTo(44);
                }
            }
        }
    }

    @Test
    void qw5AndQw7TouchTargetsAndAnnouncedErrors() {
        try (BrowserContext context = browser.newContext(phone())) {
            Page page = context.newPage();
            AuthUiTest.registerAndLogIn(page, "/statie/1054", AuthUiTest.newEmail());
            // „Trebuiau să treacă” depinde de ora rulării: verificăm ce există acum
            for (Map<String, Number> b : boxes(page, ".trecute-rest > summary")) {
                assertThat(b.get("h").doubleValue()).as("„Arată încă N”").isGreaterThanOrEqualTo(44);
            }
            for (Map<String, Number> b : boxes(page, ".trecuta p a")) {
                assertThat(b.get("h").doubleValue()).as("„A venit? Raportează”").isGreaterThanOrEqualTo(24);
            }

            page.click(".grup a.raporteaza >> nth=0");
            for (Map<String, Number> b : boxes(page, ".alt a")) {
                assertThat(b.get("h").doubleValue()).as("„Înapoi la stația…”").isGreaterThanOrEqualTo(24);
            }
            Assumptions.assumeTrue(page.locator("input[name='plecare']").count() > 0,
                    "nicio plecare în ultimele 60 de minute: formularul nu are erori de arătat");
            page.click("button:has-text('Trimite raportul')");
            assertThat(page.locator(".eroare-camp").count()).as("erori afișate").isPositive();
            assertThat(page.locator(".eroare-camp:not([role='alert'])").count()).as("erori fără role=alert").isZero();
        }
    }
}
