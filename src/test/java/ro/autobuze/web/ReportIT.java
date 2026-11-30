package ro.autobuze.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import ro.autobuze.TestcontainersConfiguration;
import ro.autobuze.gtfs.FeedServer;
import ro.autobuze.gtfs.GtfsImportService;
import ro.autobuze.gtfs.MiniFeed;

/**
 * Raportul de abatere (DS-autobuze-raport-abatere, D-017, D-028, D-036, D-069), pe mini-feed, cu ceasul oprit
 * miercuri 25.11.2026, 07:30: linia 2 spre Piața Cibin a plecat din Turnul Sfatului (S_B) la 07:15.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ReportIT {

    static final ZoneId BUCHAREST = ZoneId.of("Europe/Bucharest");
    static final FeedServer FEED = FeedServer.get();
    static final String EMAIL = "raport@exemplu.ro";
    static final RequestPostProcessor ANA = user(EMAIL).roles("USER");
    static final String FORM = "/raport";
    static final String DEPARTURE = "2026-11-25|T2_LV|1";

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(LocalDateTime.of(2026, 11, 25, 7, 30).atZone(BUCHAREST).toInstant(), BUCHAREST);
        }
    }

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
    void importMiniFeedAndCreateTheUser() {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(MiniFeed.zip());
        importer.importNow();
        cleanUp();
        TestUsers.create(jdbc, EMAIL, "USER");
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("delete from deviation_reports where user_id in (select id from users where email = ?)", EMAIL);
        jdbc.update("delete from users where email = ?", EMAIL);
    }

    ResultActions send(String plecare, String ora) throws Exception {
        var request = post(FORM).with(csrf()).with(ANA)
                .param("statie", "S_B").param("linie", "2").param("capat", "Piața Cibin").param("ora", ora);
        if (plecare != null) {
            request.param("plecare", plecare);
        }
        return mvc.perform(request);
    }

    Map<String, Object> savedReport() {
        return jdbc.queryForMap("select * from deviation_reports where user_id = (select id from users where email = ?)",
                EMAIL);
    }

    @Test
    void theFormListsTheDeparturesOfTheLastHour() throws Exception {
        mvc.perform(get(FORM).with(ANA).param("statie", "S_B").param("linie", "2").param("capat", "Piața Cibin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<h1>Raportează o abatere</h1>")))
                .andExpect(content().string(containsString("Turnul Sfatului")))
                .andExpect(content().string(containsString("Plecarea din orar (ultimele 60 de minute)")))
                .andExpect(content().string(matchesPattern(
                        "(?s).*value=\"2026-11-25\\|T2_LV\\|1\".*<span class=\"ora\">07:15</span>.*acum 15 min.*")))
                .andExpect(content().string(containsString("Abaterea = ora reală − ora din orar; pozitiv înseamnă întârziere.")))
                .andExpect(content().string(containsString("href=\"/statie/S_B\">Înapoi la stația Turnul Sfatului</a>")));
    }

    @Test
    void theFormCannotBeSentTwice() throws Exception {
        // review UX (7): formular.js dezactivează butonul la trimitere (data-trimite), ca la autentificare
        mvc.perform(get(FORM).with(ANA).param("statie", "S_B").param("linie", "2").param("capat", "Piața Cibin"))
                .andExpect(content().string(matchesPattern("(?s).*<form class=\"card\"[^>]*data-trimite=\"Se trimite…\".*")))
                .andExpect(content().string(containsString("<script src=\"/js/formular.js\"></script>")));
    }

    @Test
    void withoutDeparturesInTheLastHourTheFormSaysSo() throws Exception {
        // D-036: din Strada Noaptea, linia 2 pleacă abia la 00:40
        mvc.perform(get(FORM).with(ANA).param("statie", "S_NOAPTE").param("linie", "2").param("capat", "Piața Cibin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nicio plecare în ultimele 60 de minute")))
                .andExpect(content().string(containsString("Se pot raporta doar plecările din ultima oră, după orar.")))
                .andExpect(content().string(not(containsString("Trimite raportul"))));
    }

    @Test
    void aValidReportIsSavedAndTheStationPageSaysSo() throws Exception {
        send(DEPARTURE, "07:19")
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/statie/S_B?raport=trimis"));

        Map<String, Object> report = savedReport();
        assertThat(report).containsEntry("source", "utilizator")
                .containsEntry("route_short_name", "2")
                .containsEntry("stop_key", "S_B")
                .containsEntry("direction_id", 0)
                .containsEntry("service_date", java.sql.Date.valueOf("2026-11-25"))
                .containsEntry("feed_time_sec", 26100)
                .containsEntry("actual_time_sec", 26340)
                .containsEntry("deviation_min", 4);

        mvc.perform(get("/statie/S_B").param("raport", "trimis").with(ANA))
                .andExpect(content().string(containsString("Raportul a fost trimis.")));
    }

    @Test
    void aBadlyWrittenTimeIsRejected() throws Exception {
        send(DEPARTURE, "7.19")
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Scrie ora în formatul HH:MM.")));
        assertThat(jdbc.queryForObject("select count(*) from deviation_reports where user_id is not null"
                + " and stop_key = 'S_B'", Integer.class)).isZero();
    }

    @Test
    void aDepartureThatIsNotInTheListIsRejected() throws Exception {
        send(null, "07:19").andExpect(content().string(containsString("Alege o plecare din listă.")));
        // 23:50 e o plecare viitoare (D-028)
        send("2026-11-25|T2_NOAPTE|1", "23:55").andExpect(content().string(containsString("Alege o plecare din listă.")));
    }

    @Test
    void aDeviationOutsideTheIntervalIsRejected() throws Exception {
        String message = "Ora reală trebuie să fie între 30 de minute înainte și 2 ore după ora din orar.";
        send(DEPARTURE, "09:16").andExpect(content().string(containsString(message))); // +121
        send(DEPARTURE, "06:44").andExpect(content().string(containsString(message))); // −31
        send(DEPARTURE, "09:15").andExpect(status().is3xxRedirection());              // +120
    }

    @Test
    void aVisitorIsSentToLoginAndAPostNeedsCsrf() throws Exception {
        mvc.perform(get(FORM).param("statie", "S_B").param("linie", "2").param("capat", "Piața Cibin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/autentificare"));
        mvc.perform(post(FORM).with(ANA).param("statie", "S_B").param("linie", "2").param("capat", "Piața Cibin")
                        .param("plecare", DEPARTURE).param("ora", "07:19"))
                .andExpect(status().isForbidden());
    }
}
