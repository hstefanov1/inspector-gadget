package io.github.hstefanov1.inspectorgadget.model;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * How serious a finding is. Declared from most to least severe, so the natural order sorts the
 * most severe first.
 * <p>
 * The ids are the values the model uses in its JSON output.
 */
public enum Severity {

    HIGH("high"),
    MEDIUM("medium"),
    LOW("low");

    /**
     * Case-insensitive lookup by id.
     */
    private static final Map<String, Severity> LOOKUP =
        IdLookup.of("severity", List.of(values()), Severity::id);

    private final String id;

    Severity(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /**
     * Parses an id given by the model, ignoring case and surrounding whitespace.
     */
    public static Optional<Severity> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String wanted = value.strip();
        return Optional.ofNullable(LOOKUP.get(wanted));
    }
}
