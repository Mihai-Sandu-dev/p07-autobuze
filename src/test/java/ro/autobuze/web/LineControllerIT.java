package ro.autobuze.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
 * Pagina de linie (DS-autobuze-linie, D-060) pe mini-feed, cu ceasul oprit miercuri 25.11.2026, 22:00.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LineControllerIT {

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
    void linePageShowsTheMockParts() throws Exception {
        mvc.perform(get("/linie/2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<title>Linia 2 · Staționar — când vine autobuzul?</title>")))
                .andExpect(content().string(containsString("Linia 2</span></h1>")))
                .andExpect(content().string(containsString("Turnul Sfatului - Piața Cibin")))
                // sensul și stațiile cu link (D-060)
                .andExpect(content().string(containsString("Piața Cibin")))
                .andExpect(content().string(containsString("Stațiile, în ordine")))
                .andExpect(content().string(containsString("<a href=\"/statie/S_NOAPTE\">Strada Noaptea</a>")))
                // orarul pe rânduri de oră, cu data fiecărei coloane
                .andExpect(content().string(containsString("Orarul din Turnul Sfatului")))
                .andExpect(content().string(containsString("Lucrătoare<span>miercuri, 25 noiembrie</span>")))
                .andExpect(content().string(containsString("Sâmbătă<span>28 noiembrie</span>")))
                .andExpect(content().string(containsString("Duminică<span>29 noiembrie</span>")))
                .andExpect(content().string(containsString("Nu circulă")))
                .andExpect(content().string(containsString("class=\"alt-traseu\"")))
                .andExpect(content().string(containsString(
                        "◦ Traseu diferit: cursa nu trece prin toate stațiile de mai sus. Vezi pagina stației.")))
                .andExpect(content().string(containsString(
                        "Duminică: de sărbători, Tursib poate circula după alt orar: vezi pagina stației pentru ziua aceea.")))
                // harta: traseul și stațiile, pentru harta-mini.js
                .andExpect(content().string(containsString("data-trasee=\"[[[45.7929,24.152],[45.8019,24.152],[45.8003,24.1475]]]\"")))
                .andExpect(content().string(containsString("src=\"/js/harta-mini.js\"")))
                // D-035: abaterile raportate (aprobat de autor să înlocuiască vechea aserțiune, 2026-11-29)
                .andExpect(content().string(containsString("<h2>Abateri raportate</h2>")));
    }

    @Test
    void todaysColumnIsTheDefaultTabWithTheCurrentHourAndTheNextDeparture() throws Exception {
        // D-075: miercuri 25.11, 22:00; o cursă a liniei 2 la 22:30 din Turnul Sfatului
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(MiniFeed.zip(java.util.Map.of(
                "trips.txt", MiniFeed.file("trips.txt") + "R2,LV,T2_SEARA,Piața Cibin,0,\n",
                "stop_times.txt", MiniFeed.file("stop_times.txt")
                        + "T2_SEARA,22:30:00,22:30:00,S_B,1\nT2_SEARA,22:40:00,22:40:00,S_CIBIN,2\n")));
        importer.importNow();

        mvc.perform(get("/linie/2"))
                .andExpect(status().isOk())
                .andExpect(content().string(matchesPattern("(?s).*<nav class=\"zile-tab\" aria-label=\"Ziua din orar\">\\s*"
                        // D-076: fără JS, linkul duce la orarul sensului (?sens=…#orar-…); actualizat cu acordul autorului
                        + "<a href=\"/linie/2\\?zi=lucratoare&amp;sens=0#orar-0\" aria-current=\"page\">Lucrătoare</a>\\s*"
                        + "<a href=\"/linie/2\\?zi=sambata&amp;sens=0#orar-0\">Sâmbătă</a>\\s*"
                        + "<a href=\"/linie/2\\?zi=duminica&amp;sens=0#orar-0\">Duminică</a>.*")))
                .andExpect(content().string(containsString("<table class=\"orar\" data-zi=\"0\">")))
                .andExpect(content().string(matchesPattern(
                        "(?s).*<tr class=\"ora-curenta\">\\s*<th scope=\"row\">22</th>\\s*<td class=\"z0 azi\">"
                        + "<span class=\"m urmatoarea\">30<small>următoarea</small></span></td>.*")))
                // un singur „următoarea”: 23:50 nu mai e marcată
                .andExpect(content().string(matchesPattern("(?s)(?!.*urmatoarea.*urmatoarea).*")));

        // ?zi=sambata: tab-ul ales; evidențierile rămân în coloana de azi
        mvc.perform(get("/linie/2").param("zi", "sambata"))
                .andExpect(content().string(containsString("<a href=\"/linie/2?zi=sambata&amp;sens=0#orar-0\" aria-current=\"page\">Sâmbătă</a>")))
                .andExpect(content().string(containsString("<table class=\"orar\" data-zi=\"1\">")))
                .andExpect(content().string(containsString("<tr class=\"ora-curenta\">")));
        // un ?zi necunoscut: tab-ul implicit
        mvc.perform(get("/linie/2").param("zi", "<script>"))
                .andExpect(content().string(containsString("<table class=\"orar\" data-zi=\"0\">")));
    }

    @Test
    void withoutJsTheTabLinkOpensTheDirectionItCameFromAtItsTimetable() throws Exception {
        // D-076: o linie cu două sensuri; ?sens=1 deschide al doilea, iar orarul lui are id="orar-1"
        jdbc.execute("truncate feed_versions restart identity cascade");
        FEED.serve(MiniFeed.zip(java.util.Map.of(
                "trips.txt", MiniFeed.file("trips.txt") + "R2,LV,T2_INAPOI,Turnul Sfatului,1,\n",
                "stop_times.txt", MiniFeed.file("stop_times.txt")
                        + "T2_INAPOI,09:00:00,09:00:00,S_CIBIN,1\nT2_INAPOI,09:10:00,09:10:00,S_B,2\n")));
        importer.importNow();

        String closed = "<details class=\"sens-bloc\"(?![^>]*open)[^>]*>";
        String open = "<details class=\"sens-bloc\" open[^>]*>";
        mvc.perform(get("/linie/2"))
                .andExpect(content().string(matchesPattern("(?s).*" + open + ".*id=\"orar-0\".*" + closed + ".*id=\"orar-1\".*")))
                .andExpect(content().string(containsString("href=\"/linie/2?zi=sambata&amp;sens=1#orar-1\"")));
        mvc.perform(get("/linie/2").param("zi", "sambata").param("sens", "1"))
                .andExpect(content().string(matchesPattern("(?s).*" + closed + ".*id=\"orar-0\".*" + open + ".*id=\"orar-1\".*")));
        // un ?sens greșit: primul sens, ca fără parametru
        for (String sens : new String[] {"7", "-1", "x"}) {
            mvc.perform(get("/linie/2").param("sens", sens))
                    .andExpect(status().isOk())
                    .andExpect(content().string(matchesPattern("(?s).*" + open + ".*id=\"orar-0\".*" + closed + ".*id=\"orar-1\".*")));
        }
    }

    @Test
    void anUnknownLineIs404() throws Exception {
        mvc.perform(get("/linie/NU_EXISTA")).andExpect(status().isNotFound());
    }

    @Test
    void withoutAnImportedFeedThePageSaysSo() throws Exception {
        jdbc.execute("truncate feed_versions restart identity cascade");
        mvc.perform(get("/linie/2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Orarul nu e încă importat")))
                .andExpect(content().string(containsString(
                        "Liniile apar după primul import al orarului Tursib. Revino peste câteva minute.")));
    }

    @Autowired
    ro.autobuze.schedule.Deviations deviations;

    /** Un raport de teren pe linia 3, din Bulevardul Victoriei (S_C). */
    void report(String date, String hhmm, int deviation) {
        String[] p = hhmm.split(":");
        int feed = Integer.parseInt(p[0]) * 3600 + Integer.parseInt(p[1]) * 60;
        jdbc.update("insert into deviation_reports (source, route_short_name, stop_key, direction_id, service_date,"
                + " feed_time_sec, actual_time_sec, deviation_min) values ('teren', '3', 'S_C', 0, ?::date, ?, ?, ?)",
                date, feed, feed + deviation * 60, deviation);
    }

    @org.junit.jupiter.api.AfterEach
    void removeReports() {
        jdbc.update("delete from deviation_reports where route_short_name = '3'");
    }

    @Test
    void theLinePageShowsTheAverageDeviationPerHourAndDayType() throws Exception {
        removeReports();
        report("2026-11-25", "07:10", 4);  // miercuri, lucrătoare
        report("2026-11-25", "07:40", 5);
        report("2026-11-25", "16:20", 6);
        report("2026-11-28", "07:10", -1); // sâmbătă
        report("2026-11-29", "07:10", 2);  // duminică
        report("2026-11-30", "07:10", 4);  // luni, Sf. Andrei: sărbătoare legală (D-061)

        // D-016: media pe ora din orar, pe tip de zi; cu o zecimală și numărul de rapoarte; doar orele cu rapoarte
        mvc.perform(get("/linie/3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<h2>Abateri raportate</h2>")))
                .andExpect(content().string(matchesPattern("(?s).*<th scope=\"row\">07:00–07:59</th>\\s*"
                        + "<td>\\+4,5 <small>\\(2\\)</small></td>\\s*<td>−1,0 <small>\\(1\\)</small></td>\\s*"
                        + "<td>\\+3,0 <small>\\(2\\)</small></td>.*")))
                .andExpect(content().string(matchesPattern("(?s).*<th scope=\"row\">16:00–16:59</th>\\s*"
                        + "<td>\\+6,0 <small>\\(1\\)</small></td>\\s*<td class=\"gol\">—</td>.*")))
                .andExpect(content().string(not(containsString("10:00–10:59"))))
                // D-035: ultimele rapoarte, cele mai noi primele, cu sursa
                .andExpect(content().string(matchesPattern("(?s).*<h3>Ultimele rapoarte</h3>.*"
                        + "30\\.11 · Bulevardul Victoriei · 07:10 → 07:14.*<span class=\"sursa\">teren</span>.*"
                        + "29\\.11 · Bulevardul Victoriei.*")));
    }

    @Test
    void aDeletedReportLeavesTheAverage() throws Exception {
        removeReports();
        report("2026-11-29", "07:10", 2);
        report("2026-11-30", "07:10", 4);
        long holiday = jdbc.queryForObject("select id from deviation_reports where route_short_name = '3'"
                + " and service_date = date '2026-11-30'", Long.class);

        deviations.delete(holiday);

        mvc.perform(get("/linie/3"))
                .andExpect(content().string(matchesPattern("(?s).*<td>\\+2,0 <small>\\(1\\)</small></td>.*")));
    }

    @Test
    void aLineWithoutReportsSaysSo() throws Exception {
        mvc.perform(get("/linie/1"))
                .andExpect(content().string(containsString("Încă nu sunt rapoarte de abatere pentru linia 1.")));
    }
}
