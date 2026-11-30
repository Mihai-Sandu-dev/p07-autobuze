package ro.autobuze.ui;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.ColorScheme;
import com.microsoft.playwright.options.ReducedMotion;
import java.util.List;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/**
 * Rafinarea designului (D-042 ajustată, D-075): pastila secțiunii în antet pe fiecare pagină, plutirea butoanelor și a
 * cardurilor clicabile (oprită la prefers-reduced-motion), tab-urile orarului pe mobil.
 */
class RafinareUiTest extends UiTest {

    /** Textul linkului cu aria-current, valoarea lui și dacă fundalul e --color-surface (pastila). */
    static List<String> current(Page page) {
        @SuppressWarnings("unchecked")
        List<String> v = (List<String>) page.evaluate("""
                () => {
                  const a = document.querySelector('.antet nav a[aria-current]');
                  if (!a) return ['', '', 'false'];
                  const probe = document.createElement('span');
                  probe.style.background = 'var(--color-surface)';
                  document.body.append(probe);
                  const surface = getComputedStyle(probe).backgroundColor;
                  probe.remove();
                  return [a.textContent.trim(), a.getAttribute('aria-current'),
                          String(getComputedStyle(a).backgroundColor === surface)];
                }""");
        return v;
    }

    static void expect(Page page, String path, String link, String value) {
        page.navigate(BASE_URL + path);
        assertThat(current(page)).as(path).containsExactly(link, value, "true");
    }

