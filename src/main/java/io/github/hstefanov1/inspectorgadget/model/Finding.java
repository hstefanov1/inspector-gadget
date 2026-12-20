package io.github.hstefanov1.inspectorgadget.model;

/**
 * One review comment about one line of a file.
 *
 * @param file     path of the reviewed file (taken from the request, not from the model)
 * @param line     line number in the new version of the file
 * @param severity how serious the problem is
 * @param category what kind of problem it is
 * @param message  the comment, in English
 */
public record Finding(String file, int line, Severity severity, Category category, String message) {

    public Finding {
        if (file == null || file.isBlank()) {
            throw new IllegalArgumentException("file must not be blank");
        }
        if (line < 1) {
            throw new IllegalArgumentException("line must be greater than 0");
        }
        if (severity == null || category == null) {
            throw new IllegalArgumentException("severity and category are required");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
    }
}
