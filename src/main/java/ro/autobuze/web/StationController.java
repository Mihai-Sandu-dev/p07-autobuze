package ro.autobuze.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import ro.autobuze.schedule.Favorites;
import ro.autobuze.schedule.NextDepartures;
import ro.autobuze.schedule.NextDepartures;
import ro.autobuze.schedule.StationBoard;

/**
 * Pagina de stație (DS-autobuze-statie), randată pe server, și aceleași date în JSON (C-002, D-050).
 * Ora curentă e cea de pe ceas, în Europe/Bucharest (D-047). Pentru utilizatorul logat, butonul de
 * favorită și, după a 11-a, mesajul limitei (D-062).
 */
@Controller
class StationController {

    private final NextDepartures next;
    private final Favorites favorites;
    private final Clock clock;

    StationController(NextDepartures next, Favorites favorites, Clock clock) {
        this.next = next;
        this.favorites = favorites;
        this.clock = clock;
    }

    @GetMapping("/statie/{stopId}")
    String page(@PathVariable String stopId, @RequestParam(required = false) String limita,
            @RequestParam(required = false) String raport, @RequestParam(required = false) String ordine,
            Principal principal, Model model) {
        StationBoard board = board(stopId);
        // „După oră” e implicit; „După linie” doar pe pagină, JSON-ul (C-002) rămâne după oră
        boolean byLine = "linie".equals(ordine);
        if (byLine) {
            board = new StationBoard(board.station(), board.now(), board.dayLabel(), board.feedImported(),
                    NextDepartures.byLine(board.groups()));
        }
        model.addAttribute("dupaLinie", byLine);
        model.addAttribute("board", board);
        model.addAttribute("stopId", stopId);
        model.addAttribute("favorita", principal != null && board.station() != null
                && favorites.any(principal.getName(), board.station().stopIds()));
        model.addAttribute("limita", principal != null && limita != null);
        // după un raport de abatere trimis (D-069)
        model.addAttribute("raportTrimis", principal != null && "trimis".equals(raport));
        return "statie";
    }

    @GetMapping("/api/statii/{stopId}/plecari")
    @ResponseBody
    @Tag(name = "Stații")
    @Operation(summary = "Următoarele plecări dintr-o stație", description = "C-002: primele 3 plecări pe fiecare "
            + "linie + capăt (D-018, D-051), cu cursele de după miezul nopții și excepțiile de calendar; plecarea "
            + "din ultimele 15 minute în `recent` (D-073); 404 pentru un stop_id care nu e în feed.")
    StationBoard json(@Parameter(description = "stop_id din feed", example = "1051") @PathVariable String stopId) {
        return board(stopId);
    }

    /** 404 pentru un stop_id care nu e în versiunea de feed activă. */
    private StationBoard board(String stopId) {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        return next.at(stopId, now).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