    @Test
    void theCurrentSectionIsAPillOnEveryPage() {
        for (ColorScheme scheme : new ColorScheme[] {ColorScheme.LIGHT, ColorScheme.DARK}) {
            try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setColorScheme(scheme))) {
                Page page = context.newPage();
                expect(page, "/harta", "Hartă", "page");
                expect(page, "/statie/1051", "Hartă", "true");
                expect(page, "/linie/19", "Hartă", "true");
                expect(page, "/planificator", "Planificator", "page");
                expect(page, "/autentificare", "Autentificare", "page");
                expect(page, "/inregistrare", "Autentificare", "true");

                AuthUiTest.registerAndLogIn(page, "/statie/1051", AuthUiTest.newEmail());
                expect(page, "/", "Acasă", "page");
                page.navigate(BASE_URL + "/statie/1051");
                page.click(".grup a.raporteaza >> nth=0");
                page.waitForURL(url -> url.contains("/raport"));
                assertThat(current(page)).as("raport").containsExactly("Hartă", "true", "true");
            }
        }
    }

    @Test
    void adminHasItsPill() {
        String email = System.getenv("ADMIN_EMAIL");
        String password = System.getenv("ADMIN_PASSWORD");
        Assumptions.assumeTrue(email != null && !email.isBlank() && password != null,
                "ADMIN_EMAIL și ADMIN_PASSWORD lipsesc din mediul testului");
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/autentificare");
            page.fill("#email", email);
            page.fill("#parola", password);
            page.click("button[type=submit]");
            page.waitForURL(url -> !url.contains("/autentificare"));
            expect(page, "/admin", "Admin", "page");
        }
    }

    static String transition(Page page, String selector) {
        return (String) page.evaluate("s => getComputedStyle(document.querySelector(s)).transitionDuration", selector);
    }

    static String transform(Page page, String selector) {
        return (String) page.evaluate("s => getComputedStyle(document.querySelector(s)).transform", selector);
    }

    @Test
    void buttonsAndClickableCardsLiftOnHoverOtherCardsDoNot() {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/statie/1051");
            assertThat(transition(page, ".vezi-harta")).contains("0.15s");
            page.hover(".vezi-harta");
            page.waitForTimeout(300);
            assertThat(transform(page, ".vezi-harta")).isEqualTo("matrix(1, 0, 0, 1, 0, -1)");
            page.hover("a.harta-mini");
            page.waitForTimeout(300);
            assertThat(transform(page, "a.harta-mini")).isEqualTo("matrix(1, 0, 0, 1, 0, -1)");
            page.hover(".grup");
            page.waitForTimeout(300);
            assertThat(transform(page, ".grup")).isEqualTo("none");
        }
    }

    @Test
    void withReducedMotionNothingMoves() {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setReducedMotion(ReducedMotion.REDUCE))) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/statie/1051");
            assertThat(transition(page, ".vezi-harta")).isEqualTo("0s");
            assertThat(transition(page, "a.harta-mini")).isEqualTo("0s");
        }
    }

    @Test
    void onAPhoneTheTimetableShowsTheChosenTabOnlyOnDesktopAllThree() {
        try (BrowserContext phone = browser.newContext(new Browser.NewContextOptions().setViewportSize(360, 800));
             BrowserContext desktop = browser.newContext(new Browser.NewContextOptions().setViewportSize(1280, 800))) {
            Page p = phone.newPage();
            p.navigate(BASE_URL + "/linie/19");
            String chosen = p.getAttribute(".sens-bloc[open] .zile-tab a[aria-current='page']", "href");
            String zi = p.getAttribute(".sens-bloc[open] table.orar", "data-zi");
            // D-076: href-ul are și ?sens=…#orar-… (actualizat cu acordul autorului)
            assertThat(chosen).contains("zi=" + List.of("lucratoare", "sambata", "duminica").get(Integer.parseInt(zi)) + "&");
            assertThat(p.locator(".sens-bloc[open] table.orar thead th.z" + zi).isVisible()).isTrue();
            for (int i = 0; i < 3; i++) {
                if (i != Integer.parseInt(zi)) {
                    assertThat(p.locator(".sens-bloc[open] table.orar thead th.z" + i).isVisible()).isFalse();
                }
            }
            // tab-ul ales cu link
            p.click(".sens-bloc[open] .zile-tab a[href*='zi=duminica']");
            // D-076: cu JS nu e navigare, doar history.replaceState
            p.waitForFunction("location.search === '?zi=duminica'");
            assertThat(p.locator(".sens-bloc[open] table.orar thead th.z2").isVisible()).isTrue();
            assertThat(p.locator(".sens-bloc[open] table.orar thead th.z0").isVisible()).isFalse();

            Page d = desktop.newPage();
            d.navigate(BASE_URL + "/linie/19");
            assertThat(d.locator(".sens-bloc[open] .zile-tab").isVisible()).isFalse();
            for (int i = 0; i < 3; i++) {
                assertThat(d.locator(".sens-bloc[open] table.orar thead th.z" + i).isVisible()).isTrue();
            }
        }
    }

    @Test
    void withJsATabShowsItsColumnAtOnceWithoutNavigatingOrScrolling() {
        // D-076: coloana se schimbă instant; pagina nu se reîncarcă și nu se mișcă; URL-ul și aria-current se actualizează
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(360, 800))) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/linie/19");
            String tabs = ".sens-bloc[open] .zile-tab";
            page.evaluate("s => document.querySelector(s).scrollIntoView({block: 'center'})", tabs);
            page.evaluate("window.__fara_reincarcare = true");
            Number before = (Number) page.evaluate("window.scrollY");

            page.click(tabs + " a[href*='zi=sambata']");

            assertThat(page.evaluate("window.__fara_reincarcare === true")).as("fără navigare").isEqualTo(true);
            assertThat(((Number) page.evaluate("window.scrollY")).doubleValue()).isEqualTo(before.doubleValue());
            assertThat(page.url()).endsWith("/linie/19?zi=sambata");
            assertThat(page.getAttribute(".sens-bloc[open] table.orar", "data-zi")).isEqualTo("1");
            assertThat(page.locator(".sens-bloc[open] table.orar thead th.z1").isVisible()).isTrue();
            assertThat(page.locator(".sens-bloc[open] table.orar thead th.z0").isVisible()).isFalse();
            assertThat(page.getAttribute(tabs + " a[href*='zi=sambata']", "aria-current")).isEqualTo("page");
            assertThat(page.getAttribute(tabs + " a[href*='zi=lucratoare']", "aria-current")).isNull();
            assertThat(page.evaluate("document.activeElement.href")).asString().contains("zi=sambata");
            // toate sensurile urmează tab-ul ales, ca la server
            assertThat(page.evaluate("[...document.querySelectorAll('table.orar')].every(t => t.dataset.zi === '1')"))
                    .isEqualTo(true);
        }
    }

    @Test
    void withoutJsTheTabReloadsAtTheTimetableOfItsDirection() {
        try (BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(360, 800).setJavaScriptEnabled(false))) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/linie/19");
            page.click(".sens-bloc >> nth=1 >> summary");
            page.click(".sens-bloc >> nth=1 >> .zile-tab a[href*='zi=duminica']");
            page.waitForURL(url -> url.contains("zi=duminica") && url.endsWith("#orar-1"));
            assertThat(page.getAttribute(".sens-bloc >> nth=1", "open")).isNotNull();
            assertThat(page.getAttribute(".sens-bloc >> nth=0", "open")).isNull();
            assertThat(page.locator("#orar-1 table.orar thead th.z2").isVisible()).isTrue();
            assertThat(((Number) page.evaluate("window.scrollY")).doubleValue()).as("pagina a coborât la orar").isGreaterThan(0);
        }
    }

    @Test
    void theCurrentHourIsHighlightedWhenTodayIsAColumn() {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            page.navigate(BASE_URL + "/linie/19");
            Assumptions.assumeTrue(page.locator(".sens-bloc[open] td.azi").count() > 0,
                    "azi nu e niciuna dintre cele trei coloane (de ex. o sărbătoare)");
            Assumptions.assumeTrue(page.locator(".sens-bloc[open] tr.ora-curenta").count() > 0,
                    "linia nu are plecări în ora curentă");
            String accent = (String) page.evaluate("""
                    () => { const p = document.createElement('span'); p.style.color = 'var(--color-accent)';
                      document.body.append(p); const c = getComputedStyle(p).color; p.remove(); return c; }""");
            assertThat(page.evaluate("getComputedStyle(document.querySelector('.sens-bloc[open] tr.ora-curenta th')).color"))
                    .isEqualTo(accent);
        }
    }
}
