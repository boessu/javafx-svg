package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

@DisplayName("currentColor keyword")
class CurrentColorTest {

	@Test
	@DisplayName("resolves against the color attribute on the same element")
	void resolvesAgainstLocalColor() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='10' height='10' color='red' fill='currentColor'/>"
				+ "</svg>";

		assertEquals(Color.RED, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("inherits the color property from an ancestor group")
	void inheritsColorFromAncestor() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<g color='red'>"
				+ "  <rect x='0' y='0' width='10' height='10' fill='currentColor'/>"
				+ "</g>"
				+ "</svg>";

		assertEquals(Color.RED, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("falls back to black when no color property is in scope")
	void defaultsToBlack() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='10' height='10' fill='currentColor'/>"
				+ "</svg>";

		assertEquals(Color.BLACK, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("applies to stroke as well as fill")
	void appliesToStroke() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='10' height='10' color='blue' fill='none' stroke='currentColor'/>"
				+ "</svg>";

		assertEquals(Color.BLUE, parseRect(svg).getStroke());
	}

	@Test
	@DisplayName("works as the fallback of an unresolvable paint reference")
	void worksAsPaintServerFallback() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='10' height='10' color='red' fill='url(#nosuch) currentColor'/>"
				+ "</svg>";

		assertEquals(Color.RED, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("a nearer color property overrides an inherited one")
	void nearestColorWins() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<g color='red'>"
				+ "  <rect x='0' y='0' width='10' height='10' color='blue' fill='currentColor'/>"
				+ "</g>"
				+ "</svg>";

		assertEquals(Color.BLUE, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("inherit uses the parent's fill")
	void inheritsFill() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<g fill='red'>"
				+ "  <rect x='0' y='0' width='10' height='10' fill='inherit'/>"
				+ "</g>"
				+ "</svg>";

		assertEquals(Color.RED, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("inherit in a style declaration uses the parent's fill")
	void inheritsFillFromStyle() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<g fill='red'>"
				+ "  <rect x='0' y='0' width='10' height='10' style='fill:inherit'/>"
				+ "</g>"
				+ "</svg>";

		assertEquals(Color.RED, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("inherit uses the default when there is no parent")
	void inheritsDefaultAtRoot() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='10' height='10' fill='inherit'/>"
				+ "</svg>";

		assertEquals(Color.BLACK, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("initial resets a paint to its property default")
	void initialResetsFill() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<g fill='red'>"
				+ "  <rect x='0' y='0' width='10' height='10' fill='initial'/>"
				+ "</g>"
				+ "</svg>";

		assertEquals(Color.BLACK, parseRect(svg).getFill());
	}

	@Test
	@DisplayName("unset inherits the parent paint")
	void unsetInheritsFill() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<g fill='red'>"
				+ "  <rect x='0' y='0' width='10' height='10' fill='unset'/>"
				+ "</g>"
				+ "</svg>";

		assertEquals(Color.RED, parseRect(svg).getFill());
	}

	private static Rectangle parseRect(String svg) {
		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rect = findFirstRectangle(parser.getRoot());
		assertNotNull(rect, "parsed document should contain a rectangle");
		return rect;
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
