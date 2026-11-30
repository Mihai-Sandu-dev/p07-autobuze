package ro.autobuze.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ro.autobuze.TestcontainersConfiguration;
import ro.autobuze.gtfs.FeedServer;
import ro.autobuze.gtfs.GtfsImportService;
import ro.autobuze.gtfs.MiniFeed;

/**
 * DS-autobuze-eroare (review UX, 2026-11-30): 403 și 404 în HTML au pagina aplicației, în română, cu antet,
 * atribuirea Tursib și următorul pas, nu „Whitelabel Error Page”. Pagina de eroare vine din dispatch-ul de eroare al
 * containerului, pe care MockMvc nu-l face, deci testul pornește serverul real.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class ErrorPageIT {

    static final FeedServer FEED = FeedServer.get();
    static final String EMAIL = "eroare@exemplu.ro";

    @DynamicPropertySource
    static void feedUrl(DynamicPropertyRegistry registry) {
        registry.add("autobuze.import.feed-url", FEED::feedUrl);
    }

    @LocalServerPort
    int port;

    @Autowired
    GtfsImportService importer;

    @Autowired
    JdbcTemplate jdbc;

    final HttpClient http = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

    @BeforeEach
    void miniFeedAndAUser() {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(MiniFeed.zip());
        importer.importNow();
        cleanUp();
        TestUsers.create(jdbc, EMAIL, "USER");
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("delete from users where email = ?", EMAIL);
    }

    HttpResponse<String> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Accept", "text/html").build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void anUnknownPageStationOrLineHasTheAppsNotFoundPage() throws Exception {
        for (String path : new String[] {"/nimic", "/statie/NU_EXISTA", "/linie/9999"}) {
            HttpResponse<String> r = get(path);
            assertThat(r.statusCode()).as(path).isEqualTo(404);
            assertThat(r.body()).as(path)
                    .doesNotContain("Whitelabel")
                    .contains("<h1>Nu găsim pagina</h1>")
                    .contains("Poate stația sau linia nu mai e în orarul actual Tursib, sau adresa e greșită.")
                    .contains("<header class=\"antet\">")
                    .contains("Date de transport: Tursib S.A.")
                    .contains("href=\"/harta\">Caută o stație pe hartă</a>")
                    .contains("href=\"/planificator\">Planificator</a>");
        }
    }

    @Test
    void aUserWithoutTheAdminRoleSeesTheNoAccessPage() throws Exception {
        String form = get("/autentificare").body();
        Matcher csrf = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(form);
        assertThat(csrf.find()).isTrue();
        String body = "email=" + URLEncoder.encode(EMAIL, StandardCharsets.UTF_8)
                + "&parola=" + URLEncoder.encode(TestUsers.PASSWORD, StandardCharsets.UTF_8)
                + "&_csrf=" + URLEncoder.encode(csrf.group(1), StandardCharsets.UTF_8);
        http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/autentificare"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.discarding());

        HttpResponse<String> r = get("/admin");
        assertThat(r.statusCode()).isEqualTo(403);
        assertThat(r.body())
                .doesNotContain("Whitelabel")
                .contains("<h1>Nu ai acces la pagina asta</h1>")
                .contains("Pagina e doar pentru administrator.")
                .contains("Date de transport: Tursib S.A.");
    }
}
