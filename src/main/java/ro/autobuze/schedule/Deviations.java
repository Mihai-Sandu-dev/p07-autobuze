package ro.autobuze.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Rapoartele de abatere (D-009, D-016, D-017, D-025, D-035, D-045). */
@Repository
public class Deviations {

    /** Un raport nou al unui utilizator logat. */
    public record NewReport(String userEmail, String line, String stopKey, Integer directionId, LocalDate serviceDate,
            int feedTimeSec, int actualTimeSec, int deviationMin) {
    }

    /** Un raport, pentru liste: sursa, linia, capătul și stația (din feed-ul activ, dacă le găsește), orele. */
    public record Entry(long id, String source, String line, String headsign, String stopName, LocalDate serviceDate,
            String feedTime, String actualTime, int deviationMin) {

        public String deviationText() {
            return signed(deviationMin);
        }
    }

    /** O celulă din tabelul mediilor: media cu o zecimală și numărul de rapoarte. */
    public record Cell(String average, int count) {
    }

    /** Un rând din tabelul mediilor: ora din orar și celulele pe tipuri de zi (null fără rapoarte). */
    public record HourRow(String label, List<Cell> cells) {
    }

    /** Abaterile unei linii: mediile pe ore și tipuri de zi, ultimele 20 de rapoarte. */
    public record LineDeviations(List<HourRow> hours, List<Entry> latest) {
    }

    public void save(NewReport report) {
        throw new UnsupportedOperationException("încă nu");
    }

    public LineDeviations forLine(String line) {
        throw new UnsupportedOperationException("încă nu");
    }

    public List<Entry> all() {
        throw new UnsupportedOperationException("încă nu");
    }

    public boolean delete(long id) {
        throw new UnsupportedOperationException("încă nu");
    }

    /** Abaterea în minute: ora reală cea mai apropiată de ora din orar, minus ora din orar (D-069). */
    public static int minutes(LocalDateTime feed, LocalTime actual) {
        throw new UnsupportedOperationException("încă nu");
    }

    /** „+4”, „−1” (semnul minus tipografic), „0”. */
    public static String signed(int minutes) {
        throw new UnsupportedOperationException("încă nu");
    }

    /** „+4,5”, „−1,0”, „0,0”. */
    public static String average(double minutes) {
        throw new UnsupportedOperationException("încă nu");
    }
}
