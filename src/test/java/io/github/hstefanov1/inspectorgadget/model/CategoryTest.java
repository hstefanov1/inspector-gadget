package io.github.hstefanov1.inspectorgadget.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CategoryTest {

    @Test
    void parse_ignoresCaseAndWhitespace() {
        assertEquals(Optional.of(Category.BAD_PRACTICE), Category.parse("  Bad_Practice "));
        assertEquals(Optional.empty(), Category.parse("unknown"));
        assertEquals(Optional.empty(), Category.parse(null));
    }
}
