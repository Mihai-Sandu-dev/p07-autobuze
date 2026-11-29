package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

/**
 * Raportul de abatere în browser (DS-autobuze-raport-abatere, D-028, D-036, D-069), pe feed-ul real din Compose:
 * de pe pagina Gării, primul grup. Dacă grupul n-a avut plecări în ultima oră (noaptea), formularul o spune.
 */
class RaportUiTest extends UiTest {

    @Test
    void aLoggedInUserReportsADeviationFromTheStationPage() {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            AuthUiTest.registerAndLogIn(page, "/statie/1051", AuthUiTest.newEmail());

            page.click(".grup a.raporteaza >> nth=0");
            assertThat(page.textContent("h1")).isEqualTo("Raportează o abatere");

            if (page.locator("input[name='plecare']").count() == 0) {
                assertThat(page.textContent("main")).contains("Nicio plecare în ultimele 60 de minute");
                return;
            }
            // fără plecare aleasă: mesajul de sub listă
            page.fill("#ora", "12:00");
            page.click("button:has-text('Trimite raportul')");
            assertThat(page.textContent(".eroare-camp")).contains("Alege o plecare din listă.");

            // ora reală = ora din orar: abaterea 0, în interval
            page.check("input[name='plecare'] >> nth=0");
            String ora = page.textContent(".plecare >> nth=0 >> .ora").strip();
            page.fill("#ora", ora);
            page.click("button:has-text('Trimite raportul')");
            page.waitForURL(url -> url.contains("/statie/1051?raport=trimis"));
            assertThat(page.textContent(".succes")).contains("Raportul a fost trimis.");
        }
    }
}
