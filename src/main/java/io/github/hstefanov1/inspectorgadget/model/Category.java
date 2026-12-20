package io.github.hstefanov1.inspectorgadget.model;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The kind of problem a finding describes.
 * <p>
 * The ids are the values the model uses in its JSON output.
 */
public enum Category {

    BUG("bug"),
    MEMORY("memory"),
    SECURITY("security"),
    BAD_PRACTICE("bad_practice"),
    PERFORMANCE("performance"),
    IMPROVEMENT("improvement");

    /**
     * Case-insensitive lookup by id.
     */
    private static final Map<String, Category> LOOKUP =
        IdLookup.of("category", List.of(values()), Category::id);

    private final String id;

    Category(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /**
     * Parses an id given by the model, ignoring case and surrounding whitespace.
     */
    public static Optional<Category> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String wanted = value.strip();
        return Optional.ofNullable(LOOKUP.get(wanted));
    }
}
