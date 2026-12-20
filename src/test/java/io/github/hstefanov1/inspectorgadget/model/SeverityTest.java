package io.github.hstefanov1.inspectorgadget.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SeverityTest {

    @Test
    void parse_ignoresCaseAndWhitespace() {
        assertEquals(Optional.of(Severity.HIGH), Severity.parse("  HiGh "));
        assertEquals(Optional.empty(), Severity.parse("unknown"));
        assertEquals(Optional.empty(), Severity.parse(null));
    }
}
