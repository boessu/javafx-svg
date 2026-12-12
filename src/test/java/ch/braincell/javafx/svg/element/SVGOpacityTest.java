package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.JavaFXTestToolkit;
import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

/**
 * {@code opacity} fades an element as a whole, while {@code fill-opacity} and
 * {@code stroke-opacity} act on one paint each.
 */
@DisplayName("opacity properties")
class SVGOpacityTest {

	private static final double TOLERANCE = 1e-6;

	@BeforeAll
	static void initToolkit() {
		JavaFXTestToolkit.init();
	}

	private final SVGParser parser = new SVGParser();

	@Test
	@DisplayName("opacity fades a shape")
	void opacityFadesAShape() {
		assertEquals(0.5, nodeOf("<rect width='10' height='10' opacity='0.5'/>").getOpacity(), TOLERANCE);
	}

	@Test
	@DisplayName("opacity fades a group")
	void opacityFadesAGroup() {
		assertEquals(0.5, nodeOf("<g opacity='0.5'><rect width='10' height='10'/></g>").getOpacity(), TOLERANCE);
	}

	@Test
	@DisplayName("opacity fades a text element")
	void opacityFadesText() {
		assertEquals(0.5, nodeOf("<text x='1' y='2' opacity='0.5'>Hi</text>").getOpacity(), TOLERANCE);
	}

	@Test
	@DisplayName("a group composites its content rather than passing opacity on")
	void opacityIsNotInherited() {
		Group group = (Group) nodeOf("<g opacity='0.5'><rect width='10' height='10'/></g>");

		assertEquals(1.0, group.getChildren().get(0).getOpacity(), TOLERANCE);
	}

	@Test
	@DisplayName("visibility hidden applies to a shape")
	void visibilityHidesShape() {
		assertEquals(false, nodeOf("<rect width='10' height='10' visibility='hidden'/>").isVisible());
	}

	@Test
	@DisplayName("visibility is inherited and a child can restore visibility")
	void visibilityCanBeOverriddenByChild() {
		Group group = (Group) nodeOf("<g visibility='hidden'>"
				+ "<rect width='10' height='10'/>"
				+ "<rect width='5' height='5' visibility='visible'/>"
				+ "</g>");

		assertEquals(true, group.isVisible());
		assertEquals(false, group.getChildren().get(0).isVisible());
		assertEquals(true, group.getChildren().get(1).isVisible());
	}

	@Test
	@DisplayName("inline visibility is inherited and can override a presentation attribute")
	void inlineVisibilityOverridesPresentationAttribute() {
		Group group = (Group) nodeOf("<g style='visibility:hidden'>"
				+ "<rect width='10' height='10'/>"
				+ "<rect width='5' height='5' visibility='hidden' style='visibility:visible'/>"
				+ "</g>");

		assertEquals(false, group.getChildren().get(0).isVisible());
		assertEquals(true, group.getChildren().get(1).isVisible());
	}

	@Test
	@DisplayName("fill-opacity fades the fill and leaves the stroke alone")
	void fillOpacityFadesOnlyTheFill() {
		Shape shape = (Shape) nodeOf("<rect width='10' height='10' fill='red' stroke='blue' fill-opacity='0.5'/>");

		assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), TOLERANCE);
		assertEquals(1.0, ((Color) shape.getStroke()).getOpacity(), TOLERANCE);
		assertEquals(1.0, shape.getOpacity(), TOLERANCE);
	}

	@Test
	@DisplayName("stroke-opacity fades the stroke and leaves the fill alone")
	void strokeOpacityFadesOnlyTheStroke() {
		Shape shape = (Shape) nodeOf("<rect width='10' height='10' fill='red' stroke='blue' stroke-opacity='0.5'/>");

		assertEquals(1.0, ((Color) shape.getFill()).getOpacity(), TOLERANCE);
		assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), TOLERANCE);
		assertEquals(1.0, shape.getOpacity(), TOLERANCE);
	}

	@Test
	@DisplayName("fill-opacity multiplies the alpha the colour already has")
	void fillOpacityMultipliesTheAlpha() {
		Shape shape = (Shape) nodeOf("<rect width='10' height='10' fill='rgba(255,0,0,0.5)' fill-opacity='0.5'/>");

		assertEquals(0.25, ((Color) shape.getFill()).getOpacity(), 1e-2);
	}

	@Test
	@DisplayName("fill-opacity in a style keeps the colour the element already has")
	void fillOpacityInAStyleKeepsTheColour() {
		Shape shape = (Shape) styledNodeOf("<rect width='10' height='10' fill='red' style='fill-opacity:0.5'/>");

		assertEquals(Color.RED.getRed(), ((Color) shape.getFill()).getRed(), TOLERANCE);
		assertEquals(0.0, ((Color) shape.getFill()).getBlue(), TOLERANCE);
		assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 1e-2);
	}

	@Test
	@DisplayName("stroke-opacity in a style keeps the colour the element already has")
	void strokeOpacityInAStyleKeepsTheColour() {
		Shape shape = (Shape) styledNodeOf("<rect width='10' height='10' stroke='blue' style='stroke-opacity:0.5'/>");

		assertEquals(Color.BLUE.getBlue(), ((Color) shape.getStroke()).getBlue(), TOLERANCE);
		assertEquals(0.0, ((Color) shape.getStroke()).getRed(), TOLERANCE);
		assertEquals(0.5, ((Color) shape.getStroke()).getOpacity(), 1e-2);
	}

	@Test
	@DisplayName("fill-opacity in a style inherits the colour of the enclosing group")
	void fillOpacityInAStyleKeepsTheInheritedColour() {
		Group group = (Group) styledNodeOf("<g fill='red'><rect width='10' height='10' style='fill-opacity:0.5'/></g>");
		Shape shape = (Shape) group.getChildren().get(0);

		assertEquals(Color.RED.getRed(), ((Color) shape.getFill()).getRed(), TOLERANCE);
		assertEquals(0.0, ((Color) shape.getFill()).getBlue(), TOLERANCE);
	}

	@Test
	@DisplayName("a style declaration outranks the presentation attribute")
	void styleBeatsThePresentationAttribute() {
		Node node = styledNodeOf("<rect width='10' height='10' opacity='0.5' style='opacity:0.3'/>");

		assertEquals(0.3, node.getOpacity(), TOLERANCE);
	}

	@Test
	@DisplayName("a style declaration outranks the presentation attribute for fill-opacity too")
	void styleBeatsThePresentationAttributeForTheFill() {
		Shape shape = (Shape) styledNodeOf(
				"<rect width='10' height='10' fill='red' fill-opacity='0.25' style='fill-opacity:0.5'/>");

		assertEquals(0.5, ((Color) shape.getFill()).getOpacity(), 1e-2);
	}

	private Node nodeOf(String body) {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg' width='50' height='50'>" + body + "</svg>");
		Group svg = (Group) parser.getRoot().getChildren().get(0);
		return svg.getChildrenUnmodifiable().get(0);
	}

	/** A style only reaches the properties once JavaFX has run a CSS pass over it. */
	private Node styledNodeOf(String body) {
		Node node = nodeOf(body);
		Group root = parser.getRoot();
		root.getChildren().clear();
		Group holder = new Group(node.getParent() == null ? node : node.getParent());
		new Scene(holder);
		holder.applyCss();
		return node;
	}
}
