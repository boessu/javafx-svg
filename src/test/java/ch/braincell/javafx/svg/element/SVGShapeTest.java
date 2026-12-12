package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.JavaFXTestToolkit;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

@DisplayName("SVG shape rendering properties")
class SVGShapeTest {

    @BeforeAll
    static void initToolkit() {
        JavaFXTestToolkit.init();
    }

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

    @Test
    void parsesStrokeDashOffset() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of(
                "width", "10",
                "height", "10",
                "stroke-dashoffset", "3px"));

        assertEquals(3.0, rectangle.getStrokeDashOffset());
    }

    @Test
    void inlineStyleSetsStrokeDashOffset() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of(
                "width", "10",
                "height", "10",
                "style", "stroke-dashoffset: 4"));
        Scene scene = new Scene(new Group(rectangle));

        scene.getRoot().applyCss();

        assertEquals(4.0, rectangle.getStrokeDashOffset());
    }

    @Test
    void roundedRectangleCopiesSingleRadiusAndUsesSvgRadiusUnits() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of(
                "width", "40",
                "height", "20",
                "rx", "6"));

        assertEquals(12.0, rectangle.getArcWidth());
        assertEquals(12.0, rectangle.getArcHeight());
    }

    @Test
    void roundedRectangleClampsRadiiToHalfItsDimensions() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of(
                "width", "20",
                "height", "10",
                "rx", "30",
                "ry", "30"));

        assertEquals(20.0, rectangle.getArcWidth());
        assertEquals(10.0, rectangle.getArcHeight());
    }

    @Test
    void roundedRectangleUsesRyForBothAxesWhenRxIsMissing() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of(
                "width", "40",
                "height", "20",
                "ry", "4"));

        assertEquals(8.0, rectangle.getArcWidth());
        assertEquals(8.0, rectangle.getArcHeight());
    }

    @Test
    void roundedRectangleUsesBothExplicitRadii() {
        Rectangle rectangle = new SVGRectangle().begin(Map.of(
                "width", "40",
                "height", "20",
                "rx", "3",
                "ry", "4"));

        assertEquals(6.0, rectangle.getArcWidth());
        assertEquals(8.0, rectangle.getArcHeight());
    }
}
