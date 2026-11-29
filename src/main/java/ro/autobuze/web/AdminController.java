package ro.autobuze.web;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ro.autobuze.gtfs.GtfsImportService;
import ro.autobuze.gtfs.ImportStatus;
import ro.autobuze.schedule.Deviations;
import ro.autobuze.schedule.FeedDiff;

/**
 * Pagina de admin (DS-autobuze-admin), doar pentru ADMIN (D-058): importul pornit cu butonul, același serviciu ca
 * {@code /admin/import} (D-019, D-038), diferențele față de versiunea anterioară (D-003, D-068) și rapoartele de
 * abatere, cu ștergere definitivă (D-045).
 */
@Controller
class AdminController {

    private final GtfsImportService importer;
    private final TaskExecutor executor;
    private final FeedDiff diff;
    private final Deviations deviations;

    AdminController(GtfsImportService importer, @Qualifier("applicationTaskExecutor") TaskExecutor executor,
            FeedDiff diff, Deviations deviations) {
        this.importer = importer;
        this.executor = executor;
        this.diff = diff;
        this.deviations = deviations;
    }

    /** Starea importului, cum o arată pagina (mock-ul DS-autobuze-admin). */
    record ImportView(String chip, String chipClass, String detail, boolean running, String started, String duration,
            String version, String checksum, String rows) {
    }

    private static final DateTimeFormatter STARTED = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.of("Europe/Bucharest"));

    static ImportView view(ImportStatus s) {
        String[] chip = switch (s.state()) {
            case IDLE -> new String[] {"Fără import", "", "niciun import de la pornirea aplicației"};
            case RUNNING -> new String[] {"Rulează", "rulare", "reîncarcă pagina pentru stare"};
            case DONE -> new String[] {"Gata", "ok", "versiune nouă activă"};
            case UNCHANGED -> new String[] {"Neschimbat", "ok", "același checksum ca versiunea activă"};
            case FAILED -> new String[] {"Eșuat", "eroare", s.message() + "; versiunea activă rămâne"};
        };
        String checksum = s.checksum() == null ? "—"
                : s.checksum().substring(0, 12) + "…" + s.checksum().substring(s.checksum().length() - 4);
        String rows = s.rows() == null ? "—" : String.format(Locale.GERMANY, "%,d",
                s.rows().values().stream().mapToLong(Long::longValue).sum());
        return new ImportView(chip[0], chip[1], chip[2], s.state() == ImportStatus.State.RUNNING,
                s.startedAt() == null ? "—" : STARTED.format(s.startedAt()),
                s.durationMs() == null ? "—" : Math.round(s.durationMs() / 1000.0) + " s",
                s.feedVersionId() == null ? "—" : String.valueOf(s.feedVersionId()), checksum, rows);
    }

    @GetMapping("/admin")
    String page(@RequestParam(required = false) String sters, Model model) {
        model.addAttribute("importul", view(importer.status()));
        model.addAttribute("diferente", diff.latest().orElse(null));
        model.addAttribute("rapoarte", deviations.all());
        model.addAttribute("sters", sters != null);
        return "admin";
    }

    /** Pornește importul și se întoarce imediat; dacă rulează deja, pagina arată starea lui. */
    @PostMapping("/admin/importa")
    String startImport() {
        importer.start(executor);
        return "redirect:/admin";
    }

    @PostMapping("/admin/rapoarte/{id}/sterge")
    String delete(@PathVariable long id) {
        deviations.delete(id);
        return "redirect:/admin?sters";
    }
}
