package ro.autobuze.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import ro.autobuze.schedule.StationBoard.Entry;
import ro.autobuze.schedule.StationBoard.Group;

/** Cea mai apropiată plecare dintre toate grupurile unei favorite, pentru rândul strâns de pe „Acasă” (D-062). */
class HomeStationTest {

    static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 25, 22, 0);

    static Group group(String line, LocalDateTime at) {
        boolean tomorrow = !at.toLocalDate().equals(NOW.toLocalDate());
        return new Group(line, "Capăt " + line, "000000", "FFFFFF",
                List.of(new Entry(at.toLocalTime().toString(), at, tomorrow, (int) java.time.Duration.between(NOW, at).toMinutes())));
    }

    static MapController.HomeStation station(List<Group> groups) {
        return new MapController.HomeStation("S", "Stația", false, null, groups);
    }

    @Test
    void theNearestIsTheEarliestFirstDepartureOfAnyGroup() {
        Group later = group("11", NOW.plusMinutes(25));
        Group sooner = group("5", NOW.plusMinutes(4));
        Group tomorrow = group("19", NOW.plusHours(9));
        assertThat(station(List.of(later, tomorrow, sooner)).nearest()).isSameAs(sooner);
    }

    @Test
    void withoutGroupsThereIsNoNearest() {
        assertThat(station(List.of()).nearest()).isNull();
    }
}
