package ch.braincell.javafx.svg.define;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Polygon;
import javafx.scene.transform.Translate;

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

	@Test
	@DisplayName("presentation attributes on <use> override the referenced shape")
	void presentationAttributesResolveOnUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs><polygon id='star' points='0,0 10,0 5,10' fill='red'/></defs>"
				+ "<use href='#star' fill='lime' stroke='lime' stroke-width='2'/>"
				+ "</svg>";

		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Polygon polygon = findFirstPolygon(parser.getRoot());

		assertNotNull(polygon, "the <use> element should have produced a polygon");
		assertEquals(Color.LIME, polygon.getFill());
		assertEquals(Color.LIME, polygon.getStroke());
		assertEquals(2.0, polygon.getStrokeWidth());
	}

	@Test
	@DisplayName("a filter on <use> is applied to the replicated node")
	void filterResolvesOnUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs><filter id='blur'><feGaussianBlur stdDeviation='2'/></filter>"
				+ "<rect id='box' width='10' height='10'/></defs>"
				+ "<use href='#box' filter='url(#blur)'/>"
				+ "</svg>";

		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rectangle = findFirstRectangle(parser.getRoot());

		assertNotNull(rectangle, "the <use> element should have produced a rectangle");
		assertInstanceOf(GaussianBlur.class, rectangle.getEffect());
	}

	@Test
	@DisplayName("a filter in the inline style on <use> is applied to the replicated node")
	void inlineStyleFilterResolvesOnUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs><filter id='blur'><feGaussianBlur stdDeviation='2'/></filter>"
				+ "<rect id='box' width='10' height='10'/></defs>"
				+ "<use href='#box' style='filter:url(#blur)'/>"
				+ "</svg>";

		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rectangle = findFirstRectangle(parser.getRoot());

		assertNotNull(rectangle, "the <use> element should have produced a rectangle");
		assertInstanceOf(GaussianBlur.class, rectangle.getEffect());
	}

	@Test
	@DisplayName("display none on <use> hides the replicated node")
	void displayNoneHidesUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs><rect id='box' width='10' height='10'/></defs>"
				+ "<use href='#box' style='display:none'/>"
				+ "</svg>";

		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rectangle = findFirstRectangle(parser.getRoot());

		assertNotNull(rectangle, "the <use> element should have produced a rectangle");
		assertFalse(rectangle.isVisible());
	}

	@Test
	@DisplayName("an offset filter translates a replicated node even when the effect is unsupported")
	void offsetFilterTranslatesUse() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<defs><filter id='offset'><feOffset dx='2' dy='2'/></filter>"
				+ "<rect id='box' width='10' height='10'/></defs>"
				+ "<use href='#box' filter='url(#offset)'/>"
				+ "</svg>";

		SVGParser parser = new SVGParser();
		parser.parse(svg);
		Rectangle rectangle = findFirstRectangle(parser.getRoot());

		assertNotNull(rectangle, "the <use> element should have produced a rectangle");
		Translate offset = assertInstanceOf(Translate.class, rectangle.getTransforms().get(0));
		assertEquals(2.0, offset.getX());
		assertEquals(2.0, offset.getY());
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

	private Polygon findFirstPolygon(Node node) {
		if (node instanceof Polygon polygon) {
			return polygon;
		}
		if (node instanceof Parent parent) {
			for (Node child : parent.getChildrenUnmodifiable()) {
				Polygon found = findFirstPolygon(child);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}
}
