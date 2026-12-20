package io.github.hstefanov1.inspectorgadget.llm;

import io.github.hstefanov1.inspectorgadget.model.Category;
import io.github.hstefanov1.inspectorgadget.model.FailureKind;
import io.github.hstefanov1.inspectorgadget.model.Finding;
import io.github.hstefanov1.inspectorgadget.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LlmResultTest {

    private static final Finding FINDING = new Finding(
        "src/main/java/Foo.java",
        12,
        Severity.HIGH,
        Category.BUG,
        "Possible null dereference.");

    @Test
    void success_keepsFindings() {
        LlmResult.Success success = new LlmResult.Success(List.of(FINDING));

        assertEquals(List.of(FINDING), success.findings());
    }

    @Test
    void success_acceptsEmptyList() {
        LlmResult.Success success = new LlmResult.Success(List.of());

        assertTrue(success.findings().isEmpty());
    }

    @Test
    void success_isNotAffectedByChangesToTheSourceList() {
        List<Finding> source = new ArrayList<>(List.of(FINDING));
        LlmResult.Success success = new LlmResult.Success(source);

        source.clear();

        assertEquals(List.of(FINDING), success.findings());
    }

    @Test
    void success_returnsUnmodifiableList() {
        LlmResult.Success success = new LlmResult.Success(List.of(FINDING));
        List<Finding> findings = success.findings();

        assertThrows(UnsupportedOperationException.class, () -> findings.add(FINDING));
    }

    @Test
    void success_rejectsNullList() {
        assertThrows(NullPointerException.class, () -> new LlmResult.Success(null));
    }

    @Test
    void success_rejectsNullFinding() {
        List<Finding> findings = Arrays.asList(FINDING, null);

        assertThrows(NullPointerException.class, () -> new LlmResult.Success(findings));
    }

    @Test
    void failure_keepsKindAndMessage() {
        LlmResult.Failure failure = new LlmResult.Failure(FailureKind.TRANSIENT, "Request timed out");

        assertAll(
            () -> assertEquals(FailureKind.TRANSIENT, failure.kind()),
            () -> assertEquals("Request timed out", failure.message())
        );
    }
}
