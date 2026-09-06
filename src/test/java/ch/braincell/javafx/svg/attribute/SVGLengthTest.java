package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SVGLength tests")
class SVGLengthTest {

    @Test
    void parsesPlainPixels() {
        assertEquals(20.0, SVGLength.toDouble.apply("20"));
    }

    @Test
    void parsesPxUnits() {
        assertEquals(14.0, SVGLength.toDouble.apply("14px"));
    }

    @Test
    void convertsInchesToPixels() {
        assertEquals(96.0, SVGLength.toDouble.apply("1in"));
    }

    @Test
    void convertsCentimetersToPixels() {
        assertEquals(37.795, SVGLength.toDouble.apply("1cm"), 0.001);
    }

    @Test
    void convertsMillimetersToPixels() {
        assertEquals(3.7795, SVGLength.toDouble.apply("1mm"), 0.0001);
    }

    @Test
    void convertsPointsToPixels() {
        assertEquals(1.3333, SVGLength.toDouble.apply("1pt"), 0.0001);
    }

    @Test
    void convertsPicasToPixels() {
        assertEquals(16.0, SVGLength.toDouble.apply("1pc"));
    }

    @Test
    void rejectsNullInput() {
        assertNull(SVGLength.toDouble.apply(null));
    }

    @Test
    void rejectsBlankInput() {
        assertNull(SVGLength.toDouble.apply("   "));
    }

    @Test
    void fallsBackToZeroForMalformedInput() {
        assertEquals(0.0, SVGLength.toDouble.apply("abc"));
    }

    @Test
    @DisplayName("a one-character unit does not swallow a digit")
    void keepsAllDigitsBeforeASingleCharacterUnit() {
        assertEquals(100.0, SVGLength.toDouble.apply("100%"));
        assertEquals(5.0, SVGLength.toDouble.apply("5%"));
        assertEquals(10.5, SVGLength.toDouble.apply("10.5%"));
    }

    @Test
    @DisplayName("font-relative units are read as their bare number")
    void readsFontRelativeUnits() {
        assertEquals(10.0, SVGLength.toDouble.apply("10em"));
        assertEquals(10.0, SVGLength.toDouble.apply("10ex"));
    }

    @Test
    @DisplayName("scientific notation survives")
    void parsesScientificNotation() {
        assertEquals(100.0, SVGLength.toDouble.apply("1e2"));
    }

    @Test
    @DisplayName("negative and leading-dot values parse")
    void parsesSignsAndLeadingDots() {
        assertEquals(-10.0, SVGLength.toDouble.apply("-10"));
        assertEquals(-0.5, SVGLength.toDouble.apply("-.5em"));
    }

    @Test
    @DisplayName("percentages are recognisable as such")
    void detectsPercentages() {
        assertTrue(SVGLength.isPercentage("100%"));
        assertTrue(SVGLength.isPercentage(" 50% "));
        assertFalse(SVGLength.isPercentage("100"));
        assertFalse(SVGLength.isPercentage(null));
    }
}
