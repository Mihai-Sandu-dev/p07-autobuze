package ro.autobuze.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import ro.autobuze.schedule.ServiceCalendar;
import ro.autobuze.schedule.StationDirectory;
import ro.autobuze.schedule.TripPlanner;
import ro.autobuze.schedule.TripPlanner.PlanException;

/**
 * Planificatorul (DS-autobuze-planificator): pagina {@code /planificator}, un formular GET randat pe
 * server, și același rezultat în JSON la {@code /api/planificator} (C-004, D-050, D-065). Pe pagină,
 * stațiile se scriu cu numele (potrivite fără majuscule și diacritice); în JSON, cu {@code stop_id}.
 */
@Controller
class PlannerController {

    static final String NO_FROM = "Alege stația de plecare.";
    static final String NO_TO = "Alege stația de sosire.";
    static final String BAD_TIME = "Scrie ora în formatul HH:MM.";

    private final TripPlanner planner;
    private final ServiceCalendar calendar;
    private final StationDirectory directory;
    private final Clock clock;

    PlannerController(TripPlanner planner, ServiceCalendar calendar, StationDirectory directory, Clock clock) {
        this.planner = planner;
        this.calendar = calendar;
        this.directory = directory;
        this.clock = clock;
    }

    @GetMapping("/planificator")
    String page(@RequestParam(required = false) String de, @RequestParam(required = false) String la,
            @RequestParam(required = false) String cand, @RequestParam(required = false) String data,
            @RequestParam(required = false) String ora, Model model) {
        LocalDateTime now = now();
        boolean atTime = "ora".equals(cand);
        model.addAttribute("de", de == null ? "" : de.strip());
        model.addAttribute("la", la == null ? "" : la.strip());
        model.addAttribute("laOra", atTime);
        model.addAttribute("data", data != null && !data.isBlank() ? data : now.toLocalDate().toString());
        model.addAttribute("ora", ora != null && !ora.isBlank() ? ora : now.toLocalTime().toString().substring(0, 5));

        Optional<Long> active = calendar.activeFeedVersion();
        model.addAttribute("feedImported", active.isPresent());
        if (active.isEmpty()) {
            return "planificator";
        }
        long fv = active.get();
        ServiceCalendar.Validity validity = calendar.validity(fv);
        model.addAttribute("validitate", validity);
        model.addAttribute("statii", directory.all(fv));
        if (de == null && la == null) {
            return "planificator";
        }

        try {
            StationDirectory.MapStation from = station(fv, de, "de", NO_FROM);
            model.addAttribute("de", from.name());
            StationDirectory.MapStation to = station(fv, la, "la", NO_TO);
            model.addAttribute("la", to.name());
            LocalDateTime at = atTime ? at(data, ora, now, () -> validity) : now;
            model.addAttribute("plan", planner.plan(from.stopId(), to.stopId(), at));
        } catch (PlanException e) {
            model.addAttribute("eroare", e.getMessage());
            model.addAttribute("campEroare", e.field());
        }
        return "planificator";
    }

    @GetMapping("/api/planificator")
    @ResponseBody
    @Tag(name = "Planificator")
    @Operation(summary = "Itinerarii cu cel mult un transfer", description = "C-004: primele 3 itinerarii, după "
            + "sosire (D-002, D-012, D-013); 400 cu `message` pentru stații lipsă sau necunoscute, dată sau oră greșită.")
    ResponseEntity<?> json(
            @Parameter(description = "stop_id de plecare", example = "1051") @RequestParam(required = false) String de,
            @Parameter(description = "stop_id de sosire") @RequestParam(required = false) String la,
            @Parameter(description = "data, YYYY-MM-DD (implicit azi)") @RequestParam(required = false) String data,
            @Parameter(description = "ora, HH:MM (implicit acum)") @RequestParam(required = false) String ora) {
        try {
            if (de == null || de.isBlank()) {
                throw new PlanException("de", NO_FROM);
            }
            if (la == null || la.isBlank()) {
                throw new PlanException("la", NO_TO);
            }
            LocalDateTime now = now();
            LocalDateTime at = now;
            if ((data != null && !data.isBlank()) || (ora != null && !ora.isBlank())) {
                // D-066: perioada de valabilitate se citește doar pentru mesajul unei date greșite
                at = at(data == null || data.isBlank() ? now.toLocalDate().toString() : data,
                        ora == null || ora.isBlank() ? "00:00" : ora, now,
                        () -> calendar.activeFeedVersion().map(calendar::validity).orElse(null));
            }
            return ResponseEntity.ok(planner.plan(de.strip(), la.strip(), at));
        } catch (PlanException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

    /** Stația scrisă în câmp, potrivită după nume (D-065). */
    private StationDirectory.MapStation station(long fv, String text, String field, String missing) {
        if (text == null || text.isBlank()) {
            throw new PlanException(field, missing);
        }
        return directory.byName(fv, text)
                .orElseThrow(() -> new PlanException(field, TripPlanner.unknownStation(text.strip())));
    }

    /**
     * Data și ora alese (D-065): o dată care nu se poate citi primește mesajul perioadei de valabilitate,
     * o oră care nu se poate citi, „Scrie ora în formatul HH:MM.”.
     */
    private static LocalDateTime at(String data, String ora, LocalDateTime now,
            Supplier<ServiceCalendar.Validity> validity) {
        LocalDate date;
        try {
            date = data == null || data.isBlank() ? now.toLocalDate() : LocalDate.parse(data.strip());
        } catch (DateTimeParseException e) {
            ServiceCalendar.Validity known = validity.get();
            if (known == null) {
                return now; // fără feed importat: răspunsul spune asta (feedImported: false)
            }
            throw new PlanException("data", TripPlanner.outsideValidity(known));
        }
        try {
            return date.atTime(ora == null || ora.isBlank() ? now.toLocalTime() : LocalTime.parse(ora.strip()));
        } catch (DateTimeParseException e) {
            throw new PlanException("ora", BAD_TIME);
        }
    }
}
