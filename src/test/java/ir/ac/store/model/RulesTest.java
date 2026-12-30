package ir.ac.store.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RulesTest {
    @Test
    void textValidatesTheTrimmedValue() {
        assertEquals(
                "Book",
                Rules.text("  Book  ", "Name", 100)
        );

        assertThrows(
                DomainException.class,
                () -> Rules.text("\u0000", "Name", 100)
        );

        assertThrows(
                DomainException.class,
                () -> Rules.text("\u0000\u2003\u0000", "Name", 100)
        );
    }
}
