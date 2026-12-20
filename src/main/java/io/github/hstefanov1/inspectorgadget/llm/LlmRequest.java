package io.github.hstefanov1.inspectorgadget.llm;

/**
 * Everything the model needs to review one file.
 *
 * @param filePath                path of the file inside the repository
 * @param annotatedDiff           the file's diff with line numbers, in the format described in the
 *                                system prompt: every line starts with its new-file line number
 *                                (blank for removed lines) and a marker ({@code +} added, {@code -}
 *                                removed, space for unchanged context). Building this text is the
 *                                job of the caller.
 * @param mergeRequestTitle       title of the merge request, used as context (can be empty)
 * @param mergeRequestDescription description of the merge request, used as context (can be empty)
 */
public record LlmRequest(
    String filePath,
    String annotatedDiff,
    String mergeRequestTitle,
    String mergeRequestDescription) {

    public LlmRequest {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("filePath must not be blank");
        }
        if (annotatedDiff == null || annotatedDiff.isBlank()) {
            throw new IllegalArgumentException("annotatedDiff must not be blank");
        }
        mergeRequestTitle = mergeRequestTitle == null ? "" : mergeRequestTitle;
        mergeRequestDescription = mergeRequestDescription == null ? "" : mergeRequestDescription;
    }
}
