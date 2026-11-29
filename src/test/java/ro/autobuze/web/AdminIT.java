package ro.autobuze.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import ro.autobuze.TestcontainersConfiguration;
import ro.autobuze.gtfs.FeedServer;
import ro.autobuze.gtfs.GtfsImportService;
import ro.autobuze.gtfs.ImportStatus;
import ro.autobuze.gtfs.MiniFeed;

/**
 * Pagina de admin (DS-autobuze-admin, D-058): importul cu butonul (D-019, D-038), diferențele față de versiunea
 * anterioară (D-003, D-068), ștergerea unui raport (D-045). Pe mini-feed.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AdminIT {

    static final FeedServer FEED = FeedServer.get();
    static final RequestPostProcessor ADMIN = user("admin@exemplu.ro").roles("ADMIN");
    static final String REPORTER = "raportor@exemplu.ro";

    @DynamicPropertySource
    static void feedUrl(DynamicPropertyRegistry registry) {
        registry.add("autobuze.import.feed-url", FEED::feedUrl);
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    GtfsImportService importer;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void importMiniFeed() {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(MiniFeed.zip());
        importer.importNow();
    }

    @AfterEach
    void removeTheReporter() {
        jdbc.update("delete from deviation_reports where user_id in (select id from users where email = ?)", REPORTER);
        jdbc.update("delete from users where email = ?", REPORTER);
    }

    /** Mini-feed-ul cu o stație nouă (S_NOU) și fără Hornbach: linia 1 se termină în Piața Mică. */
    static byte[] changedFeed() {
        return MiniFeed.zip(Map.of(
                "stops.txt", MiniFeed.file("stops.txt").replace("S_HORNBACH,Hornbach,45.770400,24.138400,0,\n", "")
                        + "S_NOU,Cartier Nou,45.780000,24.130000,0,\n",
                "stop_times.txt", MiniFeed.file("stop_times.txt").replace("T1_LV,07:30:00,07:30:00,S_HORNBACH,3\n", "")));
    }

    @Test
    void onlyTheAdminSeesThePage() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/autentificare"));
        mvc.perform(get("/admin").with(user("ana@exemplu.ro").roles("USER"))).andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<h1>Admin</h1>")))
                // DS-autobuze-antet: „Admin” doar pentru ADMIN, între „Planificator” și „Ieșire”
                .andExpect(content().string(stringContainsInOrder(">Planificator</a>",
                        "<a href=\"/admin\" aria-current=\"page\">Admin</a>", ">Ieșire</button>")));
        mvc.perform(get("/statie/S_B").with(user("ana@exemplu.ro").roles("USER")))
                .andExpect(content().string(not(containsString(">Admin</a>"))));
    }

    @Test
    void thePageShowsTheLastImport() throws Exception {
        mvc.perform(get("/admin").with(ADMIN))
                .andExpect(content().string(containsString("<h2 id=\"t-import\">Importul orarului</h2>")))
                .andExpect(content().string(containsString("Gata")))
                .andExpect(content().string(containsString(">Pornește importul</button>")))
                // o singură versiune: fără diferențe
                .andExpect(content().string(containsString("Nu există o versiune anterioară.")));
    }

    @Test
    void theButtonStartsTheSameImport() throws Exception {
        mvc.perform(post("/admin/importa").with(csrf()).with(ADMIN))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
        for (int i = 0; i < 100 && importer.status().state() == ImportStatus.State.RUNNING; i++) {
            Thread.sleep(100);
        }
        // același feed ca versiunea activă: neschimbat (D-019)
        assertThat(importer.status().state()).isEqualTo(ImportStatus.State.UNCHANGED);
        mvc.perform(post("/admin/importa").with(ADMIN)).andExpect(status().isForbidden());
    }

    @Test
    void theDifferencesAreNewAndGoneStopsAndChangedRoutes() throws Exception {
        FEED.serve(changedFeed());
        importer.importNow();

        mvc.perform(get("/admin").with(ADMIN))
                .andExpect(content().string(containsString("Versiunea 2 față de versiunea 1.")))
                .andExpect(content().string(matchesPattern("(?s).*Stații noi \\(1\\).*<li>Cartier Nou</li>.*")))
                .andExpect(content().string(matchesPattern("(?s).*Stații dispărute \\(1\\).*<li>Hornbach</li>.*")))
                .andExpect(content().string(matchesPattern(
                        "(?s).*Trasee schimbate \\(1\\).*<li>Linia 1 spre Hornbach: traseu schimbat</li>.*")));
    }

    @Test
    void sameFeedTwiceHasNoDifferences() throws Exception {
        FEED.serve(MiniFeed.zip(Map.of("agency.txt", MiniFeed.file("agency.txt").replace("Mini Tursib", "Mini 2"))));
        importer.importNow();

        mvc.perform(get("/admin").with(ADMIN)).andExpect(content().string(containsString("Nicio diferență.")));
    }

    @Test
    void theAdminDeletesAReportForGood() throws Exception {
        TestUsers.create(jdbc, REPORTER, "USER");
        long id = jdbc.queryForObject("""
                insert into deviation_reports (source, user_id, route_short_name, stop_key, direction_id, service_date,
                    feed_time_sec, actual_time_sec, deviation_min)
                select 'utilizator', id, '2', 'S_B', 0, date '2026-11-25', 26100, 26400, 5 from users where email = ?
                returning id""", Long.class, REPORTER);

        mvc.perform(get("/admin").with(ADMIN))
                .andExpect(content().string(containsString("25.11 · linia 2 spre Piața Cibin · Turnul Sfatului · 07:15 → 07:20")));

        mvc.perform(post("/admin/rapoarte/" + id + "/sterge").with(csrf()).with(ADMIN))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin?sters"));
        assertThat(jdbc.queryForObject("select count(*) from deviation_reports where id = ?", Integer.class, id)).isZero();

        mvc.perform(get("/admin").param("sters", "").with(ADMIN))
                .andExpect(content().string(containsString("Raportul a fost șters.")));
        mvc.perform(post("/admin/rapoarte/" + id + "/sterge").with(csrf()).with(user("ana@exemplu.ro").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void theHeadsignIsThatOfTheTripAtTheReportedTime() throws Exception {
        // Linia 2, sensul 0, din Turnul Sfatului: 07:15 (T2_LV) și 23:50 (T2_NOAPTE) merg spre „Piața Cibin”; o
        // variantă cu T2_NOAPTE spre „Depou” arată că se ia capătul cursei de la ora raportului, nu cel mai des.
        FEED.serve(MiniFeed.zip(Map.of("trips.txt", MiniFeed.file("trips.txt")
                .replace("R2,LV,T2_NOAPTE,Piața Cibin,0,", "R2,LV,T2_NOAPTE,Depou,0,")
                .replace("R2,DUM,T2_DUM_NOAPTE,Piața Cibin,0,", "R2,DUM,T2_DUM_NOAPTE,Depou,0,"))));
        importer.importNow();
        TestUsers.create(jdbc, REPORTER, "USER");
        jdbc.update("""
                insert into deviation_reports (source, user_id, route_short_name, stop_key, direction_id, service_date,
                    feed_time_sec, actual_time_sec, deviation_min)
                select 'utilizator', id, '2', 'S_B', 0, date '2026-11-25', 26100, 26400, 5 from users where email = ?""",
                REPORTER);

        mvc.perform(get("/admin").with(ADMIN))
                .andExpect(content().string(containsString("25.11 · linia 2 spre Piața Cibin · Turnul Sfatului · 07:15 → 07:20")));
    }
}
