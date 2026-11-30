package ro.autobuze.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
import ro.autobuze.TestcontainersConfiguration;
import ro.autobuze.gtfs.FeedServer;
import ro.autobuze.gtfs.GtfsImportService;
import ro.autobuze.gtfs.MiniFeed;

/**
 * Pagina planificatorului și JSON-ul ei (DS-autobuze-planificator, D-065, C-004), pe mini-feed, cu
 * ceasul oprit miercuri 25.11.2026, 06:50, ora României. Itinerariile sunt cele din {@code TripPlannerIT}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PlannerControllerIT {

    static final ZoneId BUCHAREST = ZoneId.of("Europe/Bucharest");
    static final FeedServer FEED = FeedServer.get();

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(LocalDateTime.of(2026, 11, 25, 6, 50).atZone(BUCHAREST).toInstant(), BUCHAREST);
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
    void importMiniFeed() {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(MiniFeed.zip());
        importer.importNow();
    }

    @Test
    void theEmptyFormHasTheStationNamesAsSuggestions() throws Exception {
        mvc.perform(get("/planificator"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<h1>Planificator</h1>")))
                .andExpect(content().string(containsString("<datalist id=\"statii\">")))
                .andExpect(content().string(containsString("<option value=\"Piața Cibin, peron 2\">")))
                .andExpect(content().string(containsString("<option value=\"Turnișor\">")))
                // D-033: data se alege în perioada de valabilitate a feed-ului
                .andExpect(content().string(containsString("min=\"2026-11-01\" max=\"2027-06-30\"")))
                // D-065: „Planificator” în antet, după „Hartă”, pagina curentă
                .andExpect(content().string(matchesPattern(
                        "(?s).*>Hartă</a>\\s*<a href=\"/planificator\" aria-current=\"page\">Planificator</a>.*")))
                .andExpect(content().string(not(containsString("class=\"rezultate\""))))
                .andExpect(content().string(containsString("Date de transport: Tursib S.A.")));
    }

    @Test
    void theOtherPagesLinkToThePlanner() throws Exception {
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(containsString("<a href=\"/planificator\">Planificator</a>")));
    }

    @Test
    void resultsNowWithATransferOnFoot() throws Exception {
        mvc.perform(get("/planificator").param("de", "gara").param("la", "piata cibin, peron 2").param("cand", "acum"))
                .andExpect(status().isOk())
                // numele potrivite rămân în câmpuri, scrise ca în feed
                .andExpect(content().string(containsString("value=\"Gară\"")))
                .andExpect(content().string(containsString("<h2>Gară → Piața Cibin, peron 2</h2>")))
                .andExpect(content().string(containsString(
                        "Miercuri, 25 noiembrie · zi lucrătoare · acum, după 06:50 · primele 3, după ora sosirii")))
                .andExpect(content().string(matchesPattern(
                        "(?s).*<span class=\"ora\">07:00</span>.*<span class=\"ora\">07:25</span>.*1 transfer.*")))
                .andExpect(content().string(containsString(
                        "Transfer: mergi 100 m pe jos până la Turnul Sfatului (2 min), apoi aștepți 3 min")))
                .andExpect(content().string(containsString("07:00 – 07:10")))
                .andExpect(content().string(containsString("urci la Gară, cobori la Piața Mică")))
                .andExpect(content().string(containsString("href=\"/linie/2\" aria-label=\"Linia 2, pagina liniei\"")))
                // al doilea itinerariu e mâine
                .andExpect(content().string(containsString("<span class=\"chip-maine\">mâine</span>")));
    }

    @Test
    void aDirectTripHasNoTransferStep() throws Exception {
        mvc.perform(get("/planificator").param("de", "Turnul Sfatului").param("la", "Piața Cibin, peron 2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<span class=\"tip\">direct</span>")))
                .andExpect(content().string(not(containsString("class=\"pas transfer\""))));
    }

    @Test
    void resultsAtAChosenDateAndTime() throws Exception {
        mvc.perform(get("/planificator").param("de", "Gară").param("la", "Piața Cibin, peron 2")
                        .param("cand", "ora").param("data", "2026-11-26").param("ora", "08:00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Joi, 26 noiembrie · zi lucrătoare · plecare după 08:00")))
                .andExpect(content().string(containsString("value=\"2026-11-26\"")))
                .andExpect(content().string(containsString("value=\"08:00\"")))
                .andExpect(content().string(containsString("id=\"r-ora\" checked=\"checked\"")))
                .andExpect(content().string(containsString("<span class=\"chip-maine\">mâine</span>")));
    }

    @Test
    void noItineraryWithAtMostOneTransfer() throws Exception {
        mvc.perform(get("/planificator").param("de", "Gară").param("la", "Turnișor"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Niciun itinerariu cu cel mult un transfer")))
                .andExpect(content().string(containsString("href=\"/harta\">Caută o stație pe hartă</a>")));
    }

    @Test
    void missingStationsSayWhichOne() throws Exception {
        mvc.perform(get("/planificator").param("de", "Gară").param("la", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Alege stația de sosire.")))
                .andExpect(content().string(containsString("aria-invalid=\"true\"")));
        mvc.perform(get("/planificator").param("de", "").param("la", "Gară"))
                .andExpect(content().string(containsString("Alege stația de plecare.")));
    }

    @Test
    void theErrorStandsUnderItsFieldAndDescribesIt() throws Exception {
        // review UX (8): mesajul stă sub câmpul greșit, iar câmpul îl are în aria-describedby
        mvc.perform(get("/planificator").param("de", "Piața Mare").param("la", "Gară"))
                .andExpect(content().string(matchesPattern("(?s).*<input[^>]*id=\"de-la\"[^>]*aria-describedby=\"eroare-camp\"[^>]*>"
                        + "\\s*<p class=\"eroare-camp\" id=\"eroare-camp\".*id=\"pana-la\".*")))
                .andExpect(content().string(not(matchesPattern("(?s).*id=\"pana-la\"[^>]*aria-describedby.*"))));
        mvc.perform(get("/planificator").param("de", "Gară").param("la", ""))
                .andExpect(content().string(matchesPattern("(?s).*id=\"de-la\".*<input[^>]*id=\"pana-la\"[^>]*aria-describedby=\"eroare-camp\"[^>]*>"
                        + "\\s*<p class=\"eroare-camp\" id=\"eroare-camp\".*<fieldset>.*")));
        mvc.perform(get("/planificator").param("de", "Gară").param("la", "Turnișor")
                        .param("cand", "ora").param("data", "2026-11-26").param("ora", "25:99"))
                .andExpect(content().string(matchesPattern("(?s).*<fieldset>.*<input[^>]*id=\"ora-data\"[^>]*aria-describedby=\"eroare-camp\"[^>]*>"
                        + "\\s*<p class=\"eroare-camp\" id=\"eroare-camp\".*</fieldset>.*")));
    }

    @Test
    void anUnknownStationIsNamed() throws Exception {
        mvc.perform(get("/planificator").param("de", "Piața Mare").param("la", "Gară"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nu găsim stația „Piața Mare”. Alege una din listă.")));
    }

    @Test
    void theSameStationTwice() throws Exception {
        mvc.perform(get("/planificator").param("de", "Gară").param("la", "gara"))
                .andExpect(content().string(containsString("Alege două stații diferite.")));
    }

    @Test
    void aDateOutsideTheFeed() throws Exception {
        mvc.perform(get("/planificator").param("de", "Gară").param("la", "Turnișor")
                        .param("cand", "ora").param("data", "2027-07-01").param("ora", "08:00"))
                .andExpect(content().string(containsString("Alege o dată între 1 noiembrie 2026 și 30 iunie 2027.")));
    }

    @Test
    void aBadlyWrittenTimeHasItsOwnMessage() throws Exception {
        // D-065: ora greșit scrisă are mesajul ei, separat de „Alege o dată între…”
        mvc.perform(get("/planificator").param("de", "Gară").param("la", "Turnișor")
                        .param("cand", "ora").param("data", "2026-11-26").param("ora", "25:99"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Scrie ora în formatul HH:MM.")))
                .andExpect(content().string(not(containsString("Alege o dată între"))))
                .andExpect(content().string(matchesPattern("(?s).*id=\"ora-data\"[^>]*aria-invalid=\"true\".*")));
        mvc.perform(get("/api/planificator").param("de", "S_GARA").param("la", "S_CIBIN").param("ora", "8 dimineața"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Scrie ora în formatul HH:MM."));
    }

    @Test
    void withoutAnImportedFeed() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");

        mvc.perform(get("/planificator").param("de", "Gară").param("la", "Turnișor"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Orarul nu e încă importat")));
    }

    @Test
    void jsonHasTheFieldsOfC004() throws Exception {
        mvc.perform(get("/api/planificator").param("de", "S_GARA").param("la", "S_CIBIN"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.feedImported").value(true))
                .andExpect(jsonPath("$.from.stopId").value("S_GARA"))
                .andExpect(jsonPath("$.from.name").value("Gară"))
                .andExpect(jsonPath("$.to.name").value("Piața Cibin, peron 2"))
                .andExpect(jsonPath("$.at").value("2026-11-25T06:50:00"))
                .andExpect(jsonPath("$.dayLabel").value("Miercuri, 25 noiembrie · zi lucrătoare"))
                .andExpect(jsonPath("$.itineraries.length()").value(2))
                .andExpect(jsonPath("$.itineraries[0].departure").value("2026-11-25T07:00:00"))
                .andExpect(jsonPath("$.itineraries[0].arrival").value("2026-11-25T07:25:00"))
                .andExpect(jsonPath("$.itineraries[0].tomorrow").value(false))
                .andExpect(jsonPath("$.itineraries[0].transfers").value(1))
                .andExpect(jsonPath("$.itineraries[0].legs[0].line").value("1"))
                .andExpect(jsonPath("$.itineraries[0].legs[0].headsign").value("Hornbach"))
                .andExpect(jsonPath("$.itineraries[0].legs[0].color").value("FFFFFF"))
                .andExpect(jsonPath("$.itineraries[0].legs[0].textColor").value("000000"))
                .andExpect(jsonPath("$.itineraries[0].legs[0].from.stopId").value("S_GARA"))
                .andExpect(jsonPath("$.itineraries[0].legs[0].to.stopId").value("S_A"))
                .andExpect(jsonPath("$.itineraries[0].legs[1].departure").value("2026-11-25T07:15:00"))
                .andExpect(jsonPath("$.itineraries[0].transfer.fromStop.stopId").value("S_A"))
                .andExpect(jsonPath("$.itineraries[0].transfer.toStop.name").value("Turnul Sfatului"))
                .andExpect(jsonPath("$.itineraries[0].transfer.walkM").value(100))
                .andExpect(jsonPath("$.itineraries[0].transfer.walkMin").value(2))
                .andExpect(jsonPath("$.itineraries[0].transfer.waitMin").value(3))
                .andExpect(jsonPath("$.itineraries[1].tomorrow").value(true));
    }

    @Test
    void jsonAtAChosenDateAndTime() throws Exception {
        mvc.perform(get("/api/planificator").param("de", "S_B").param("la", "S_CIBIN")
                        .param("data", "2026-11-26").param("ora", "08:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.at").value("2026-11-26T08:00:00"))
                .andExpect(jsonPath("$.itineraries[0].departure").value("2026-11-26T23:50:00"))
                .andExpect(jsonPath("$.itineraries[0].transfer").value(nullValue()));
    }

    @Test
    void jsonRejectsBadRequestsWithAMessage() throws Exception {
        mvc.perform(get("/api/planificator").param("de", "S_GARA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Alege stația de sosire."));
        mvc.perform(get("/api/planificator").param("de", "NU_EXISTA").param("la", "S_CIBIN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nu găsim stația „NU_EXISTA”. Alege una din listă."));
        mvc.perform(get("/api/planificator").param("de", "S_B").param("la", "S_B"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Alege două stații diferite."));
        mvc.perform(get("/api/planificator").param("de", "S_GARA").param("la", "S_CIBIN").param("data", "2027-07-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Alege o dată între 1 noiembrie 2026 și 30 iunie 2027."));
        mvc.perform(get("/api/planificator").param("de", "S_GARA").param("la", "S_CIBIN").param("data", "mâine"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Alege o dată între 1 noiembrie 2026 și 30 iunie 2027."));
    }

    @Test
    void jsonWithoutAnImportedFeed() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");

        mvc.perform(get("/api/planificator").param("de", "S_GARA").param("la", "S_CIBIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedImported").value(false))
                .andExpect(jsonPath("$.itineraries.length()").value(0));
    }
}
