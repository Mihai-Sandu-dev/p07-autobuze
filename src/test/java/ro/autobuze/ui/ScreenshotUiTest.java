package ro.autobuze.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ColorScheme;
import com.microsoft.playwright.options.LoadState;
import java.nio.file.Path;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Screenshot-uri light și dark, la 360 și 1280 px (D-029), în docs/design/screens/ ca
 * {@code <nume>.<light|dark>.<360|1280>.png}.
 * Harta: așteaptă markerele și tile-urile OSM (din rețea).
 * Pagina de stație: Gară (stop_id 1051), stația cu cele mai multe plecări din feed-ul Tursib;
 * cere feed-ul real importat în Compose.
 */
class ScreenshotUiTest extends UiTest {

    static final Path SCREENS = Path.of("docs/design/screens");

    @ParameterizedTest(name = "{0} · {1} · {2} px")
    @CsvSource({
        "DS-autobuze-harta, /harta, light, 360", "DS-autobuze-harta, /harta, light, 1280",
        "DS-autobuze-harta, /harta, dark, 360", "DS-autobuze-harta, /harta, dark, 1280",
        "DS-autobuze-statie, /statie/1051, light, 360", "DS-autobuze-statie, /statie/1051, light, 1280",
        "DS-autobuze-statie, /statie/1051, dark, 360", "DS-autobuze-statie, /statie/1051, dark, 1280",
        "DS-autobuze-login, /autentificare, light, 360", "DS-autobuze-login, /autentificare, light, 1280",
        "DS-autobuze-login, /autentificare, dark, 360", "DS-autobuze-login, /autentificare, dark, 1280",
        "DS-autobuze-inregistrare, /inregistrare, light, 360", "DS-autobuze-inregistrare, /inregistrare, light, 1280",
        "DS-autobuze-inregistrare, /inregistrare, dark, 360", "DS-autobuze-inregistrare, /inregistrare, dark, 1280",
        "DS-autobuze-linie, /linie/19, light, 360", "DS-autobuze-linie, /linie/19, light, 1280",
        "DS-autobuze-linie, /linie/19, dark, 360", "DS-autobuze-linie, /linie/19, dark, 1280",
        "DS-autobuze-planificator, /planificator?de=Casa Armatei&la=Turnișor, light, 360",
        "DS-autobuze-planificator, /planificator?de=Casa Armatei&la=Turnișor, light, 1280",
        "DS-autobuze-planificator, /planificator?de=Casa Armatei&la=Turnișor, dark, 360",
        "DS-autobuze-planificator, /planificator?de=Casa Armatei&la=Turnișor, dark, 1280",
        "DS-autobuze-eroare, /nimic, light, 360", "DS-autobuze-eroare, /nimic, light, 1280",
        "DS-autobuze-eroare, /nimic, dark, 360", "DS-autobuze-eroare, /nimic, dark, 1280",
    })
    void screenshot(String name, String path, String scheme, int width) {
        var options = new Browser.NewContextOptions()
                .setColorScheme("dark".equals(scheme) ? ColorScheme.DARK : ColorScheme.LIGHT)
                .setViewportSize(width, 800)
                .setLocale("ro-RO").setTimezoneId("Europe/Bucharest"); // dată și oră ca în România (review UX, 17)
        try (BrowserContext context = browser.newContext(options)) {
            Page page = context.newPage();
            page.navigate(BASE_URL + path);
            page.waitForLoadState(LoadState.NETWORKIDLE);
            page.screenshot(new Page.ScreenshotOptions()
                    .setFullPage(true)
                    .setPath(SCREENS.resolve(name + "." + scheme + "." + width + ".png")));
        }
    }

