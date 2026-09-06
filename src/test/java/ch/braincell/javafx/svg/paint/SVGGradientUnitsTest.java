package ch.braincell.javafx.svg.paint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Shape;

@DisplayName("gradient stop and coordinate units")
class SVGGradientUnitsTest {

	private static final double TOLERANCE = 1e-9;

	private final SVGParser parser = new SVGParser();

	@Test
	@DisplayName("unitless stop offsets are fractions, not percentages")
	void unitlessOffsetsAreFractions() {
		List<Stop> stops = stopsOf("<defs><linearGradient id='g'>"
				+ "<stop offset='0' stop-color='red'/><stop offset='0.25' stop-color='lime'/>"
				+ "<stop offset='1' stop-color='blue'/></linearGradient></defs>"
				+ "<rect width='100' height='100' fill='url(#g)'/>");

		assertEquals(3, stops.size());
		assertEquals(0.0, stops.get(0).getOffset(), TOLERANCE);
		assertEquals(0.25, stops.get(1).getOffset(), TOLERANCE);
		assertEquals(1.0, stops.get(2).getOffset(), TOLERANCE);
	}

	@Test
	@DisplayName("percentage stop offsets keep working")
	void percentageOffsets() {
		List<Stop> stops = stopsOf("<defs><linearGradient id='g'>"
				+ "<stop offset='0%' stop-color='red'/><stop offset='25%' stop-color='lime'/>"
				+ "<stop offset='100%' stop-color='blue'/></linearGradient></defs>"
				+ "<rect width='100' height='100' fill='url(#g)'/>");

		assertEquals(0.0, stops.get(0).getOffset(), TOLERANCE);
		assertEquals(0.25, stops.get(1).getOffset(), TOLERANCE);
		assertEquals(1.0, stops.get(2).getOffset(), TOLERANCE);
	}

	@Test
	@DisplayName("a decreasing offset is pulled up to its predecessor")
	void offsetsNeverDecrease() {
		List<Stop> stops = stopsOf("<defs><linearGradient id='g'>"
				+ "<stop offset='0' stop-color='red'/><stop offset='0.8' stop-color='lime'/>"
				+ "<stop offset='0.3' stop-color='cyan'/><stop offset='1' stop-color='blue'/>"
				+ "</linearGradient></defs><rect width='100' height='100' fill='url(#g)'/>");

		assertEquals(4, stops.size());
		assertEquals(0.0, stops.get(0).getOffset(), TOLERANCE);
		assertEquals(0.8, stops.get(1).getOffset(), TOLERANCE);
		assertEquals(0.8, stops.get(2).getOffset(), TOLERANCE);
		assertEquals(1.0, stops.get(3).getOffset(), TOLERANCE);
	}

	@Test
	@DisplayName("an out-of-range offset is clamped")
	void offsetsAreClamped() {
		List<Stop> stops = stopsOf("<defs><linearGradient id='g'>"
				+ "<stop offset='-1' stop-color='red'/><stop offset='7' stop-color='blue'/>"
				+ "</linearGradient></defs><rect width='100' height='100' fill='url(#g)'/>");

		assertEquals(0.0, stops.get(0).getOffset(), TOLERANCE);
		assertEquals(1.0, stops.get(1).getOffset(), TOLERANCE);
	}

	@Test
	@DisplayName("a unitless coordinate spans the whole bounding box")
	void unitlessCoordinateIsAFraction() {
		LinearGradient gradient = gradientOf("<defs><linearGradient id='g' x1='0' y1='0' x2='1' y2='0'>"
				+ "<stop offset='0' stop-color='red'/><stop offset='1' stop-color='blue'/>"
				+ "</linearGradient></defs><rect width='100' height='100' fill='url(#g)'/>");

		assertTrue(gradient.isProportional());
		assertEquals(0.0, gradient.getStartX(), TOLERANCE);
		assertEquals(1.0, gradient.getEndX(), TOLERANCE);
	}

	@Test
	@DisplayName("gradients survive a locale that writes decimals with a comma")
	void gradientsAreLocaleIndependent() {
		Locale original = Locale.getDefault();
		try {
			for (Locale locale : List.of(Locale.GERMANY, Locale.FRANCE, Locale.US)) {
				Locale.setDefault(locale);

				List<Stop> stops = stopsOf("<defs><linearGradient id='g' x1='0%' y1='0%' x2='100%' y2='0%'>"
						+ "<stop offset='0' stop-color='red'/><stop offset='1' stop-color='blue'/>"
						+ "</linearGradient></defs><rect width='100' height='100' fill='url(#g)'/>");

				assertEquals(Color.RED, stops.get(0).getColor(), "failed under " + locale);
				assertEquals(Color.BLUE, stops.get(1).getColor(), "failed under " + locale);
			}
		} finally {
			Locale.setDefault(original);
		}
	}

	@Test
	@DisplayName("radial gradients with a focal point survive a comma-decimal locale")
	void radialGradientsAreLocaleIndependent() {
		Locale original = Locale.getDefault();
		try {
			Locale.setDefault(Locale.GERMANY);
			Shape shape = shapeOf("<defs><radialGradient id='r' cx='50%' cy='50%' r='50%' fx='25%' fy='25%'>"
					+ "<stop offset='0' stop-color='red'/><stop offset='1' stop-color='blue'/>"
					+ "</radialGradient></defs><rect width='100' height='100' fill='url(#r)'/>");

			assertInstanceOf(javafx.scene.paint.RadialGradient.class, shape.getFill());
		} finally {
			Locale.setDefault(original);
		}
	}

	private List<Stop> stopsOf(String body) {
		return gradientOf(body).getStops();
	}

	private LinearGradient gradientOf(String body) {
		return assertInstanceOf(LinearGradient.class, shapeOf(body).getFill());
	}

	private Shape shapeOf(String body) {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg'>" + body + "</svg>");
		Group svg = (Group) parser.getRoot().getChildren().get(0);
		Node first = svg.getChildrenUnmodifiable().get(0);
		return assertInstanceOf(Shape.class, first);
	}
}
