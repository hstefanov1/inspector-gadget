package io.github.hstefanov1.inspectorgadget.model;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

final class IdLookup {

    private IdLookup() {
    }

    static <T> Map<String, T> of(String label, Collection<T> items, Function<T, String> idOf) {
        Map<String, T> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (T item : items) {
            String id = idOf.apply(item);
            T existing = map.putIfAbsent(id, item);
            if (existing != null) {
                throw new IllegalStateException("Duplicate %s id '%s' in %s and %s"
                    .formatted(label, id, item, existing));
            }
        }

        return Collections.unmodifiableMap(map);
    }
}
