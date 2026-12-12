package ch.braincell.javafx.svg.paint;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.shape.Rectangle;

@DisplayName("Gradient resolution through the static paint-server accessor")
class GradientRenderingTest {

	private static final String LINEAR = "<svg xmlns='http://www.w3.org/2000/svg'>"
			+ "<defs>"
			+ "  <linearGradient id='grad1'>"
			+ "    <stop offset='0%' stop-color='red'/>"
			+ "    <stop offset='100%' stop-color='blue'/>"
			+ "  </linearGradient>"
			+ "</defs>"
			+ "<rect x='10' y='10' width='100' height='100' fill='url(#grad1)'/>"
			+ "</svg>";

	/** Same gradient, but declared after the shape that references it. Legal SVG. */
	private static final String FORWARD_REF = "<svg xmlns='http://www.w3.org/2000/svg'>"
			+ "<rect x='0' y='0' width='50' height='50' fill='url(#later)'/>"
			+ "<defs>"
			+ "  <linearGradient id='later'>"
			+ "    <stop offset='0%' stop-color='red'/>"
			+ "    <stop offset='100%' stop-color='blue'/>"
			+ "  </linearGradient>"
			+ "</defs>"
			+ "</svg>";

	@Test
	@DisplayName("linearGradient referenced by url(#id) resolves to a real gradient fill")
	void linearGradientResolves() {
		Paint fill = parseAndGetRectFill(LINEAR);
		LinearGradient gradient = assertInstanceOf(LinearGradient.class, fill);
		assertEquals(2, gradient.getStops().size(), "both stops should survive parsing");
	}

	@Test
	@DisplayName("currentColor in a gradient stop resolves from the gradient color")
	void currentColorResolvesInGradientStop() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs>"
				+ "  <linearGradient id='grad' color='green'>"
				+ "    <stop offset='5%' stop-color='#60F'/>"
				+ "    <stop offset='50%' stop-color='currentColor'/>"
				+ "    <stop offset='95%' stop-color='#FF6'/>"
				+ "  </linearGradient>"
				+ "</defs>"
				+ "<rect width='100' height='100' fill='url(#grad)'/>"
				+ "</svg>";

