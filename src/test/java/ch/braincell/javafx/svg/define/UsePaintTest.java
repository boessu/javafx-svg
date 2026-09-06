package ch.braincell.javafx.svg.define;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.shape.Rectangle;

@DisplayName("Paint resolution through the <use> element")
class UsePaintTest {

	private static final String GRADIENT = "<linearGradient id='later'>"
			+ "  <stop offset='0%' stop-color='red'/>"
			+ "  <stop offset='100%' stop-color='blue'/>"
			+ "</linearGradient>";

	@Test
	@DisplayName("a used template picks up a gradient declared before it")
	void backwardReferenceResolvesInUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs>" + GRADIENT
				+ "  <rect id='box' width='10' height='10' fill='url(#later)'/>"
				+ "</defs>"
				+ "<use href='#box'/>"
				+ "</svg>";

		assertInstanceOf(LinearGradient.class, usedRectFill(svg));
	}

	@Test
	@DisplayName("a used template picks up a gradient declared after the <use>")
	void forwardReferenceResolvesInUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs>"
				+ "  <rect id='box' width='10' height='10' fill='url(#later)'/>"
				+ "</defs>"
				+ "<use href='#box'/>"
				+ "<defs>" + GRADIENT + "</defs>"
				+ "</svg>";

		assertInstanceOf(LinearGradient.class, usedRectFill(svg));
	}

	@Test
	@DisplayName("currentColor inside a used template resolves against the template's own color")
	void currentColorResolvesInUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs>"
				+ "  <rect id='box' width='10' height='10' color='red' fill='currentColor'/>"
				+ "</defs>"
				+ "<use href='#box'/>"
				+ "</svg>";

		assertEquals(Color.RED, usedRectFill(svg));
	}

	private javafx.scene.paint.Paint usedRectFill(String svg) {
		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rect = findFirstRectangle(parser.getRoot());
		assertNotNull(rect, "the <use> element should have produced a rectangle");
		return rect.getFill();
	}

	private Rectangle findFirstRectangle(Node node) {
		if (node instanceof Rectangle rect) {
			return rect;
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
