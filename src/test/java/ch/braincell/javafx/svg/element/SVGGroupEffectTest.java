package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.JavaFXTestToolkit;
import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.Blend;
import javafx.scene.effect.ColorInput;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;

/**
 * Container elements carry {@code filter} and {@code clip-path} just like the
 * shapes do. A {@code <text>} is a container here, because every run of it needs
 * a JavaFX node of its own.
 */
@DisplayName("filters and clips on container elements")
class SVGGroupEffectTest {

	private static final double TOLERANCE = 1e-9;

	private static final String DEFS = "<defs>" //
			+ "<filter id='f'><feGaussianBlur stdDeviation='3'/></filter>" //
			+ "<filter id='flood'><feFlood flood-color='red'/></filter>" //
			+ "<clipPath id='c'><rect width='10' height='10'/></clipPath>" //
			+ "</defs>";

	@BeforeAll
	static void initToolkit() {
		JavaFXTestToolkit.init();
	}

	private final SVGParser parser = new SVGParser();

	@Test
	@DisplayName("a group applies its filter")
	void groupIsFiltered() {
		Node group = firstChildOf("<g filter='url(#f)'><rect width='10' height='10'/></g>");

		assertEquals(GaussianBlur.class, group.getEffect().getClass());
	}

	@Test
	@DisplayName("a group applies its clip-path")
	void groupIsClipped() {
		Node group = firstChildOf("<g clip-path='url(#c)'><rect width='10' height='10'/></g>");

		assertNotNull(group.getClip());
	}

	@Test
	@DisplayName("a text element applies its filter")
	void textIsFiltered() {
		Node text = firstChildOf("<text x='10' y='20' filter='url(#f)'>Hello</text>");

		assertEquals(GaussianBlur.class, text.getEffect().getClass());
	}

	@Test
	@DisplayName("a text element applies its clip-path")
	void textIsClipped() {
		Node text = firstChildOf("<text x='10' y='20' clip-path='url(#c)'>Hello</text>");

		assertNotNull(text.getClip());
	}

	@Test
	@DisplayName("a group without either property stays untouched")
	void plainGroupKeepsNothing() {
		Node group = firstChildOf("<g><rect width='10' height='10'/></g>");

		assertNull(group.getEffect());
		assertNull(group.getClip());
	}

	@Test
	@DisplayName("a filter on a group is sized against the finished content")
	void groupFilterSeesItsChildren() {
		// feFlood fills the region of the element, so it only comes out right if the
		// children were already in place when the filter was attached.
		Node group = firstChildOf("<g filter='url(#flood)'><rect width='40' height='40'/></g>");

		ColorInput flood = findFlood(group.getEffect());
		assertNotNull(flood, "no feFlood in " + group.getEffect());
		assertEquals(40.0, flood.getWidth(), TOLERANCE);
		assertEquals(40.0, flood.getHeight(), TOLERANCE);
	}

	private static ColorInput findFlood(Effect effect) {
		return switch (effect) {
		case null -> null;
		case ColorInput flood -> flood;
		case Blend blend -> {
			ColorInput top = findFlood(blend.getTopInput());
			yield top != null ? top : findFlood(blend.getBottomInput());
		}
		case GaussianBlur blur -> findFlood(blur.getInput());
		default -> null;
		};
	}

	@Test
	@DisplayName("a nested svg keeps its viewport clip rather than a clip-path")
	void viewportClipWins() {
		Node inner = firstChildOf("<svg x='0' y='0' width='20' height='20' clip-path='url(#c)'>" //
				+ "<rect width='100' height='100'/></svg>");

		assertNotNull(inner.getClip());
		assertEquals(20.0, inner.getClip().getLayoutBounds().getWidth(), TOLERANCE);
	}

	private Node firstChildOf(String body) {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg' width='200' height='100'>" + DEFS + body + "</svg>");
		Group svg = (Group) parser.getRoot().getChildren().get(0);
		return svg.getChildrenUnmodifiable().get(0);
	}
}
