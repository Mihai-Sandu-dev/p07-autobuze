package ro.autobuze;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Seed-ul de teren (D-025, D-067): fiecare observație din {@code field/observations.csv} e un raport de
 * abatere cu sursa „teren”, legat de feed prin {@code field/corespondenta.csv} (D-021). Fișierele se citesc din
 * repo, deci testul pică dacă migrarea V5 nu mai corespunde lor. Alte teste golesc {@code deviation_reports}
 * (direct sau prin {@code truncate users ... cascade}), așa că testul rulează din nou SQL-ul migrării V5 înainte.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class FieldSeedIT {

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void runTheSeedMigrationAgain() throws IOException {
        jdbc.update("delete from deviation_reports where source = 'teren'");
        jdbc.execute(Files.readString(Path.of("src/main/resources/db/migration/V5__field_seed.sql"), StandardCharsets.UTF_8));
    }

    /** Un CSV simplu, fără ghilimele (cele două fișiere nu au virgule în valori). */
    static List<Map<String, String>> csv(String path) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
        String[] header = lines.get(0).split(",", -1);
        List<Map<String, String>> rows = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] cells = line.split(",", -1);
            Map<String, String> row = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                row.put(header[i], cells[i]);
            }
            rows.add(row);
        }
        return rows;
    }

    static int sec(String hhmm) {
        String[] p = hhmm.split(":");
        return Integer.parseInt(p[0]) * 3600 + Integer.parseInt(p[1]) * 60;
    }

    @Test
    void everyFieldObservationIsAFieldReport() throws IOException {
        Map<String, Map<String, String>> mapping = new HashMap<>();
        for (Map<String, String> m : csv("field/corespondenta.csv")) {
            mapping.put(m.get("statie") + "|" + m.get("linie") + "|" + m.get("sens"), m);
        }
        List<Map<String, String>> observations = csv("field/observations.csv");
        assertThat(observations).hasSize(20);

        for (Map<String, String> o : observations) {
            Map<String, String> m = mapping.get(o.get("statie") + "|" + o.get("linie") + "|" + o.get("sens"));
            assertThat(m).as("corespondența pentru %s", o).isNotNull();
            Integer count = jdbc.queryForObject("""
                    select count(*) from deviation_reports
                    where source = 'teren' and user_id is null and route_short_name = ? and stop_key = ?
                      and direction_id = ? and service_date = ?::date and feed_time_sec = ? and actual_time_sec = ?
                      and deviation_min = ?""", Integer.class,
                    o.get("linie"), m.get("stop_id"), Integer.parseInt(m.get("direction_id")), o.get("data"),
                    sec(o.get("ora_feed")), sec(o.get("ora_reala")), Integer.parseInt(o.get("abatere_min")));
            assertThat(count).as("raportul de teren pentru %s", o).isEqualTo(1);
        }
        assertThat(jdbc.queryForObject("select count(*) from deviation_reports where source = 'teren'"
                + " and service_date between date '2026-11-17' and date '2026-11-18'", Integer.class)).isEqualTo(20);
    }
}
