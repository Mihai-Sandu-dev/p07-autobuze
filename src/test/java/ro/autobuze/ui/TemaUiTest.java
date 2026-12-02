package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ColorScheme;
import org.junit.jupiter.api.Test;

/** Butonul de temă (D-039): după sistem, comută light/dark, alegerea rămâne în browser. */
class TemaUiTest extends UiTest {

    static Page open(BrowserContext context) {
        Page page = context.newPage();
        page.navigate(BASE_URL + "/");
        return page;
    }

    static String pressed(Page page) {
        return page.getAttribute("button[aria-label='Temă întunecată']", "aria-pressed");
    }

    static String background(Page page) {
        return (String) page.evaluate("getComputedStyle(document.body).backgroundColor");
    }

    static String themeColors(Page page) {
        return (String) page.evaluate(
                "[...document.querySelectorAll('meta[name=theme-color]')].map(m => m.content).join(',')");
    }

    @Test
    void phoneBarColorFollowsTheThemeButton() {
        // D-081: fără alegere, câte o culoare pe temă; după buton, ambele meta au culoarea temei alese
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(ColorScheme.LIGHT))) {
            Page page = open(context);
            assertThat(themeColors(page)).isEqualTo("#f3f8fc,#111a23");

            page.click("button[aria-label='Temă întunecată']");
            assertThat(themeColors(page)).isEqualTo("#111a23,#111a23");

            page.reload();
            assertThat(themeColors(page)).isEqualTo("#111a23,#111a23");

            page.click("button[aria-label='Temă întunecată']");
            assertThat(themeColors(page)).isEqualTo("#f3f8fc,#f3f8fc");
        }
    }

    @Test
    void firstVisitFollowsTheSystemTheme() {
        try (BrowserContext dark = browser.newContext(new Browser.NewContextOptions().setColorScheme(ColorScheme.DARK));
             BrowserContext light = browser.newContext(new Browser.NewContextOptions().setColorScheme(ColorScheme.LIGHT))) {
            Page d = open(dark);
            Page l = open(light);
            assertThat(pressed(d)).isEqualTo("true");
            assertThat(pressed(l)).isEqualTo("false");
            assertThat(background(d)).isEqualTo("rgb(17, 26, 35)");   // --color-bg dark #111a23 (D-042)
            assertThat(background(l)).isEqualTo("rgb(243, 248, 252)"); // --color-bg light #f3f8fc (D-042)
        }
    }

    @Test
    void buttonSwitchesThemeAndTheChoiceSurvivesReload() {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(ColorScheme.LIGHT))) {
            Page page = open(context);
            page.click("button[aria-label='Temă întunecată']");
            assertThat(pressed(page)).isEqualTo("true");
            assertThat(page.evaluate("document.documentElement.dataset.theme")).isEqualTo("dark");
            assertThat(page.evaluate("localStorage.getItem('tema')")).isEqualTo("dark");
            assertThat(background(page)).isEqualTo("rgb(17, 26, 35)");

            page.reload();
            assertThat(pressed(page)).isEqualTo("true");
            assertThat(background(page)).isEqualTo("rgb(17, 26, 35)");

            page.click("button[aria-label='Temă întunecată']");
            assertThat(pressed(page)).isEqualTo("false");
            assertThat(page.evaluate("localStorage.getItem('tema')")).isEqualTo("light");
        }
    }

    @Test
    void savedChoiceWinsOverTheSystem() {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(ColorScheme.DARK))) {
            Page page = open(context);
            page.evaluate("localStorage.setItem('tema', 'light')");
            page.reload();
            assertThat(pressed(page)).isEqualTo("false");
            assertThat(background(page)).isEqualTo("rgb(243, 248, 252)");
        }
    }

    /** Fundalul și textul etichetei liniei, apoi valorile din variabilele puse de server (D-071). */
    static String[] label(Page page) {
        page.navigate(BASE_URL + "/statie/1051");
        @SuppressWarnings("unchecked")
        java.util.List<String> v = (java.util.List<String>) page.evaluate("""
                () => {
                  const e = document.querySelector('.grup .eticheta');
                  const s = getComputedStyle(e);
                  const probe = document.createElement('span');
                  e.parentNode.appendChild(probe);
                  probe.style.color = e.style.getPropertyValue('--eticheta');
                  const light = getComputedStyle(probe).color;
                  probe.style.color = e.style.getPropertyValue('--eticheta-dark');
                  const dark = getComputedStyle(probe).color;
                  probe.remove();
                  return [s.backgroundColor, s.color, light, dark];
                }""");
        return v.toArray(String[]::new);
    }

    @Test
    void lineLabelUsesTheMixedBackgroundAndWhiteTextInDark() {
        try (BrowserContext dark = browser.newContext(new Browser.NewContextOptions().setColorScheme(ColorScheme.DARK));
             BrowserContext light = browser.newContext(new Browser.NewContextOptions().setColorScheme(ColorScheme.LIGHT))) {
            String[] d = label(dark.newPage());
            assertThat(d[0]).isEqualTo(d[3]);
            assertThat(d[1]).isEqualTo("rgb(255, 255, 255)");
            String[] l = label(light.newPage());
            assertThat(l[0]).isEqualTo(l[2]);
            assertThat(l[1]).isIn("rgb(255, 255, 255)", "rgb(0, 0, 0)");
            assertThat(l[0]).isNotEqualTo(d[0]);

            Page chosen = light.newPage();
            chosen.navigate(BASE_URL + "/");
            chosen.evaluate("localStorage.setItem('tema', 'dark')");
            assertThat(label(chosen)[0]).isEqualTo(d[3]);
        }
    }
}
