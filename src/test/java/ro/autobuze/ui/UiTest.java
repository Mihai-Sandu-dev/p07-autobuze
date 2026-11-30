package ro.autobuze.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;

/**
 * Testele de UI rulează cu Playwright headless pe aplicația pornită în Docker Compose
 * (D-029): {@code docker compose up -d}, apoi {@code ./mvnw test -Pui}.
 */
@Tag("ui")
abstract class UiTest {

    static final String BASE_URL = System.getProperty("base.url", "http://localhost:8080");

    static Playwright playwright;
    static Browser browser;

    @BeforeAll
    static void startBrowser() {
        playwright = Playwright.create();
        // câmpurile de dată și oră din Chromium headless urmează limba procesului (LANG), nu locale-ul contextului (review UX, 17)
        browser = playwright.chromium().launch(new com.microsoft.playwright.BrowserType.LaunchOptions()
                .setArgs(java.util.List.of("--lang=ro-RO")).setEnv(java.util.Map.of("LANG", "ro_RO.UTF-8")));
    }

    @AfterAll
    static void stopBrowser() {
        playwright.close();
    }
}
