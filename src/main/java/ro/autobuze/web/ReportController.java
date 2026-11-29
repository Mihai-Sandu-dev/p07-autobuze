package ro.autobuze.web;

import java.security.Principal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import ro.autobuze.schedule.Departure;
import ro.autobuze.schedule.Departures;
import ro.autobuze.schedule.Deviations;
import ro.autobuze.schedule.NextDepartures;
import ro.autobuze.schedule.ServiceCalendar;
import ro.autobuze.schedule.StationBoard;
import ro.autobuze.schedule.Stations;

/**
 * Raportul de abatere (DS-autobuze-raport-abatere), doar pentru utilizatorul logat (D-009, D-058): din grupul
 * linie + capăt al unei stații (D-028), una din plecările ultimelor 60 de minute și ora reală (D-017). Serverul
 * validează plecarea, formatul orei și intervalul abaterii (D-069); fără plecări, formularul o spune (D-036).
 */
@Controller
class ReportController {

    static final String NO_DEPARTURE = "Alege o plecare din listă.";
    static final String BAD_TIME = "Scrie ora în formatul HH:MM.";
    static final String OUT_OF_RANGE = "Ora reală trebuie să fie între 30 de minute înainte și 2 ore după ora din orar.";
    static final int MIN_DEVIATION = -30;
    static final int MAX_DEVIATION = 120;
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    /** O plecare din listă: cheia din formular, ora, de cât timp a plecat. */
    record Choice(String key, String time, String ago, Departure departure) {
    }

    private final ServiceCalendar calendar;
    private final Stations stations;
    private final Departures departures;
    private final NextDepartures next;
    private final Deviations deviations;
    private final Clock clock;

    ReportController(ServiceCalendar calendar, Stations stations, Departures departures, NextDepartures next,
            Deviations deviations, Clock clock) {
        this.calendar = calendar;
        this.stations = stations;
        this.departures = departures;
        this.next = next;
        this.deviations = deviations;
        this.clock = clock;
    }

    @GetMapping("/raport")
    String form(@RequestParam String statie, @RequestParam String linie, @RequestParam String capat, Model model) {
        prepare(statie, linie, capat, model);
        return "raport";
    }

    @PostMapping("/raport")
    String send(@RequestParam String statie, @RequestParam String linie, @RequestParam String capat,
            @RequestParam(required = false) String plecare, @RequestParam(required = false) String ora,
            Principal principal, Model model) {
        List<Choice> choices = prepare(statie, linie, capat, model);
        model.addAttribute("ales", plecare);
        model.addAttribute("ora", ora);
        Optional<Choice> chosen = choices.stream().filter(c -> c.key().equals(plecare)).findFirst();
        if (chosen.isEmpty()) {
            model.addAttribute("eroarePlecare", NO_DEPARTURE);
            return "raport";
        }
        if (ora == null || !ora.strip().matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            model.addAttribute("eroareOra", BAD_TIME);
            return "raport";
        }
        Departure d = chosen.get().departure();
        int deviation = Deviations.minutes(d.time(), LocalTime.parse(ora.strip()));
        if (deviation < MIN_DEVIATION || deviation > MAX_DEVIATION) {
            model.addAttribute("eroareOra", OUT_OF_RANGE);
            return "raport";
        }
        int feedSec = (int) Duration.between(d.serviceDate().atStartOfDay(), d.time()).toSeconds();
        deviations.save(new Deviations.NewReport(principal.getName(), linie, d.stopId(), d.directionId(),
                d.serviceDate(), feedSec, feedSec + deviation * 60, deviation));
        return "redirect:" + UriComponentsBuilder.fromPath("/statie/{id}").queryParam("raport", "trimis")
                .buildAndExpand(statie).encode().toUriString();
    }

    /** Stația, linia și plecările grupului din ultimele 60 de minute, cele mai noi primele; 404 pentru o stație necunoscută. */
    private List<Choice> prepare(String stopId, String line, String headsign, Model model) {
        long fv = calendar.activeFeedVersion().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        StationBoard.Station station = stations.of(fv, stopId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        List<Choice> choices = departures.between(fv, station.stopIds(), now.minusMinutes(60), now.plusSeconds(1))
                .stream()
                .filter(d -> line.equals(d.routeShortName()) && Objects.equals(headsign, d.headsign()))
                .sorted(Comparator.comparing(Departure::time).reversed())
                .map(d -> new Choice(d.serviceDate() + "|" + d.tripId() + "|" + d.stopSequence(),
                        d.time().format(HH_MM), "acum " + Duration.between(d.time(), now).toMinutes() + " min", d))
                .toList();
        model.addAttribute("statie", stopId);
        model.addAttribute("station", station);
        model.addAttribute("linie", line);
        model.addAttribute("capat", headsign);
        model.addAttribute("culori", next.colorsOf(fv, line));
        model.addAttribute("plecari", choices);
        return choices;
    }
}
