package ro.autobuze.schedule;

import java.util.function.LongFunction;

/** O valoare în memorie pentru o versiune de feed (D-066). */
public final class PerFeedVersion<T> {

    public T get(long feedVersionId, LongFunction<T> loader) {
        throw new UnsupportedOperationException("încă nu");
    }

    public void clear() {
        throw new UnsupportedOperationException("încă nu");
    }
}
