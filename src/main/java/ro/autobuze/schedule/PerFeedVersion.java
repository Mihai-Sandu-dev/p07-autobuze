package ro.autobuze.schedule;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongFunction;

/**
 * O valoare în memorie pentru o singură versiune de feed (D-066): pentru altă versiune se reîncarcă,
 * iar {@link #clear()} (la fiecare import reușit) o golește. Fără framework de cache: câteva valori mici.
 */
public final class PerFeedVersion<T> {

    private record Entry<T>(long feedVersionId, T value) {
    }

    private final AtomicReference<Entry<T>> entry = new AtomicReference<>();

    /** Valoarea pentru {@code feedVersionId}; o încarcă cu {@code loader} dacă nu e deja în memorie. */
    public T get(long feedVersionId, LongFunction<T> loader) {
        Entry<T> current = entry.get();
        if (current != null && current.feedVersionId() == feedVersionId) {
            return current.value();
        }
        T value = loader.apply(feedVersionId);
        entry.set(new Entry<>(feedVersionId, value));
        return value;
    }

    public void clear() {
        entry.set(null);
    }
}
