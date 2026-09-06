package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SVGDoubleList tests")
class SVGDoubleListTest {

    @Test
    void parsesCommaSeparatedValues() {
        Collection<Double> values = SVGDoubleList.toDoubleList.apply("1.0,2.0,3.0");
        assertEquals(3, values.size());
    }

    @Test
    void parsesSpaceSeparatedValues() {
        Collection<Double> values = SVGDoubleList.toDoubleList.apply("1.0 2.0 3.0");
        assertEquals(3, values.size());
    }

    @Test
    void skipsInvalidNumbers() {
        Collection<Double> values = SVGDoubleList.toDoubleList.apply("1.0,abc,2.0,xyz,3.0");
        assertEquals(3, values.size());
    }

    @Test
    void returnsEmptyForNullInput() {
        assertTrue(SVGDoubleList.toDoubleList.apply(null).isEmpty());
    }

    @Test
    void returnsEmptyForBlankInput() {
        assertTrue(SVGDoubleList.toDoubleList.apply("   ").isEmpty());
    }
}
