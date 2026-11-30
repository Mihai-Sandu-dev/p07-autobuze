package ro.autobuze.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Pagina de linie (DS-autobuze-linie, D-075): linia, culorile etichetei și, pentru fiecare sens (linie +
 * capăt, D-051), stațiile și shape-ul traseului celui mai des, plus orarul din prima stație pe trei zile.
 */
public record LinePage(String line, String longName, LineColors colors, List<Direction> directions) {

    /** Un sens: capătul, stațiile traseului principal, shape-ul ([lat, lon]) și orarul. */
    public record Direction(String headsign, List<Stop> stops, List<double[]> shape, Timetable timetable,
            boolean hasOtherRoute) {
    }

    public record Stop(String stopId, String name, double lat, double lon) {
    }

    /** Orarul pe rânduri de oră (ca pe orarele din stații): o coloană pe fiecare zi. */
    public record Timetable(List<Day> days, List<Hour> hours) {

        /** Tab-urile de pe mobil (D-075), în ordinea coloanelor: {@code ?zi=lucratoare|sambata|duminica}. */
        public static final List<String> SLUGS = List.of("lucratoare", "sambata", "duminica");

        /** Coloana unui {@code ?zi=…}; -1 pentru o valoare lipsă sau necunoscută. */
        public static int tabOf(String slug) {
            return slug == null ? -1 : SLUGS.indexOf(slug);
        }

        /** Dacă ziua {@code index} nu are nicio cursă („Nu circulă”). */
        public boolean emptyDay(int index) {
            return hours.stream().allMatch(h -> h.perDay().get(index).isEmpty());
        }

        /** Coloana a cărei dată e {@code today}, sau -1 (de ex. azi e o sărbătoare). */
        public int todayIndex(LocalDate today) {
            for (int i = 0; i < days.size(); i++) {
                if (days.get(i).date().equals(today)) {
                    return i;
                }
            }
            return -1;
        }

        /** Tab-ul implicit (D-075): coloana de azi; altfel cea cu data cea mai apropiată. */
        public int defaultTab(LocalDate today) {
            int index = todayIndex(today);
            if (index >= 0) {
                return index;
            }
            int nearest = 0;
            for (int i = 1; i < days.size(); i++) {
                if (days.get(i).date().isBefore(days.get(nearest).date())) {
                    nearest = i;
                }
            }
            return nearest;
        }

        /** Rândul orei curente, doar când una dintre coloane e azi (D-075). */
        public boolean isCurrentHour(Hour hour, LocalDateTime now) {
            return todayIndex(now.toLocalDate()) >= 0 && hour.hour() == now.getHour();
        }

        /**
         * Minutul {@code minute} din coloana {@code day} a rândului {@code hour} e următoarea plecare: prima din coloana
         * de azi de la {@code now} încolo, inclusiv după miezul nopții („00”, ora 24 a zilei de serviciu).
         */
        public boolean isNext(Hour hour, int day, int minute, LocalDateTime now) {
            if (day != todayIndex(now.toLocalDate())) {
                return false;
            }
            int from = now.getHour() * 60 + now.getMinute();
            for (Hour h : hours) {
                List<Minute> minutes = h.perDay().get(day);
                for (int i = 0; i < minutes.size(); i++) {
                    if (h.hour() * 60 + Integer.parseInt(minutes.get(i).minute()) >= from) {
                        return h == hour && i == minute;
                    }
                }
            }
            return false;
        }
    }

    /** O coloană: „Lucrătoare”, „Sâmbătă” sau „Duminică”, cu data din care vine orarul. */
    public record Day(String label, LocalDate date, boolean withWeekday) {

        private static final DateTimeFormatter WEEKDAY = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.of("ro"));
        private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM", Locale.of("ro"));

        /** „miercuri, 25 noiembrie” pentru zilele lucrătoare; „28 noiembrie” pentru sâmbătă și duminică. */
        public String dateText() {
            return date.format(withWeekday ? WEEKDAY : DATE);
        }
    }

    /**
     * Un rând de oră („05”, … „23”, apoi „00” după miezul nopții) cu minutele fiecărei zile; {@code hour} e ora zilei de
     * serviciu (24 pentru „00”).
     */
    public record Hour(int hour, String label, List<List<Minute>> perDay) {
    }

    /** Un minut de plecare; {@code otherRoute}: cursa merge pe alt traseu decât cel din listă. */
    public record Minute(String minute, boolean otherRoute) {
    }
}
