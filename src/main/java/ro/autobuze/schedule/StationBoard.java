package ro.autobuze.schedule;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Următoarele plecări dintr-o stație (D-018, D-048, D-051), pentru pagina de stație și pentru
 * JSON-ul din C-002 (D-050). Numele componentelor sunt câmpurile din C-002.
 *
 * @param station null dacă nu există versiune de feed activă
 */
public record StationBoard(Station station, LocalDateTime now, String dayLabel, boolean feedImported,
        List<Group> groups) {

    /** Zona „Trebuiau să treacă” (D-072): grupurile cu o plecare trecută, cea mai recentă primul; doar pagina. */
    public List<Group> past() {
        return past(groups);
    }

    /** Cardurile de plecări de sub zonă (D-072): grupurile cu cel puțin o plecare viitoare; doar pagina. */
    public List<Group> upcoming() {
        return upcoming(groups);
    }

    /** Ca {@link #past()}, pentru grupurile unei favorite de pe „Acasă”. */
    public static List<Group> past(List<Group> groups) {
        return groups.stream().filter(g -> g.recent() != null)
                .sorted(Comparator.comparing((Group g) -> g.recent().at()).reversed()).toList();
    }

    /** Ca {@link #upcoming()}, pentru grupurile unei favorite de pe „Acasă”. */
    public static List<Group> upcoming(List<Group> groups) {
        return groups.stream().filter(g -> !g.departures().isEmpty()).toList();
    }

    /** O stație din aplicație: rândurile grupate din stops.txt (D-031), cu media pozițiilor lor. */
    public record Station(String name, List<String> stopIds, double lat, double lon) {
    }

    /**
     * O linie cu un capăt (D-051), cu primele 3 plecări; culorile sunt hex fără „#”. {@code recent}: plecarea din
     * ultimele 15 minute (D-070), sau null; un grup poate avea doar {@code recent}, fără plecări viitoare.
     */
    public record Group(String line, String headsign, String color, String textColor, List<Entry> departures,
            Recent recent) {

        public Group(String line, String headsign, String color, String textColor, List<Entry> departures) {
            this(line, headsign, color, textColor, departures, null);
        }

        /** Fundalul etichetei în dark (D-071); doar pentru pagină, nu intră în JSON (C-002). */
        public String darkColor() {
            return LineColors.darkBackground(color);
        }
    }

    /**
     * Plecarea de acum 1–15 minute (D-070): ora din orar, momentul, minutele trecute, întârzierea obișnuită raportată
     * (textul de pe pagină, media rotunjită sau null, numărul de rapoarte).
     */
    public record Recent(String time, LocalDateTime at, int minutesAgo, String usualText, Integer usualMinutes,
            int reports) {
    }

    /**
     * O plecare: ora de pe ceas („HH:mm”), momentul, dacă e mâine (data de pe ceas) și minutele de
     * acum până la ea.
     */
    public record Entry(String time, LocalDateTime at, boolean tomorrow, int minutes) {

        /** „în 4 min”, „în 1 h 7 min”, „în 2 h” (mock-ul DS-autobuze-statie); sub un minut, „acum” (D-052). */
        public String untilText() {
            if (minutes <= 0) {
                return "acum";
            }
            int hours = minutes / 60;
            int rest = minutes % 60;
            if (hours == 0) {
                return "în " + rest + " min";
            }
            return rest == 0 ? "în " + hours + " h" : "în " + hours + " h " + rest + " min";
        }
    }
}
