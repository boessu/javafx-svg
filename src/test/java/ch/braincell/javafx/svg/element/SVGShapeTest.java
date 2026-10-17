package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

@DisplayName("SVG shape paint defaults")
class SVGShapeTest {

    @Test
    void strokeOnlyShapeDefaultsFillToBlack() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of("width", "10", "height", "10", "stroke", "black"));

        assertEquals(Color.BLACK, rectangle.getFill());
        assertEquals(Color.BLACK, rectangle.getStroke());
    }

    @Test
    void parsesUnitBearingStrokeDashArray() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of(
                "width", "10",
                "height", "10",
                "stroke-dasharray", "5px 2px"));

        assertEquals(List.of(5.0, 2.0), rectangle.getStrokeDashArray());
    }
}
