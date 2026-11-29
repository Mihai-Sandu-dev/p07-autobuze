package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.BoundingBox;
import org.junit.jupiter.api.Test;

/**
 * Antetul pe mobil (DS-autobuze-antet, cerut de autor 2026-11-30): sub 700 px, rândul 1 are logo-ul și butonul de
 * temă, rândul 2 toate linkurile, pe un singur rând care se derulează dacă nu încape, cu linkul curent vizibil.
 */
class AntetUiTest extends UiTest {

    static BoundingBox box(Page page, String selector) {
        return page.locator(selector).first().boundingBox();
    }

    static double middle(BoundingBox b) {
        return b.y + b.height / 2;
    }

    /** Butonul de temă pe rândul logo-ului; toate linkurile pe un singur rând, sub el. */
    static void assertTwoRows(Page page) {
        BoundingBox brand = box(page, ".antet .brand");
        BoundingBox tema = box(page, ".antet .tema");
        assertThat(Math.abs(middle(tema) - middle(brand))).as("tema pe rândul logo-ului").isLessThan(4);
        assertThat(tema.x).as("tema în dreapta").isGreaterThan(brand.x + brand.width);
        var links = page.locator(".antet nav a, .antet nav button");
        double firstMiddle = middle(links.first().boundingBox());
        assertThat(firstMiddle).as("linkurile sub logo").isGreaterThan(brand.y + brand.height);
        for (int i = 0; i < links.count(); i++) {
            assertThat(Math.abs(middle(links.nth(i).boundingBox()) - firstMiddle)).as("linkul %d pe același rând", i)
                    .isLessThan(2);
        }
    }

    @Test
    void onAPhoneTheThemeButtonIsOnTheLogoRowForAVisitorAndAUser() {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(360, 800))) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/harta");
            assertTwoRows(page);

            AuthUiTest.registerAndLogIn(page, "/planificator", AuthUiTest.newEmail());
            assertTwoRows(page);
        }
    }

    @Test
    void at320TheCurrentLinkIsVisibleInTheScrollingRow() {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(320, 700))) {
            Page page = context.newPage();
            AuthUiTest.registerAndLogIn(page, "/planificator", AuthUiTest.newEmail());
            assertTwoRows(page);
            BoundingBox nav = box(page, ".antet nav");
            BoundingBox current = box(page, ".antet nav a[aria-current='page']");
            assertThat(current.x).isGreaterThanOrEqualTo(nav.x - 1);
            assertThat(current.x + current.width).isLessThanOrEqualTo(nav.x + nav.width + 1);
            // pagina nu se derulează orizontal: doar rândul de linkuri
            assertThat((Number) page.evaluate("document.documentElement.scrollWidth")).satisfies(
                    w -> assertThat(w.intValue()).isLessThanOrEqualTo(320));
        }
    }

    @Test
    void onDesktopTheHeaderStaysOneRow() {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1280, 800))) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/harta");
            BoundingBox brand = box(page, ".antet .brand");
            BoundingBox link = box(page, ".antet nav a");
            BoundingBox tema = box(page, ".antet .tema");
            assertThat(Math.abs(middle(link) - middle(brand))).isLessThan(6);
            assertThat(Math.abs(middle(tema) - middle(brand))).isLessThan(6);
        }
    }
}
