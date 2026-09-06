package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SVGDouble tests")
class SVGDoubleTest {

    @Test
    void parsesValidDouble() {
        assertEquals(42.5, SVGDouble.toDouble.apply("42.5"));
    }

    @Test
    void parsesInteger() {
        assertEquals(100.0, SVGDouble.toDouble.apply("100"));
    }

    @Test
    void trimsWhitespace() {
        assertEquals(3.14, SVGDouble.toDouble.apply("  3.14  "));
    }

    @Test
    void returnsNullForNullInput() {
        assertNull(SVGDouble.toDouble.apply(null));
    }

    @Test
    void returnsNullForEmptyInput() {
        assertNull(SVGDouble.toDouble.apply(""));
    }

    @Test
    void returnsNullForInvalidInput() {
        assertNull(SVGDouble.toDouble.apply("not-a-number"));
    }
}
