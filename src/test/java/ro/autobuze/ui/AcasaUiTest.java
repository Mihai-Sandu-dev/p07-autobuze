package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

/**
 * „Acasă” (DS-autobuze-acasa, D-062): fiecare favorită e strânsă; click pe rând o desface, click pe nume
 * duce la pagina stației, iar din tastatură linkul și comutatorul se ajung separat. Cere feed-ul real în
 * Compose: Gară (1051) are plecări azi sau mâine la orice oră.
 */
class AcasaUiTest extends UiTest {

    static Page homeWithGara(BrowserContext context) {
        Page page = context.newPage();
        AuthUiTest.registerAndLogIn(page, "/statie/1051", AuthUiTest.newEmail());
        page.click("button:has-text('Adaugă la favorite')");
        page.navigate(BASE_URL + "/");
        return page;
    }

    static boolean open(Page page) {
        return (Boolean) page.evaluate("document.querySelector('.fav details').open");
    }

    /** Un click de mouse în mijlocul plecării din rând (rândul e acoperit de comutator, ca în browser). */
    static void clickOnTheDeparture(Page page) {
        var box = page.locator(".fav-cap .prima").boundingBox();
        page.mouse().click(box.x + box.width / 2, box.y + box.height / 2);
    }

    @Test
    void aClickOnTheRowExpandsTheListAndASecondOneCollapsesIt() {
        try (BrowserContext context = browser.newContext()) {
            Page page = homeWithGara(context);
            assertThat(open(page)).isFalse();
            assertThat(page.isVisible(".fav .randuri")).isFalse();
            assertThat(page.textContent(".fav-cap .prima")).containsPattern("\\d\\d:\\d\\d");

            clickOnTheDeparture(page);
            assertThat(open(page)).isTrue();
            assertThat(page.isVisible(".fav .randuri")).isTrue();
            assertThat(page.url()).isEqualTo(BASE_URL + "/");

            clickOnTheDeparture(page);
            assertThat(open(page)).isFalse();
        }
    }

    @Test
    void aClickOnTheNameOpensTheStationPage() {
        try (BrowserContext context = browser.newContext()) {
            Page page = homeWithGara(context);
            page.click(".fav-cap a:text-is('Gară')");
            page.waitForURL(BASE_URL + "/statie/1051");
        }
    }

    @Test
    void fromTheKeyboardTheLinkAndTheToggleAreSeparateStops() {
        try (BrowserContext context = browser.newContext()) {
            Page page = homeWithGara(context);
            page.focus(".fav-cap a");
            page.keyboard().press("Tab");
            assertThat(page.evaluate("document.activeElement.tagName")).isEqualTo("SUMMARY");
            page.keyboard().press("Enter");
            assertThat(open(page)).isTrue();
            page.keyboard().press("Space");
            assertThat(open(page)).isFalse();
        }
    }
}
