package ch.braincell.javafx.svg.loader;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.LinearGradient;
import javafx.scene.shape.Rectangle;

@DisplayName("SVGLoader security tests")
class SVGLoaderSecurityTest {

    private final SVGParser parser = new SVGParser();

    @Test
    void parsesValidSvg() {
        assertDoesNotThrow(() -> parser.parse("<svg><circle cx='50' cy='50' r='40'/></svg>"));
        Group root = parser.getRoot();
        assertNotNull(root);
    }

    @Test
    void rejectsDoctypeDeclarations() {
        String svg = "<!DOCTYPE svg PUBLIC \"-//W3C//DTD SVG 1.1//EN\" \"http://www.w3.org/Graphics/SVG/1.1/DTD/svg11.dtd\"><svg><circle cx='50' cy='50' r='40'/></svg>";
        assertThrows(RuntimeException.class, () -> parser.parse(svg));
    }

    @Test
    void rejectsEntityDefinitions() {
        String svg = "<!DOCTYPE svg [<!ENTITY xxe \"test\">]><svg><circle cx='50' cy='50' r='40'/></svg>";
        assertThrows(RuntimeException.class, () -> parser.parse(svg));
    }

    @Test
    void parsesShapes() {
        assertDoesNotThrow(() -> parser.parse("<svg><rect x='10' y='10' width='100' height='20'/><circle cx='50' cy='50' r='40'/></svg>"));
        assertFalse(parser.getRoot().getChildren().isEmpty());
    }

    @Test
    @DisplayName("Paint servers are isolated per parse instance (no cross-document contamination)")
    void paintServersDoNotLeakAcrossParses() {
        // First SVG with a linear gradient
        String svg1 = "<svg xmlns='http://www.w3.org/2000/svg'>" +
                "<defs>" +
                "  <linearGradient id='grad1'>" +
                "    <stop offset='0%' stop-color='red'/>" +
                "    <stop offset='100%' stop-color='blue'/>" +
                "  </linearGradient>" +
                "</defs>" +
                "<rect x='10' y='10' width='100' height='100' fill='url(#grad1)'/>" +
                "</svg>";

        // Parse first SVG
        SVGParser parser1 = new SVGParser();
        assertDoesNotThrow(() -> parser1.parse(svg1));
        Group root1 = parser1.getRoot();
        assertNotNull(root1);

        // Paint servers are parse-scoped: they are consumed while parsing and cleared in
        // endDocument(), so isolation must be verified on the rendered output, not on the registry.
        LinearGradient fill1 = assertInstanceOf(LinearGradient.class, findFirstRectangle(root1).getFill(),
                "grad1 should have resolved to a gradient fill during the first parse");
        assertTrue(fill1.getStops().size() >= 2, "grad1 should expose its stops");

        // Second SVG with a different gradient ID
        String svg2 = "<svg xmlns='http://www.w3.org/2000/svg'>" +
                "<defs>" +
                "  <linearGradient id='grad2'>" +
                "    <stop offset='0%' stop-color='green'/>" +
                "    <stop offset='100%' stop-color='yellow'/>" +
                "  </linearGradient>" +
                "</defs>" +
                "<rect x='10' y='10' width='100' height='100' fill='url(#grad2)'/>" +
                "</svg>";

        // Parse second SVG with a FRESH parser instance
        SVGParser parser2 = new SVGParser();
        assertDoesNotThrow(() -> parser2.parse(svg2));
        Group root2 = parser2.getRoot();
        assertNotNull(root2);

        LinearGradient fill2 = assertInstanceOf(LinearGradient.class, findFirstRectangle(root2).getFill(),
                "grad2 should have resolved to a gradient fill during the second parse");

        // The critical assertion: the second document must not inherit the first document's colours.
        assertNotEquals(fill1.getStops().get(0).getColor(), fill2.getStops().get(0).getColor(),
                "grad2 must not reuse grad1's stops (paint servers leaked across parser instances)");

        // The first document's rendered result must stay untouched by the second parse.
        assertEquals(fill1.getStops().get(0).getColor(),
                ((LinearGradient) findFirstRectangle(root1).getFill()).getStops().get(0).getColor(),
                "the first document's gradient must not be mutated by a later parse");
    }

    private static Rectangle findFirstRectangle(Node node) {
        if (node instanceof Rectangle rectangle) {
            return rectangle;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                Rectangle found = findFirstRectangle(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
