package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

@DisplayName("locale-independent keyword parsing")
class LocaleIndependenceTest {

	/** Turkish lower-cases {@code I} to a dotless {@code ı} and upper-cases {@code i} to {@code İ}. */
	private static final Locale TURKISH = Locale.forLanguageTag("tr");

	private final SVGParser parser = new SVGParser();

	@Test
	@DisplayName("stroke-linejoin survives a Turkish locale")
	void strokeLineJoinIsLocaleIndependent() {
		forEachLocale(locale -> {
			Shape shape = shapeOf("<rect width='10' height='10' stroke='black' stroke-linejoin='miter'/>");
			assertEquals(StrokeLineJoin.MITER, shape.getStrokeLineJoin(), "failed under " + locale);
		});
	}

	@Test
	@DisplayName("stroke-linecap survives a Turkish locale")
	void strokeLineCapIsLocaleIndependent() {
		forEachLocale(locale -> {
			Shape shape = shapeOf("<line x1='0' y1='0' x2='10' y2='0' stroke='black' stroke-linecap='round'/>");
			assertEquals(StrokeLineCap.ROUND, shape.getStrokeLineCap(), "failed under " + locale);
		});
	}

	@Test
	@DisplayName("fill='none' survives a Turkish locale")
	void fillNoneIsLocaleIndependent() {
		forEachLocale(locale -> {
			Shape shape = shapeOf("<rect width='10' height='10' fill='NONE' stroke='black'/>");
			assertEquals(null, shape.getFill(), "failed under " + locale);
		});
	}

	private void forEachLocale(java.util.function.Consumer<Locale> assertion) {
		Locale original = Locale.getDefault();
		try {
			for (Locale locale : List.of(Locale.US, TURKISH, Locale.GERMANY)) {
				Locale.setDefault(locale);
				assertion.accept(locale);
			}
		} finally {
			Locale.setDefault(original);
		}
	}

	private Shape shapeOf(String body) {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg' width='100' height='100'>" + body + "</svg>");
		Group svg = (Group) parser.getRoot().getChildren().get(0);
		return assertInstanceOf(Shape.class, svg.getChildrenUnmodifiable().get(0));
	}
}
