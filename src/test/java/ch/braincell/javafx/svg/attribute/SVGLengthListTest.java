package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class SVGLengthListTest {

    @Test
    void parsesWhitespaceAndCommaSeparatedLengths() {
        assertEquals(List.of(20.0, 1.0), SVGLengthList.toDoubleList.apply("20 1"));
        assertEquals(List.of(20.0, 1.0), SVGLengthList.toDoubleList.apply("20,1"));
    }

    @Test
    void convertsUnitsPerListItem() {
        assertEquals(List.of(96.0, 37.795), SVGLengthList.toDoubleList.apply("1in 1cm"));
    }

    @Test
    void handlesEmptyAndInvalidInput() {
        assertTrue(SVGLengthList.toDoubleList.apply(null).isEmpty());
        assertTrue(SVGLengthList.toDoubleList.apply(" ").isEmpty());
        assertEquals(List.of(20.0), SVGLengthList.toDoubleList.apply("20 invalid"));
    }
}
