package ro.autobuze.schedule;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Combinarea curselor în itinerarii, fără DB (D-002, D-012, D-013, D-064). Un itinerariu e direct
 * (aceeași cursă trece prin plecare și apoi prin sosire) sau cu un transfer: coborârea la s, urcarea
 * la s′, cu (s, s′) în perechile de transfer și plecarea de la s′ după 2 min + mersul pe jos.
 */
final class Itineraries {

    static final int LIMIT = 3;
    static final int MIN_TRANSFER_SEC = 120;
    static final double WALK_M_PER_SEC = 1.2;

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

    /** Un candidat, cu ce trebuie pentru ordine și egalități (D-064). */
    private record Candidate(Plan.Itinerary itinerary, double walkM, String order) {
    }

    /** O urcare posibilă în a doua cursă: oprirea de urcare și coborârea în stația de sosire. */
    private record Boarding(Run run, Stop stop, Stop end) {
    }

    /**
     * Urcările dintr-un stop, sortate după plecare, cu indicele celei care ajunge cel mai devreme
     * dintre cele de la fiecare poziție încolo.
     */
    private record Boardings(List<Boarding> byDeparture, int[] earliestFrom) {

        static Boardings of(List<Boarding> list) {
            List<Boarding> sorted = new ArrayList<>(list);
            sorted.sort(Comparator.comparing((Boarding b) -> b.stop().departure()).thenComparing(b -> b.run().key()));
            int[] earliest = new int[sorted.size()];
            for (int i = sorted.size() - 1; i >= 0; i--) {
                boolean better = i == sorted.size() - 1
                        || !sorted.get(earliest[i + 1]).end().arrival().isBefore(sorted.get(i).end().arrival());
                earliest[i] = better ? i : earliest[i + 1];
            }
            return new Boardings(sorted, earliest);
        }

        /** Urcarea care ajunge cel mai devreme, dintre cele care pleacă la {@code ready} sau după. */
        Boarding earliestArrivalFrom(LocalDateTime ready) {
            int lo = 0;
            int hi = byDeparture.size();
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (byDeparture.get(mid).stop().departure().isBefore(ready)) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            return lo < byDeparture.size() ? byDeparture.get(earliestFrom[lo]) : null;
        }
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
        List<Candidate> candidates = new ArrayList<>();
        for (Run first : fromOrigin) {
            direct(first, destination, today).ifPresent(candidates::add);
        }
        candidates.addAll(withTransfer(fromOrigin, destination, toDestination, walkM, today));

        // După sosire; la aceeași sosire, plecarea cea mai târzie, apoi direct, apoi mers mai scurt (D-064)
        candidates.sort(Comparator.comparing((Candidate c) -> c.itinerary().arrival())
                .thenComparing(c -> c.itinerary().departure(), Comparator.reverseOrder())
                .thenComparingInt(c -> c.itinerary().transfers())
                .thenComparingDouble(Candidate::walkM)
                .thenComparing(Candidate::order));
        // Un candidat e dominat dacă unul de dinaintea lui (sosire la fel sau mai devreme) pleacă la fel
        // sau mai târziu; deci rămâne doar dacă pleacă după toți cei de dinainte.
        List<Plan.Itinerary> result = new ArrayList<>();
        LocalDateTime latestDeparture = null;
        for (Candidate c : candidates) {
            LocalDateTime departure = c.itinerary().departure();
            if (latestDeparture == null || departure.isAfter(latestDeparture)) {
                result.add(c.itinerary());
                latestDeparture = departure;
                if (result.size() == LIMIT) {
                    break;
                }
            }
        }
        return result;
    }

    /** Cursa trece prin sosire după urcare: prima oprire din stația de sosire. */
    private static Optional<Candidate> direct(Run run, Set<String> destination, LocalDate today) {
        Stop board = run.stops().get(0);
        for (Stop s : run.stops().subList(1, run.stops().size())) {
            if (destination.contains(s.stopId())) {
                Plan.Leg leg = leg(run, board, s);
                return Optional.of(new Candidate(new Plan.Itinerary(board.departure(), s.arrival(),
                        board.departure().toLocalDate().isAfter(today), 0, List.of(leg), null), 0,
                        run.key()));
            }
        }
        return Optional.empty();
    }

