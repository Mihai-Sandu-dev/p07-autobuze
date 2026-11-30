package ro.autobuze.schedule;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Rezultatul planificatorului (D-002, D-013, D-064), pentru pagina {@code /planificator} și pentru
 * JSON-ul din C-004 (D-065). Numele componentelor sunt câmpurile din C-004.
 *
 * @param from null dacă nu există versiune de feed activă
 * @param at momentul de la care se caută (ora de pe ceas, D-047)
 */
public record Plan(Place from, Place to, LocalDateTime at, String dayLabel, boolean feedImported,
        List<Itinerary> itineraries) {

    /** O stație (D-031): unul dintre {@code stop_id}-urile ei și numele. */
    public record Place(String stopId, String name) {
    }

    /**
     * Un itinerariu: una sau două curse. {@code tomorrow}: pleacă în ziua de după {@code at};
     * {@code transfer} e null la un itinerariu direct.
     */
    public record Itinerary(LocalDateTime departure, LocalDateTime arrival, boolean tomorrow, int transfers,
            List<Leg> legs, Transfer transfer) {
    }

    /** O cursă din itinerariu: linia, capătul, culorile etichetei (hex fără „#”), urcarea și coborârea. */
    public record Leg(String line, String headsign, String color, String textColor, Place from, Place to,
            LocalDateTime departure, LocalDateTime arrival) {

        /** Fundalul etichetei în dark (D-071); doar pentru pagină, nu intră în JSON. */
        public String darkColor() {
            return LineColors.darkBackground(color);
        }
    }

    /**
     * Transferul (D-012): de la stația de coborâre la cea de urcare, metrii în linie dreaptă, minutele
     * de mers rotunjite în sus și minutele de așteptare (D-064).
     */
    public record Transfer(Place fromStop, Place toStop, int walkM, int walkMin, int waitMin) {
    }
}