    /** „Acasă” cere un cont: unul nou la fiecare rulare, cu Gară (1051) la favorite. */
    @ParameterizedTest(name = "DS-autobuze-acasa · {0} · {1} px")
    @CsvSource({"light, 360", "light, 1280", "dark, 360", "dark, 1280"})
    void homeScreenshot(String scheme, int width) {
        var options = new Browser.NewContextOptions()
                .setColorScheme("dark".equals(scheme) ? ColorScheme.DARK : ColorScheme.LIGHT)
                .setViewportSize(width, 800)
                .setLocale("ro-RO").setTimezoneId("Europe/Bucharest"); // dată și oră ca în România (review UX, 17)
        try (BrowserContext context = browser.newContext(options)) {
            Page page = context.newPage();
            AuthUiTest.registerAndLogIn(page, "/statie/1051", AuthUiTest.newEmail());
            page.click("button:has-text('Adaugă la favorite')");
            page.navigate(BASE_URL + "/");
            page.waitForLoadState(LoadState.NETWORKIDLE);
            page.screenshot(new Page.ScreenshotOptions()
                    .setFullPage(true)
                    .setPath(SCREENS.resolve("DS-autobuze-acasa." + scheme + "." + width + ".png")));
        }
    }

    /** Formularul de raport cere un cont: unul nou la fiecare rulare, din primul grup al Gării (1051). */
    @ParameterizedTest(name = "DS-autobuze-raport-abatere · {0} · {1} px")
    @CsvSource({"light, 360", "light, 1280", "dark, 360", "dark, 1280"})
    void reportScreenshot(String scheme, int width) {
        var options = new Browser.NewContextOptions()
                .setColorScheme("dark".equals(scheme) ? ColorScheme.DARK : ColorScheme.LIGHT)
                .setViewportSize(width, 800)
                .setLocale("ro-RO").setTimezoneId("Europe/Bucharest"); // dată și oră ca în România (review UX, 17)
        try (BrowserContext context = browser.newContext(options)) {
            Page page = context.newPage();
            AuthUiTest.registerAndLogIn(page, "/statie/1051", AuthUiTest.newEmail());
            page.click(".grup a.raporteaza >> nth=0");
            page.waitForLoadState(LoadState.NETWORKIDLE);
            page.screenshot(new Page.ScreenshotOptions()
                    .setFullPage(true)
                    .setPath(SCREENS.resolve("DS-autobuze-raport-abatere." + scheme + "." + width + ".png")));
        }
    }

    /**
     * Pagina de admin cere contul de admin al aplicației din Compose (D-055): ADMIN_EMAIL și ADMIN_PASSWORD în
     * mediul testului, aceleași ca la pornirea Compose. Fără ele, screenshot-ul se sare.
     */
    @ParameterizedTest(name = "DS-autobuze-admin · {0} · {1} px")
    @CsvSource({"light, 360", "light, 1280", "dark, 360", "dark, 1280"})
    void adminScreenshot(String scheme, int width) {
        String email = System.getenv("ADMIN_EMAIL");
        String password = System.getenv("ADMIN_PASSWORD");
        org.junit.jupiter.api.Assumptions.assumeTrue(email != null && !email.isBlank() && password != null,
                "ADMIN_EMAIL și ADMIN_PASSWORD lipsesc din mediul testului");
        var options = new Browser.NewContextOptions()
                .setColorScheme("dark".equals(scheme) ? ColorScheme.DARK : ColorScheme.LIGHT)
                .setViewportSize(width, 800)
                .setLocale("ro-RO").setTimezoneId("Europe/Bucharest"); // dată și oră ca în România (review UX, 17)
        try (BrowserContext context = browser.newContext(options)) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/autentificare?inapoi=/admin");
            page.fill("#email", email);
            page.fill("#parola", password);
            page.click("button:text-is('Autentifică-te')");
            page.waitForURL(BASE_URL + "/admin");
            page.waitForLoadState(LoadState.NETWORKIDLE);
            page.screenshot(new Page.ScreenshotOptions()
                    .setFullPage(true)
                    .setPath(SCREENS.resolve("DS-autobuze-admin." + scheme + "." + width + ".png")));
        }
    }
}