    /**
     * Pentru fiecare primă cursă, transferul cu sosirea cea mai devreme (la egalitate, mersul cel mai
     * scurt): plecarea e aceeași, deci celelalte ar fi oricum dominate (D-064). Urcările din fiecare stop
     * sunt sortate după plecare, deci nu se încearcă toate perechile de curse.
     */
    private static List<Candidate> withTransfer(List<Run> fromOrigin, Set<String> destination,
            List<Run> toDestination, Map<String, Map<String, Double>> walkM, LocalDate today) {
        Map<String, List<Boarding>> byStop = new HashMap<>();
        for (Run second : toDestination) {
            List<Stop> stops = second.stops();
            Stop end = stops.get(stops.size() - 1);
            for (Stop s : stops.subList(0, stops.size() - 1)) {
                byStop.computeIfAbsent(s.stopId(), k -> new ArrayList<>()).add(new Boarding(second, s, end));
            }
        }
        Map<String, Boardings> boardings = new HashMap<>();
        byStop.forEach((stop, list) -> boardings.put(stop, Boardings.of(list)));

        List<Candidate> result = new ArrayList<>();
        for (Run first : fromOrigin) {
            Stop board = first.stops().get(0);
            Stop bestAlight = null;
            Boarding best = null;
            double bestMeters = 0;
            for (Stop alight : first.stops().subList(1, first.stops().size())) {
                if (destination.contains(alight.stopId())) {
                    break; // de aici e direct
                }
                for (Map.Entry<String, Double> pair : walkM.getOrDefault(alight.stopId(), Map.of()).entrySet()) {
                    Boardings at = boardings.get(pair.getKey());
                    if (at == null) {
                        continue;
                    }
                    double meters = pair.getValue();
                    Boarding b = at.earliestArrivalFrom(
                            alight.arrival().plusSeconds(MIN_TRANSFER_SEC + walkSec(meters)));
                    // aceeași cursă, mai departe: e itinerariul direct, care oricum câștigă
                    if (b == null || b.run().key().equals(first.key())) {
                        continue;
                    }
                    int order = best == null ? -1 : b.end().arrival().compareTo(best.end().arrival());
                    if (best == null || order < 0 || (order == 0 && meters < bestMeters)) {
                        best = b;
                        bestAlight = alight;
                        bestMeters = meters;
                    }
                }
            }
            if (best != null) {
                long walkSec = walkSec(bestMeters);
                long waitSec = Duration.between(bestAlight.arrival(), best.stop().departure()).toSeconds() - walkSec;
                Plan.Transfer transfer = new Plan.Transfer(place(bestAlight), place(best.stop()),
                        (int) Math.round(bestMeters), (int) Math.ceil(walkSec / 60.0), (int) (waitSec / 60));
                Plan.Itinerary it = new Plan.Itinerary(board.departure(), best.end().arrival(),
                        board.departure().toLocalDate().isAfter(today), 1,
                        List.of(leg(first, board, bestAlight), leg(best.run(), best.stop(), best.end())), transfer);
                result.add(new Candidate(it, bestMeters, first.key() + "|" + best.run().key()));
            }
        }
        return result;
    }

    /** Secundele de mers pe jos la 1,2 m/s, rotunjite în sus (D-012, D-064). */
    private static long walkSec(double meters) {
        return (long) Math.ceil(meters / WALK_M_PER_SEC);
    }

    private static Plan.Leg leg(Run run, Stop from, Stop to) {
        return new Plan.Leg(run.line(), run.headsign(), run.colors().background(), run.colors().text(),
                place(from), place(to), from.departure(), to.arrival());
    }

    private static Plan.Place place(Stop s) {
        return new Plan.Place(s.stopId(), s.name());
    }
}
