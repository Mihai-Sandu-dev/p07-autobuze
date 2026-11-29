package ro.autobuze.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Combinarea curselor în itinerarii, fără DB (D-002, D-012, D-013, D-064).
 */
final class Itineraries {

    /** O oprire a unei curse, cu orele de pe ceas (D-047). */
    record Stop(String stopId, String name, int sequence, LocalDateTime arrival, LocalDateTime departure) {
    }

    /**
     * O cursă într-o zi de serviciu. {@code key} o deosebește de aceeași cursă în altă zi. Din stația
     * de plecare: prima oprire e urcarea, apoi cele de după. Spre stația de sosire: ultima oprire e
     * coborârea, înainte cele de dinainte.
     */
    record Run(String key, String line, String headsign, LineColors colors, List<Stop> stops) {
    }

    private Itineraries() {
    }

    /**
     * Cel mult 3 itinerarii, ordonate după sosire.
     *
     * @param fromOrigin cursele care pleacă din stația de plecare
     * @param destination {@code stop_id}-urile stației de sosire
     * @param toDestination cursele care ajung în stația de sosire
     * @param walkM perechile de transfer (D-063): de la stop → la stop → metri
     * @param today ziua lui {@code at}, pentru {@code tomorrow}
     */
    static List<Plan.Itinerary> best(List<Run> fromOrigin, Set<String> destination, List<Run> toDestination,
            Map<String, Map<String, Double>> walkM, LocalDate today) {
        throw new UnsupportedOperationException("încă nu");
    }
}
