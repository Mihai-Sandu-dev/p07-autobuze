package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

/**
 * Planificatorul (DS-autobuze-planificator, D-065) pe feed-ul real din Compose: Metro → Turnișor nu
 * are linie directă, deci itinerariile au un transfer.
 */
class PlanificatorUiTest extends UiTest {

    @Test
    void theHeaderLinksToThePlanner() {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/harta");
            page.click(".antet a:has-text('Planificator')");
            assertThat(page.url()).isEqualTo(BASE_URL + "/planificator");
            assertThat(page.getAttribute(".antet a:has-text('Planificator')", "aria-current")).isEqualTo("page");
        }
    }

    @Test
    void searchingShowsItinerariesWithOneTransfer() {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/planificator");
            // fără diacritice (D-065)
            page.fill("#de-la", "metro");
            page.fill("#pana-la", "Turnisor");
            page.click("button:has-text('Caută itinerarii')");
            page.waitForSelector(".itin");

            assertThat(page.textContent(".rezultate h2")).isEqualTo("Metro → Turnișor");
            assertThat(page.locator(".itin").count()).isBetween(1, 3);
            assertThat(page.textContent(".itin .tip")).isEqualTo("1 transfer");
            assertThat(page.locator(".itin").first().locator(".pas.transfer").count()).isEqualTo(1);
            assertThat(page.inputValue("#de-la")).isEqualTo("Metro");
        }
    }

    @Test
    void nowDisablesTheDateAndTime() {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/planificator");
            assertThat(page.isDisabled("#zi-data")).isTrue();
            assertThat(page.isDisabled("#ora-data")).isTrue();

            page.check("#r-ora");
            assertThat(page.isDisabled("#zi-data")).isFalse();
            assertThat(page.isDisabled("#ora-data")).isFalse();

            page.check("#r-acum");
            assertThat(page.isDisabled("#ora-data")).isTrue();
        }
    }

    @Test
    void aMissingStationIsSaidUnderTheField() {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/planificator");
            page.fill("#de-la", "Metro");
            page.click("button:has-text('Caută itinerarii')");
            page.waitForSelector(".eroare-camp");
            assertThat(page.textContent(".eroare-camp")).isEqualTo("Alege stația de sosire.");
            assertThat(page.getAttribute("#pana-la", "aria-invalid")).isEqualTo("true");
        }
    }
}
