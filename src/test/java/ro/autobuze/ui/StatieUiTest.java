package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

/** Pagina de stație (review UX, punctul 2): pe mobil, harta mică e linkul spre hartă; „Vezi pe hartă” apare de la 600 px. */
class StatieUiTest extends UiTest {

    static boolean mapButtonVisible(int width) {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(width, 800))) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/statie/1051");
            assertThat(page.isVisible("a.harta-mini")).isTrue();
            return page.isVisible(".actiuni .vezi-harta");
        }
    }

    @Test
    void theMapButtonHidesOnMobileNextToTheMiniMap() {
        assertThat(mapButtonVisible(360)).isFalse();
        assertThat(mapButtonVisible(1280)).isTrue();
    }
}
