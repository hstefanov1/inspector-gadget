package io.github.hstefanov1.inspectorgadget.llm;

import io.github.hstefanov1.inspectorgadget.model.FailureKind;
import io.github.hstefanov1.inspectorgadget.model.Finding;

import java.util.List;

/**
 * The outcome of one review call: findings, or a typed failure.
 */
public sealed interface LlmResult {

    /**
     * The file was reviewed.
     * <p>
     * An empty list means the model found nothing worth reporting.
     */
    record Success(List<Finding> findings) implements LlmResult {
        public Success {
            findings = List.copyOf(findings);
        }
    }

    /**
     * The file was <b>not</b> reviewed.
     */
    record Failure(FailureKind kind, String message) implements LlmResult {
    }
}
