package io.github.hstefanov1.inspectorgadget.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IdLookupTest {

    @Test
    void of_throwsOnDuplicateId() {
        List<Color> items = List.of(Color.values());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
            () -> IdLookup.of("color", items, Color::getId));

        assertEquals("Duplicate color id 'green' in GREEN and RED", ex.getMessage());
    }

    @Test
    void of_throwsOnIdsDifferingOnlyByCase() {
        List<String> items = List.of("red", "RED");
        Function<String, String> idOf = Function.identity();

        IllegalStateException ex = assertThrows(IllegalStateException.class,
            () -> IdLookup.of("color", items, idOf));

        assertEquals("Duplicate color id 'RED' in RED and red", ex.getMessage());
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void of_returnsUnmodifiableMapForUniqueIds() {
        Map<String, String> map = IdLookup.of("category", List.of("a", "b"), Function.identity());

        assertEquals("a", map.get("A"));
        assertThrows(UnsupportedOperationException.class, () -> map.put("c", "c"));
    }

    private enum Color {

        RED("green"),
        GREEN("green"),
        BLACK("red"); // intentionally duplicated

        private final String id;

        Color(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }
}
