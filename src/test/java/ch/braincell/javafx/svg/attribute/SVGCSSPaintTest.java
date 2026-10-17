package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Paint references inside a {@code style} attribute. These run outside a parse, so no paint
 * server can resolve and every reference takes its fallback.
 */
@DisplayName("SVG style attribute paint references")
class SVGCSSPaintTest {

	private final SVGCSS style = new SVGCSS("style");

	@Test
	@DisplayName("an unresolvable reference falls back to the colour that follows it")
	void unresolvableReferenceUsesFallbackColour() {
		String css = SVGCSS.toString.apply("fill:url(#nosuch) red");

		assertTrue(css.contains("-fx-fill: red"), "expected the fallback colour in: " + css);
	}

	@Test
	@DisplayName("an unresolvable reference without a fallback paints nothing")
	void unresolvableReferenceWithoutFallbackPaintsNothing() {
		String css = SVGCSS.toString.apply("fill:url(#nosuch)");

		assertTrue(css.contains("-fx-fill: none"), "expected 'none' in: " + css);
	}

	@Test
	@DisplayName("a stroke reference falls back to the colour that follows it")
	void strokeReferenceUsesFallbackColour() {
		String css = SVGCSS.toString.apply("stroke:url(#nosuch) blue");

		assertTrue(css.contains("-fx-stroke: blue"), "expected the fallback colour in: " + css);
	}

	@Test
	@DisplayName("currentColor resolves against the color property in scope")
	void currentColorResolvesFromScope() {
		String css = style.get(Map.of("style", "fill:currentColor", "color", "red"));

		assertTrue(css.contains("-fx-fill: #ff0000"), "expected red in: " + css);
	}

	@Test
	@DisplayName("a color declared in the same rule wins over the inherited one")
	void colorInSameRuleWins() {
		String css = style.get(Map.of("style", "color:blue;fill:currentColor", "color", "red"));

		assertTrue(css.contains("-fx-fill: #0000ff"), "expected blue in: " + css);
	}

	@Test
	@DisplayName("currentColor defaults to black when no color property is in scope")
	void currentColorDefaultsToBlack() {
		String css = style.get(Map.of("style", "fill:currentColor"));

		assertTrue(css.contains("-fx-fill: #000000"), "expected black in: " + css);
	}

	@Test
	@DisplayName("currentColor works as the fallback of an unresolvable reference")
	void currentColorAsReferenceFallback() {
		String css = style.get(Map.of("style", "fill:url(#nosuch) currentColor", "color", "red"));

		assertTrue(css.contains("-fx-fill: red"), "expected the fallback colour in: " + css);
	}

	@Test
	@DisplayName("the consumed color property is not emitted as JavaFX CSS")
	void colorPropertyIsNotEmitted() {
		String css = style.get(Map.of("style", "color:red;fill:currentColor"));

		assertFalse(css.contains("color: red"), "JavaFX has no 'color' property: " + css);
	}

	@Test
	@DisplayName("an SVG filter declaration is not emitted as JavaFX CSS")
	void filterPropertyIsNotEmitted() {
		String css = SVGCSS.toString.apply("fill:red;filter:url(#blur)");

		assertTrue(css.contains("-fx-fill: #ff0000ff"), "the other style declaration should remain: " + css);
		assertFalse(css.contains("filter"), "SVG filter leaked into JavaFX CSS: " + css);
	}

	@Test
	@DisplayName("an SVG display declaration is not emitted as JavaFX CSS")
	void displayPropertyIsNotEmitted() {
		String css = SVGCSS.toString.apply("fill:red;display:none");

		assertTrue(css.contains("-fx-fill: #ff0000ff"), "the other style declaration should remain: " + css);
		assertFalse(css.contains("display"), "SVG display leaked into JavaFX CSS: " + css);
	}

	@Test
	@DisplayName("initial and unset use paint defaults")
	void cssWidePaintKeywordsUseDefaults() {
		String css = SVGCSS.toString.apply("fill:initial;stroke:initial;fill-opacity:unset");

		assertTrue(css.contains("-fx-fill: #000000ff"), "expected black fill in: " + css);
		assertTrue(css.contains("-fx-stroke: transparent"), "expected no stroke in: " + css);
		assertFalse(css.contains("initial"), "CSS-wide keyword leaked into: " + css);
		assertFalse(css.contains("unset"), "CSS-wide keyword leaked into: " + css);
	}

	@Test
	@DisplayName("unset inherits the existing paint")
	void unsetPaintUsesBaseValue() {
		String css = style.get(Map.of("style", "fill:unset", "fill", "red"));

		assertTrue(css.contains("-fx-fill: #ff0000"), "expected inherited fill in: " + css);
	}
}
