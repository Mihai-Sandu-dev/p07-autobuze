package ro.autobuze.web;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import ro.autobuze.schedule.Deviations;
import ro.autobuze.schedule.LinePage;
import ro.autobuze.schedule.Lines;
import ro.autobuze.schedule.ServiceCalendar;

/**
 * Pagina de linie (DS-autobuze-linie, D-060), randată pe server (D-050); traseele și stațiile pentru hartă
 * vin în pagină ca liste de coordonate (harta-mini.js). 404 pentru o linie care nu e în versiunea activă.
 */
@Controller
class LineController {

    private final Lines lines;
    private final Deviations deviations;
    private final ServiceCalendar calendar;
    private final Clock clock;

    LineController(Lines lines, Deviations deviations, ServiceCalendar calendar, Clock clock) {
        this.lines = lines;
        this.deviations = deviations;
        this.calendar = calendar;
        this.clock = clock;
    }

    @GetMapping("/linie/{line}")
    String page(@PathVariable String line, @RequestParam(required = false) String zi,
            @RequestParam(required = false) String sens, Model model) {
        model.addAttribute("line", line);
        Optional<Long> fv = calendar.activeFeedVersion();
        model.addAttribute("feedImported", fv.isPresent());
        if (fv.isEmpty()) {
            return "linie";
        }
        LocalDateTime now = LocalDateTime.now(clock);
        LinePage page = lines.page(fv.get(), line, now.toLocalDate())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("page", page);
        // D-075: tab-ul de pe mobil (?zi=…, altfel coloana de azi sau data cea mai apropiată) și ora pentru evidențieri
        int tab = LinePage.Timetable.tabOf(zi);
        if (tab < 0) {
            tab = page.directions().isEmpty() ? 0 : page.directions().get(0).timetable().defaultTab(now.toLocalDate());
        }
        model.addAttribute("zi", tab);
        model.addAttribute("zile", LinePage.Timetable.SLUGS);
        model.addAttribute("acum", now);
        // D-076: fără JS, tab-ul revine la sensul din care a fost apăsat; altfel, primul sens deschis
        int open = 0;
        if (sens != null && sens.matches("\\d{1,3}") && Integer.parseInt(sens) < page.directions().size()) {
            open = Integer.parseInt(sens);
        }
        model.addAttribute("sensDeschis", open);
        model.addAttribute("trasee", page.directions().stream()
                .map(d -> points(d.shape())).collect(Collectors.joining(",", "[", "]")));
        Set<String> stops = new LinkedHashSet<>();
        page.directions().forEach(d -> d.stops().forEach(s -> stops.add(point(s.lat(), s.lon()))));
        model.addAttribute("statii", "[" + String.join(",", stops) + "]");
        // D-016, D-035: media pe ore și tip de zi, ultimele 20 de rapoarte
        model.addAttribute("abateri", deviations.forLine(line));
        return "linie";
    }

    private static String points(List<double[]> shape) {
        return shape.stream().map(p -> point(p[0], p[1])).collect(Collectors.joining(",", "[", "]"));
    }

    /** [lat,lon], rotunjite la 5 zecimale (~1 m), ca pagina să rămână mică. */
    private static String point(double lat, double lon) {
        return "[" + Math.round(lat * 1e5) / 1e5 + "," + Math.round(lon * 1e5) / 1e5 + "]";
    }
}
