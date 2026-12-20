package io.github.hstefanov1.inspectorgadget.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FindingTest {

    private static final String FILE = "src/main/java/Foo.java";
    private static final String MESSAGE = "Possible null dereference.";

    @Test
    void constructor_keepsValidValues() {
        Finding finding = new Finding(FILE, 1, Severity.HIGH, Category.BUG, MESSAGE);

        assertAll(
            () -> assertEquals(FILE, finding.file()),
            () -> assertEquals(1, finding.line()),
            () -> assertEquals(Severity.HIGH, finding.severity()),
            () -> assertEquals(Category.BUG, finding.category()),
            () -> assertEquals(MESSAGE, finding.message())
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void constructor_rejectsBlankFile(String file) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Finding(file, 1, Severity.HIGH, Category.BUG, MESSAGE));

        assertEquals("file must not be blank", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void constructor_rejectsLineBelowOne(int line) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Finding(FILE, line, Severity.HIGH, Category.BUG, MESSAGE));

        assertEquals("line must be greater than 0", ex.getMessage());
    }

    @Test
    void constructor_rejectsMissingSeverity() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Finding(FILE, 1, null, Category.BUG, MESSAGE));

        assertEquals("severity and category are required", ex.getMessage());
    }

    @Test
    void constructor_rejectsMissingCategory() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Finding(FILE, 1, Severity.HIGH, null, MESSAGE));

        assertEquals("severity and category are required", ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void constructor_rejectsBlankMessage(String message) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Finding(FILE, 1, Severity.HIGH, Category.BUG, message));

        assertEquals("message must not be blank", ex.getMessage());
    }
}
