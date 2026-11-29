package ro.autobuze.schedule;

import java.time.LocalDateTime;

/**
 * Planificatorul (D-002, D-012, D-013, D-033, D-063, D-064).
 */
@org.springframework.stereotype.Service
public class TripPlanner {

    /** O cerere greșită: câmpul ({@code de}, {@code la} sau {@code data}) și mesajul (D-065). */
    public static class PlanException extends RuntimeException {
        private final String field;

        public PlanException(String field, String message) {
            super(message);
            this.field = field;
        }

        public String field() {
            return field;
        }
    }

    public Plan plan(String fromStopId, String toStopId, LocalDateTime at) {
        throw new UnsupportedOperationException("încă nu");
    }
}
