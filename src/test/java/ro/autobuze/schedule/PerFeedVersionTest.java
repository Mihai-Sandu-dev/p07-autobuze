package ro.autobuze.schedule;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** O valoare în memorie pentru o versiune de feed (D-066). */
class PerFeedVersionTest {

    final AtomicInteger loads = new AtomicInteger();
    final PerFeedVersion<String> cache = new PerFeedVersion<>();

    String load(long fv) {
        return "v" + fv + "#" + loads.incrementAndGet();
    }

    @Test
    void theSameVersionLoadsOnce() {
        assertThat(cache.get(1, this::load)).isEqualTo("v1#1");
        assertThat(cache.get(1, this::load)).isEqualTo("v1#1");
        assertThat(loads).hasValue(1);
    }

    @Test
    void anotherVersionReloads() {
        cache.get(1, this::load);
        assertThat(cache.get(2, this::load)).isEqualTo("v2#2");
        assertThat(cache.get(2, this::load)).isEqualTo("v2#2");
        assertThat(loads).hasValue(2);
    }

    @Test
    void afterClearTheSameVersionReloads() {
        cache.get(1, this::load);
        cache.clear();
        assertThat(cache.get(1, this::load)).isEqualTo("v1#2");
    }
}
