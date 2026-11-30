package ro.autobuze.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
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
 * Pagina de stație și JSON-ul ei (C-002, D-050), pe mini-feed, cu ceasul oprit miercuri
 * 25.11.2026, 22:00, ora României.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class StationControllerIT {

    static final ZoneId BUCHAREST = ZoneId.of("Europe/Bucharest");
    static final FeedServer FEED = FeedServer.get();

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(LocalDateTime.of(2026, 11, 25, 22, 0).atZone(BUCHAREST).toInstant(), BUCHAREST);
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
    void stationPageShowsTheNextDepartures() throws Exception {
        mvc.perform(get("/statie/S_B"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(containsString("<h1")))
                .andExpect(content().string(containsString("Turnul Sfatului")))
                .andExpect(content().string(containsString("Miercuri, 25 noiembrie · zi lucrătoare · acum 22:00")))
                .andExpect(content().string(containsString("Piața Cibin")))
                .andExpect(content().string(containsString("23:50")))
                .andExpect(content().string(containsString("în 1 h 50 min")))
                .andExpect(content().string(containsString("07:15")))
                .andExpect(content().string(containsString("mâine")))
                // D-008, D-049; cu textul de neoficial, pagina se poate indexa
                .andExpect(content().string(containsString("Date de transport: Tursib S.A.")))
                .andExpect(content().string(containsString("Aplicație neoficială. Nu este afiliată cu Tursib S.A.")))
                .andExpect(content().string(not(containsString("name=\"robots\""))));
    }

    @Test
    void stationPageHasTheSmallMapLinkingToTheBigMap() throws Exception {
        // Harta mică din mock (DS-autobuze-statie, punctul 9): coordonatele din C-002, link spre harta mare
        mvc.perform(get("/statie/S_B"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("class=\"harta-mini\" href=\"/harta?statie=S_B\"")))
                .andExpect(content().string(containsString("data-lat=\"45.7929\" data-lon=\"24.152\"")))
                .andExpect(content().string(containsString("aria-label=\"Deschide harta mare, centrată pe stația Turnul Sfatului\"")))
                .andExpect(content().string(containsString("src=\"/vendor/leaflet/leaflet.js\"")))
                .andExpect(content().string(containsString("src=\"/js/harta-mini.js\"")))
                .andExpect(content().string(containsString("Vezi pe hartă")))
                // „Hartă” din antet (D-030); aici nu e pagina curentă, ci secțiunea ei: aria-current="true", nu "page"
                // (rafinarea designului, varianta (a), aprobată de autor 2026-11-30)
                .andExpect(content().string(containsString("<a href=\"/harta\" aria-current=\"true\">Hartă</a>")));
    }

    @Test
    void theLineLabelLinksToTheLinePage() throws Exception {
        // DS-autobuze-eticheta-linie: link spre pagina liniei (D-060)
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(containsString("href=\"/linie/2\" aria-label=\"Linia 2, pagina liniei\">2</a>")));
    }

    @Test
    void stationWithoutDeparturesShowsTheEmptyState() throws Exception {
        // D-048: toate cursele se termină în S_CIBIN
        mvc.perform(get("/statie/S_CIBIN"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nicio plecare azi sau mâine")));
    }

    @Test
    void jsonHasTheFieldsOfC002() throws Exception {
        mvc.perform(get("/api/statii/S_B/plecari"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.feedImported").value(true))
                .andExpect(jsonPath("$.station.name").value("Turnul Sfatului"))
                .andExpect(jsonPath("$.station.stopIds[0]").value("S_B"))
                .andExpect(jsonPath("$.station.lat").value(45.7929))
                .andExpect(jsonPath("$.station.lon").value(24.152))
                .andExpect(jsonPath("$.now").value("2026-11-25T22:00:00"))
                .andExpect(jsonPath("$.dayLabel").value("Miercuri, 25 noiembrie · zi lucrătoare"))
                .andExpect(jsonPath("$.groups[0].line").value("2"))
                .andExpect(jsonPath("$.groups[0].headsign").value("Piața Cibin"))
                .andExpect(jsonPath("$.groups[0].color").value("FFFFFF"))
                .andExpect(jsonPath("$.groups[0].textColor").value("000000"))
                .andExpect(jsonPath("$.groups[0].darkColor").doesNotExist()) // C-002 neschimbat (D-071)
                .andExpect(jsonPath("$.groups[0].departures[0].time").value("23:50"))
                .andExpect(jsonPath("$.groups[0].departures[0].at").value("2026-11-25T23:50:00"))
                .andExpect(jsonPath("$.groups[0].departures[0].tomorrow").value(false))
                .andExpect(jsonPath("$.groups[0].departures[0].minutes").value(110))
                .andExpect(jsonPath("$.groups[0].departures[1].tomorrow").value(true));
    }

    @Test
    void unknownStopIs404OnPageAndJson() throws Exception {
        mvc.perform(get("/statie/NU_EXISTA")).andExpect(status().isNotFound());
        mvc.perform(get("/api/statii/NU_EXISTA/plecari")).andExpect(status().isNotFound());
    }

    @Test
    void withoutAnImportedFeedThePageSaysSo() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");
        mvc.perform(get("/statie/S_B"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Orarul nu e încă importat")));
        mvc.perform(get("/api/statii/S_B/plecari"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedImported").value(false))
                .andExpect(jsonPath("$.groups").isEmpty());
    }

    @Test
    void aLoggedInUserCanReportADeviationOnEachGroup() throws Exception {
        // D-028: un singur buton pe fiecare grup linie + capăt, doar pentru utilizatorul logat
        mvc.perform(get("/statie/S_B").with(user("ana@exemplu.ro").roles("USER")))
                .andExpect(content().string(containsString(
                        "aria-label=\"Raportează o abatere pentru linia 2 spre Piața Cibin\">Raportează o abatere</a>")))
                .andExpect(content().string(containsString("href=\"/raport?statie=S_B&amp;linie=2&amp;capat=")));
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(not(containsString("Raportează o abatere</a>"))));
    }

    /** Mini-feed-ul cu încă 5 grupuri din Turnul Sfatului (S_B), miercuri seara, după 22:00. */
    static byte[] withMoreLines() {
        String[][] trips = {{"R118", "118", "Gușterița", "22:10:00"}, {"R19", "19", "Marquardt", "22:20:00"},
                {"R11B", "11b", "Aeroport", "22:30:00"}, {"R11", "11", "Aumovio", "22:40:00"},
                {"R11", "11", "Cartierul Primăverii", "22:35:00"}};
        StringBuilder routes = new StringBuilder(MiniFeed.file("routes.txt"));
        StringBuilder tripRows = new StringBuilder(MiniFeed.file("trips.txt"));
        StringBuilder times = new StringBuilder(MiniFeed.file("stop_times.txt"));
        java.util.Set<String> added = new java.util.HashSet<>();
        for (int i = 0; i < trips.length; i++) {
            String[] t = trips[i];
            if (added.add(t[0])) {
                routes.append(t[0]).append(",MINI,").append(t[1]).append(",Linia ").append(t[1]).append(",3\n");
            }
            tripRows.append(t[0]).append(",LV,X").append(i).append(',').append(t[2]).append(",0,\n");
            times.append("X").append(i).append(',').append(t[3]).append(',').append(t[3]).append(",S_B,1\n");
            times.append("X").append(i).append(",23:59:00,23:59:00,S_CIBIN,2\n");
        }
        return MiniFeed.zip(java.util.Map.of("routes.txt", routes.toString(), "trips.txt", tripRows.toString(),
                "stop_times.txt", times.toString()));
    }

    @Test
    void theStationPageSortsByTimeOrByLine() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(withMoreLines());
        importer.importNow();

        // „După oră” rămâne implicit: grupurile după prima plecare
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder(
                        "aria-label=\"Linia 118 spre Gușterița\"", "aria-label=\"Linia 19 spre Marquardt\"",
                        "aria-label=\"Linia 11b spre Aeroport\"", "aria-label=\"Linia 11 spre Cartierul Primăverii\"",
                        "aria-label=\"Linia 11 spre Aumovio\"", "aria-label=\"Linia 2 spre Piața Cibin\"")))
                .andExpect(content().string(containsString("<a href=\"/statie/S_B\" aria-current=\"page\">După oră</a>")))
                .andExpect(content().string(containsString("<a href=\"/statie/S_B?ordine=linie\">După linie</a>")));

        // „După linie”: numeric, cu literele după număr și variantele aceleiași linii una lângă alta
        mvc.perform(get("/statie/S_B").param("ordine", "linie"))
                .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder(
                        "aria-label=\"Linia 2 spre Piața Cibin\"", "aria-label=\"Linia 11 spre Cartierul Primăverii\"",
                        "aria-label=\"Linia 11 spre Aumovio\"", "aria-label=\"Linia 11b spre Aeroport\"",
                        "aria-label=\"Linia 19 spre Marquardt\"", "aria-label=\"Linia 118 spre Gușterița\"")))
                .andExpect(content().string(containsString("<a href=\"/statie/S_B?ordine=linie\" aria-current=\"page\">După linie</a>")));
    }

    /** Mini-feed-ul cu o cursă a liniei 2 din Turnul Sfatului la 21:50 (acum 10 min, la 22:00). */
    static byte[] withADepartureTenMinutesAgo() {
        return MiniFeed.zip(java.util.Map.of(
                "trips.txt", MiniFeed.file("trips.txt") + "R2,LV,T2_SEARA,Piața Cibin,0,\n",
                "stop_times.txt", MiniFeed.file("stop_times.txt")
                        + "T2_SEARA,21:50:00,21:50:00,S_B,1\nT2_SEARA,22:00:00,22:00:00,S_CIBIN,2\n"));
    }

    @Test
    void thePastDepartureShowsAboveTheGroupWithTheReportLinkOnlyForAUser() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(withADepartureTenMinutesAgo());
        importer.importNow();

        // D-072: în zona „Trebuiau să treacă”, deasupra cardurilor; cardul liniei are doar plecările viitoare
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder(
                        "Trebuiau să treacă (1)", "21:50 · trebuia acum 10 min · poate întârzia",
                        "aria-label=\"Linia 2 spre Piața Cibin\"", "class=\"urmatoarea\"", ">23:50<")))
                .andExpect(content().string(not(containsString("class=\"recent\""))))
                // D-073: cu o singură plecare, fără <details>
                .andExpect(content().string(not(containsString("<details class=\"trecute-rest\">"))))
                .andExpect(content().string(not(containsString("A venit? Raportează"))));
        mvc.perform(get("/statie/S_B").with(user("ana@exemplu.ro").roles("USER")))
                .andExpect(content().string(containsString(">A venit? Raportează</a>")));
        // C-002: aceleași date în JSON
        mvc.perform(get("/api/statii/S_B/plecari"))
                .andExpect(jsonPath("$.groups[0].recent.time").value("21:50"))
                .andExpect(jsonPath("$.groups[0].recent.minutesAgo").value(10))
                .andExpect(jsonPath("$.groups[0].recent.usualText").value("poate întârzia"))
                .andExpect(jsonPath("$.groups[0].departures[0].time").value("23:50"))
                .andExpect(jsonPath("$.past").doesNotExist())
                .andExpect(jsonPath("$.upcoming").doesNotExist());
    }

    @Test
    void theVisitorTextIsOneShortLineAndTheMapButtonCanHideOnMobile() throws Exception {
        // review UX (2): un rând scurt sus; „Vezi pe hartă” are clasa care îl ascunde sub 600 px lângă harta mică
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(containsString(
                        ">Autentifică-te</a> ca să raportezi întârzieri sau să salvezi stația.</p>")))
                .andExpect(content().string(not(containsString("Ai văzut un autobuz întârziat?"))))
                .andExpect(content().string(containsString("<a class=\"btn vezi-harta\"")));
    }

    @Test
    void thePastZoneListsEveryLineThatJustPassedMostRecentFirstWhateverLineComesNext() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(withTwoLinesPassedAndAThirdNext());
        importer.importNow();

        // D-072: 1 (acum 5 min) înaintea lui 2 (acum 10 min), deși următoarea plecare e pe linia 3;
        // linia 1 are doar plecarea trecută, deci apare numai în zonă
        for (String ordine : new String[] {"ora", "linie"}) {
            mvc.perform(get("/statie/S_B").param("ordine", ordine))
                    .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder(
                            "Trebuiau să treacă (2)", "Hornbach", "21:55 · trebuia acum 5 min · poate întârzia",
                            "Piața Cibin", "21:50 · trebuia acum 10 min · poate întârzia", "class=\"plecari\"")))
                    .andExpect(content().string(not(containsString("aria-label=\"Linia 1 spre Hornbach\""))))
                    // D-073: cu ≤ 2 plecări, fără <details>
                    .andExpect(content().string(not(containsString("<details class=\"trecute-rest\">"))));
        }
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder("class=\"plecari\"",
                        "aria-label=\"Linia 3 spre Turnișor\"", "aria-label=\"Linia 2 spre Piața Cibin\"")));
    }

    @Test
    void withNinePastDeparturesTheTwoMostRecentShowAndTheRestWaitInADetails() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(withNineLinesPassed());
        importer.importNow();

        // D-073: un singur chenar, „(9)”; 39 și 38 vizibile, apoi „Arată încă 7” cu 37 … 31, în ordine
        java.util.List<String> order = new java.util.ArrayList<>(java.util.List.of(
                "class=\"trecute\"", "Trebuiau să treacă (9)",
                "21:54 · trebuia acum 6 min", "21:53 · trebuia acum 7 min",
                "<details class=\"trecute-rest\">", "Arată încă 7", "Arată mai puțin"));
        for (int m = 52; m >= 46; m--) {
            order.add("21:" + m + " · trebuia acum " + (60 - m) + " min");
        }
        order.add("</details>");
        order.add("class=\"plecari\"");
        mvc.perform(get("/statie/S_B"))
                .andExpect(content().string(org.hamcrest.Matchers.stringContainsInOrder(order)))
                .andExpect(content().string(not(containsString("<details class=\"trecute-rest\" open"))));
    }

    /** Mini-feed-ul cu liniile 31 … 39, fiecare cu o cursă din Turnul Sfatului la 21:46 … 21:54 (acum 14 … 6 min). */
    static byte[] withNineLinesPassed() {
        StringBuilder routes = new StringBuilder(MiniFeed.file("routes.txt"));
        StringBuilder trips = new StringBuilder(MiniFeed.file("trips.txt"));
        StringBuilder times = new StringBuilder(MiniFeed.file("stop_times.txt"));
        for (int i = 1; i <= 9; i++) {
            String line = "3" + i;
            routes.append("R").append(line).append(",MINI,").append(line).append(",Linia ").append(line).append(",3\n");
            trips.append("R").append(line).append(",LV,P").append(i).append(",Capăt ").append(line).append(",0,\n");
            String at = "21:" + (45 + i) + ":00";
            times.append("P").append(i).append(',').append(at).append(',').append(at).append(",S_B,1\n")
                    .append("P").append(i).append(",22:30:00,22:30:00,S_CIBIN,2\n");
        }
        return MiniFeed.zip(java.util.Map.of("routes.txt", routes.toString(), "trips.txt", trips.toString(),
                "stop_times.txt", times.toString()));
    }

    /**
     * Ca {@link #withADepartureTenMinutesAgo()}, plus linia 1 la 21:55 (acum 5 min), doar miercurea (deci fără
     * plecare viitoare azi sau mâine), și linia 3 la 22:05.
     */
    static byte[] withTwoLinesPassedAndAThirdNext() {
        return MiniFeed.zip(java.util.Map.of(
                "calendar.txt", MiniFeed.file("calendar.txt") + "MIE,0,0,1,0,0,0,0,20261101,20270630\n",
                "trips.txt", MiniFeed.file("trips.txt") + "R2,LV,T2_SEARA,Piața Cibin,0,\n"
                        + "R1,MIE,T1_SEARA,Hornbach,0,\nR3,LV,T3_SEARA,Turnișor,0,\n",
                "stop_times.txt", MiniFeed.file("stop_times.txt")
                        + "T2_SEARA,21:50:00,21:50:00,S_B,1\nT2_SEARA,22:00:00,22:00:00,S_CIBIN,2\n"
                        + "T1_SEARA,21:55:00,21:55:00,S_B,1\nT1_SEARA,22:10:00,22:10:00,S_HORNBACH,2\n"
                        + "T3_SEARA,22:05:00,22:05:00,S_B,1\nT3_SEARA,22:20:00,22:20:00,S_TURNISOR,2\n"));
    }
}
