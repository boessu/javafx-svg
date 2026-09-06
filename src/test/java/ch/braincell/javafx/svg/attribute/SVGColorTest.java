package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SVGColor tests")
class SVGColorTest {

    @Test
    void parsesNamedColors() {
        String result = SVGColor.toHexColor.apply("red", null);
        assertNotNull(result);
        assertTrue(result.startsWith("#"));
    }

    @Test
    void parsesHexColors() {
        String result = SVGColor.toHexColor.apply("#ff0000", null);
        assertEquals("#ff0000ff", result.toLowerCase());
    }

    @Test
    void parsesRgbValues() {
        String result = SVGColor.toHexColor.apply("rgb(255, 0, 0)", null);
        assertEquals("#ff0000ff", result.toLowerCase());
    }

    @Test
    void clampsRgbValues() {
        // r=256 -> 255 (ff), g=-10 -> 0 (00), b=300 -> 255 (ff)
        String result = SVGColor.toHexColor.apply("rgb(256, -10, 300)", null);
        assertNotNull(result);
        assertEquals("#ff00ffff", result.toLowerCase());
    }

    @Test
    void handlesNoneColor() {
        assertEquals("transparent", SVGColor.toHexColor.apply("none", null));
    }

    @Test
    void preservesUrlReferences() {
        assertEquals("url(#grad)", SVGColor.toHexColor.apply("url(#grad)", null));
    }

    @Test
    void parsesPercentageOpacity() {
        String result = SVGColor.toHexColor.apply("red", "50%");
        assertNotNull(result);
        assertTrue(result.length() >= 9);
    }
}
