package ro.autobuze.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import ro.autobuze.gtfs.MiniFeed;

/**
 * Input malițios (cerințele comune: protecție la SQL injection și XSS): în căutarea planificatorului, în raport, la
 * autentificare, la înregistrare și în API, textul e tratat ca valoare, nu ca SQL, și se afișează escapat. După fiecare
 * încercare, tabelele există și au aceleași rânduri.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class MaliciousInputIT {

    static final FeedServer FEED = FeedServer.get();
    static final String EMAIL = "malitios@exemplu.ro";
    static final RequestPostProcessor ANA = user(EMAIL).roles("USER");

    static final String DROP = "'; DROP TABLE users; --";
    static final String OR = "' OR '1'='1";
    static final String SCRIPT = "<script>alert(1)</script>";
    static final String SCRIPT_ESCAPED = "&lt;script&gt;alert(1)&lt;/script&gt;";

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

    int users;
    int stops;

    @BeforeEach
    void miniFeedAndAUser() {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(MiniFeed.zip());
        importer.importNow();
        cleanUp();
        TestUsers.create(jdbc, EMAIL, "USER");
        users = count("users");
        stops = count("stops");
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("delete from deviation_reports where user_id in (select id from users where email = ?)", EMAIL);
        jdbc.update("delete from users where email = ?", EMAIL);
    }

    int count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }

    /** Tabelele există încă și au aceleași rânduri: nimic din input nu a rulat ca SQL. */
    void nothingRan() {
        assertThat(count("users")).isEqualTo(users);
        assertThat(count("stops")).isEqualTo(stops);
    }

    @Test
    void sqlInThePlannerFieldsIsAStationNameThatIsNotFound() throws Exception {
        for (String payload : new String[] {DROP, OR}) {
            mvc.perform(get("/planificator").param("de", payload).param("la", "Gară"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Nu găsim stația „")))
                    .andExpect(content().string(not(containsString("class=\"itinerariu\""))));
            mvc.perform(get("/api/planificator").param("de", payload).param("la", "S_CIBIN"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("Nu găsim stația")));
        }
        nothingRan();
    }

    @Test
    void sqlInTheStationIdIsAnUnknownStation() throws Exception {
        for (String payload : new String[] {DROP, OR}) {
            // 404 (stație necunoscută) sau 400 (firewall-ul Spring Security respinge „;” în cale): niciodată SQL
            mvc.perform(get("/api/statii/{id}/plecari", payload)).andExpect(status().is4xxClientError());
            mvc.perform(get("/statie/{id}", payload)).andExpect(status().is4xxClientError());
        }
        mvc.perform(get("/api/statii/aproape").param("lat", OR).param("lon", "24.15"))
                .andExpect(status().isBadRequest());
        nothingRan();
    }

    @Test
    void sqlInTheReportIsRejectedAndNothingIsSaved() throws Exception {
        mvc.perform(get("/raport").with(ANA).param("statie", DROP).param("linie", OR).param("capat", DROP))
                .andExpect(status().isNotFound());
        mvc.perform(post("/raport").with(csrf()).with(ANA)
                        .param("statie", "S_B").param("linie", "2").param("capat", "Piața Cibin")
                        .param("plecare", OR).param("ora", DROP))
                .andExpect(status().isOk()) // formularul din nou, nu redirect-ul „raport trimis”
                .andExpect(content().string(not(containsString("raport=trimis"))));
        assertThat(count("deviation_reports where user_id in (select id from users where email = 'malitios@exemplu.ro')"))
                .isZero();
        nothingRan();
    }

    @Test
    void sqlInTheLoginDoesNotLogAnyoneIn() throws Exception {
        for (String payload : new String[] {DROP, OR, EMAIL + "' --"}) {
            mvc.perform(post("/autentificare").with(csrf()).param("email", payload).param("parola", OR))
                    .andExpect(redirectedUrl("/autentificare?eroare"))
                    .andExpect(unauthenticated());
        }
        nothingRan();
    }

    @Test
    void scriptInThePlannerIsShownEscaped() throws Exception {
        mvc.perform(get("/planificator").param("de", SCRIPT).param("la", "Gară"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(SCRIPT))))
                .andExpect(content().string(containsString("Nu găsim stația „" + SCRIPT_ESCAPED + "”")))
                .andExpect(content().string(containsString("value=\"" + SCRIPT_ESCAPED + "\"")));
    }

    @Test
    void scriptInTheRegistrationEmailIsRefusedAndShownEscaped() throws Exception {
        mvc.perform(post("/inregistrare").with(csrf())
                        .param("email", SCRIPT).param("parola", "parola-buna").param("parola2", "parola-buna"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(SCRIPT))))
                .andExpect(content().string(containsString(SCRIPT_ESCAPED)));
        mvc.perform(post("/inregistrare").with(csrf())
                        .param("email", DROP).param("parola", "parola-buna").param("parola2", "parola-buna"))
                .andExpect(status().isOk());
        nothingRan();
    }

    @Test
    void scriptInTheReportHeadsignIsShownEscaped() throws Exception {
        mvc.perform(get("/raport").with(ANA).param("statie", "S_B").param("linie", "2").param("capat", SCRIPT))
                .andExpect(content().string(not(containsString(SCRIPT))));
    }
}
