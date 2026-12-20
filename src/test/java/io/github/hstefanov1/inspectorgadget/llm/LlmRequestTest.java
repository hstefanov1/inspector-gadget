package io.github.hstefanov1.inspectorgadget.llm;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class LlmRequestTest {

    private static final String FILE = "src/main/java/Foo.java";
    private static final String DIFF = "12 + String name = null;";
    private static final String TITLE = "Add name handling";
    private static final String DESCRIPTION = "Handles the user name.";

    @Test
    void constructor_keepsValidValues() {
        LlmRequest request = new LlmRequest(FILE, DIFF, TITLE, DESCRIPTION);

        assertAll(
            () -> assertEquals(FILE, request.filePath()),
            () -> assertEquals(DIFF, request.annotatedDiff()),
            () -> assertEquals(TITLE, request.mergeRequestTitle()),
            () -> assertEquals(DESCRIPTION, request.mergeRequestDescription())
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void constructor_rejectsBlankFilePath(String filePath) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new LlmRequest(filePath, DIFF, TITLE, DESCRIPTION));

        assertEquals("filePath must not be blank", ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void constructor_rejectsBlankAnnotatedDiff(String annotatedDiff) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new LlmRequest(FILE, annotatedDiff, TITLE, DESCRIPTION));

        assertEquals("annotatedDiff must not be blank", ex.getMessage());
    }

    @Test
    void constructor_replacesMissingTitleAndDescriptionWithEmptyText() {
        LlmRequest request = new LlmRequest(FILE, DIFF, null, null);

        assertAll(
            () -> assertEquals("", request.mergeRequestTitle()),
            () -> assertEquals("", request.mergeRequestDescription())
        );
    }

    @Test
    void constructor_acceptsEmptyTitleAndDescription() {
        LlmRequest request = new LlmRequest(FILE, DIFF, "", "");

        assertAll(
            () -> assertEquals("", request.mergeRequestTitle()),
            () -> assertEquals("", request.mergeRequestDescription())
        );
    }
}