		LinearGradient gradient = assertInstanceOf(LinearGradient.class, parseAndGetRectFill(svg));
		assertEquals(Color.GREEN, gradient.getStops().stream()
				.filter(stop -> Math.abs(stop.getOffset() - 0.5) < 0.001)
				.findFirst().orElseThrow(() -> new AssertionError("missing 50% gradient stop")).getColor());
	}

	@Test
	@DisplayName("radialGradient referenced by url(#id) resolves to a real gradient fill")
	void radialGradientResolves() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs>"
				+ "  <radialGradient id='rg'>"
				+ "    <stop offset='0%' stop-color='white'/>"
				+ "    <stop offset='100%' stop-color='black'/>"
				+ "  </radialGradient>"
				+ "</defs>"
				+ "<rect x='0' y='0' width='50' height='50' fill='url(#rg)'/>"
				+ "</svg>";

		Paint fill = parseAndGetRectFill(svg);
		RadialGradient gradient = assertInstanceOf(RadialGradient.class, fill);
		assertEquals(2, gradient.getStops().size());
	}

	@Test
	@DisplayName("gradient stop inheritance via xlink:href still works (exercises the shared stop cache)")
	void gradientInheritanceViaXlinkHref() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' xmlns:xlink='http://www.w3.org/1999/xlink'>"
				+ "<defs>"
				+ "  <linearGradient id='base'>"
				+ "    <stop offset='0%' stop-color='red'/>"
				+ "    <stop offset='100%' stop-color='blue'/>"
				+ "  </linearGradient>"
				+ "  <linearGradient id='derived' xlink:href='#base'/>"
				+ "</defs>"
				+ "<rect x='0' y='0' width='50' height='50' fill='url(#derived)'/>"
				+ "</svg>";

		Paint fill = parseAndGetRectFill(svg);
		LinearGradient gradient = assertInstanceOf(LinearGradient.class, fill);
		assertEquals(2, gradient.getStops().size(),
				"derived gradient should inherit the referenced gradient's stops");
	}

	@Test
	@DisplayName("gradient stop inheritance via href works")
	void gradientInheritanceViaHref() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs>"
				+ "  <linearGradient id='base'>"
				+ "    <stop offset='0%' stop-color='red'/>"
				+ "    <stop offset='100%' stop-color='blue'/>"
				+ "  </linearGradient>"
				+ "  <linearGradient id='derived' href='#base'/>"
				+ "</defs>"
				+ "<rect x='0' y='0' width='50' height='50' fill='url(#derived)'/>"
				+ "</svg>";

		Paint fill = parseAndGetRectFill(svg);
		LinearGradient gradient = assertInstanceOf(LinearGradient.class, fill);
		assertEquals(2, gradient.getStops().size(),
				"derived gradient should inherit the referenced gradient's stops");
	}

	@Test
	@DisplayName("a single parser instance can parse repeatedly and still resolve gradients")
	void sameParserInstanceParsesRepeatedly() {
		SVGParser parser = new SVGParser();
		for (int run = 1; run <= 3; run++) {
			parser.parse(LINEAR);
			Rectangle rect = findFirstRectangle(parser.getRoot());
			assertNotNull(rect, "run " + run + ": rectangle should exist");
			LinearGradient gradient = assertInstanceOf(LinearGradient.class, rect.getFill(),
					"run " + run + ": gradient must still resolve on a reused parser");
			assertTrue(gradient.getStops().size() >= 2, "run " + run + ": stops should survive");
		}
	}

	@Test
	@DisplayName("a reference to a gradient that does not exist renders as 'none'")
	void missingGradientReferenceDegradesGracefully() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='50' height='50' fill='url(#nosuchgradient)'/>"
				+ "</svg>";

		Paint fill = assertDoesNotThrow(() -> parseAndGetRectFill(svg),
				"an unresolvable paint reference is a rendering error, not a parser crash");
		assertEquals(Color.TRANSPARENT, fill, "SVG 1.1 renders an unresolvable reference as 'none'");
	}

	@Test
	@DisplayName("a gradient defined after the shape that uses it still resolves")
	void forwardReferencedGradientResolves() {
		Paint fill = parseAndGetRectFill(FORWARD_REF);
		LinearGradient gradient = assertInstanceOf(LinearGradient.class, fill,
				"defs may legally appear after the elements referencing them");
		assertEquals(2, gradient.getStops().size());
	}

	@Test
	@DisplayName("a parse that aborts does not corrupt the next parse on the same parser")
	void abortedParseDoesNotLeakDeferredWork() {
		SVGParser parser = new SVGParser();
		try {
			parser.parse("<svg xmlns='http://www.w3.org/2000/svg'><rect fill='url(#later)'");
		} catch (Exception expected) {
			// truncated document, the parse is meant to fail
		}

		parser.parse(FORWARD_REF);
		Rectangle rect = findFirstRectangle(parser.getRoot());
		assertNotNull(rect);
		assertInstanceOf(LinearGradient.class, rect.getFill());
	}

	@Test
	@DisplayName("a forward-referenced gradient resolves on stroke as well as fill")
	void forwardReferencedStrokeResolves() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='50' height='50' fill='none' stroke='url(#later)'/>"
				+ "<defs>"
				+ "  <linearGradient id='later'>"
				+ "    <stop offset='0%' stop-color='red'/>"
				+ "    <stop offset='100%' stop-color='blue'/>"
				+ "  </linearGradient>"
				+ "</defs>"
				+ "</svg>";

		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rect = findFirstRectangle(parser.getRoot());
		assertNotNull(rect);
		assertInstanceOf(LinearGradient.class, rect.getStroke());
	}

	@Test
	@DisplayName("an unresolvable reference falls back to the colour that follows it")
	void unresolvableReferenceUsesFallbackColour() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='50' height='50' fill='url(#nosuch) red'/>"
				+ "</svg>";

		assertEquals(Color.RED, parseAndGetRectFill(svg));
	}

	@Test
	@DisplayName("an explicit 'none' fallback renders nothing")
	void noneFallbackRendersNothing() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect x='0' y='0' width='50' height='50' fill='url(#nosuch) none'/>"
				+ "</svg>";

		assertEquals(Color.TRANSPARENT, parseAndGetRectFill(svg));
	}

	@Test
	@DisplayName("a resolvable reference wins over its fallback colour")
	void resolvableReferenceIgnoresFallback() {
		String svg = LINEAR.replace("url(#grad1)", "url(#grad1) red");

		assertInstanceOf(LinearGradient.class, parseAndGetRectFill(svg),
				"the fallback only applies when the reference cannot be resolved");
	}

	@Test
	@DisplayName("a forward reference with a fallback still resolves to the gradient")
	void forwardReferenceWithFallbackResolves() {
		String svg = FORWARD_REF.replace("url(#later)", "url(#later) red");

		assertInstanceOf(LinearGradient.class, parseAndGetRectFill(svg));
	}

	@Test
	@DisplayName("a forward reference inside a style attribute also resolves")
	void forwardReferenceInStyleResolves() {
		String svg = FORWARD_REF.replace("fill='url(#later)'", "style='fill:url(#later)'");

		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rect = findFirstRectangle(parser.getRoot());
		assertNotNull(rect);
		assertTrue(rect.getStyle().contains("linear-gradient"),
				"expected the gradient in the recomputed style, got: " + rect.getStyle());
	}

	@Test
	@DisplayName("gradients resolve when parsing on a different thread")
	void gradientResolvesOnAnotherThread() throws Exception {
		Paint[] captured = new Paint[1];
		Thread worker = new Thread(() -> captured[0] = parseAndGetRectFill(LINEAR));
		worker.start();
		worker.join();
		assertInstanceOf(LinearGradient.class, captured[0]);
	}

	private static Paint parseAndGetRectFill(String svg) {
		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rect = findFirstRectangle(parser.getRoot());
		assertNotNull(rect, "parsed document should contain a rectangle");
		return rect.getFill();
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
