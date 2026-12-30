package com.project.eventmanagement.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvTest {

    @Test
    void quotesAndEscapesValues() {
        assertEquals("\"say \"\"hi\"\"\"", Csv.cell("say \"hi\""));
    }

    @Test
    void neutralisesFormulas() {
        assertEquals("\"'=SUM(A1)\"", Csv.cell("=SUM(A1)"));
    }

    @Test
    void nullBecomesEmpty() {
        assertEquals("\"\"", Csv.cell(null));
    }

    @Test
    void rowEndsWithNewline() {
        assertEquals("\"a\",\"b\"\n", Csv.row("a", "b"));
    }
}
