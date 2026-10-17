package ch.braincell.javafx.svg.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;

@DisplayName("<style> element rules")
class SVGStyleSheetTest {

	private final SVGParser parser = new SVGParser();

	@Test
	@DisplayName("a class selector paints the elements carrying that class")
	void classSelectorApplies() {
		assertEquals(Color.RED, fillOf("<style>.hot { fill: red; }</style>"
				+ "<rect class='hot' width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a type selector paints every element of that kind")
	void typeSelectorApplies() {
		assertEquals(Color.RED, fillOf("<style>rect { fill: red; }</style>"
				+ "<rect width='10' height='10'/>"));
	}

	@Test
	@DisplayName("an id selector paints only the element with that id")
	void idSelectorApplies() {
		assertEquals(Color.RED, fillOf("<style>#target { fill: red; }</style>"
				+ "<rect id='target' width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a rule outranks a presentation attribute")
	void ruleBeatsPresentationAttribute() {
		assertEquals(Color.RED, fillOf("<style>rect { fill: red; }</style>"
				+ "<rect fill='blue' width='10' height='10'/>"));
	}

	@Test
	@DisplayName("an inline filter overrides a presentation attribute and stylesheet rule")
	void inlineFilterBeatsRuleAndPresentationAttribute() {
		SVGStyleSheet styleSheet = new SVGStyleSheet();
		styleSheet.parse("rect { filter:url(#rule); }");
		Map<String, String> attributes = new HashMap<>();
		attributes.put("filter", "url(#attribute)");
		attributes.put("style", "fill:red;filter:url(#inline)");

		styleSheet.apply("rect", attributes);

		assertEquals("url(#inline)", attributes.get("filter"));
	}

	@Test
	@DisplayName("inline display overrides a stylesheet rule")
	void inlineDisplayBeatsRule() {
		SVGStyleSheet styleSheet = new SVGStyleSheet();
		styleSheet.parse("g { display:none; }");
		Map<String, String> attributes = new HashMap<>();
		attributes.put("style", "display:inline");

		styleSheet.apply("g", attributes);

		assertEquals("inline", attributes.get("display"));
	}

	@Test
	@DisplayName("a more specific selector wins regardless of order")
	void specificityDecidesBeforeOrder() {
		assertEquals(Color.RED, fillOf("<style>#target { fill: red; } rect { fill: blue; }</style>"
				+ "<rect id='target' width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a class outranks a type, and an id outranks a class")
	void specificityIsOrdered() {
		assertEquals(Color.GREEN, fillOf("<style>rect { fill: blue; } .hot { fill: yellow; }"
				+ " #target { fill: green; }</style>"
				+ "<rect id='target' class='hot' width='10' height='10'/>"));
	}

	@Test
	@DisplayName("the later of two equally specific rules wins")
	void laterRuleWinsOnEqualSpecificity() {
		assertEquals(Color.RED, fillOf("<style>rect { fill: blue; } rect { fill: red; }</style>"
				+ "<rect width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a selector list applies to every selector in it")
	void selectorListApplies() {
		assertEquals(Color.RED, fillOf("<style>circle, rect { fill: red; }</style>"
				+ "<rect width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a compound selector requires all of its parts to match")
	void compoundSelectorRequiresEveryPart() {
		assertEquals(Color.RED, fillOf("<style>rect.hot { fill: red; }</style>"
				+ "<rect class='hot' width='10' height='10'/>"));
		assertEquals(Color.BLUE, fillOf("<style>rect.hot { fill: red; }</style>"
				+ "<rect class='cold' fill='blue' width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a style element inside defs is still collected")
	void styleInsideDefsIsCollected() {
		assertEquals(Color.RED, fillOf("<defs><style>rect { fill: red; }</style></defs>"
				+ "<rect width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a definition inflated by use carries the rules that matched it")
	void rulesReachDefinitionsUsedLater() {
		assertEquals(Color.RED, fillOf("<style>.hot { fill: red; }</style>"
				+ "<defs><rect id='box' class='hot' width='10' height='10'/></defs>"
				+ "<use href='#box'/>"));
	}

	@Test
	@DisplayName("a style declared inside defs reaches the definitions that follow it")
	void rulesDeclaredInsideDefsReachSiblings() {
		assertEquals(Color.RED, fillOf("<defs><style>.hot { fill: red; }</style>"
				+ "<rect id='box' class='hot' width='10' height='10'/></defs>"
				+ "<use href='#box'/>"));
	}

	@Test
	@DisplayName("comments are stripped before the rules are read")
	void commentsAreIgnored() {
		assertEquals(Color.RED, fillOf("<style>/* nothing to see */ rect { fill: red; }</style>"
				+ "<rect width='10' height='10'/>"));
	}

	@Test
	@DisplayName("a CDATA section is read like plain text")
	void cdataIsRead() {
		assertEquals(Color.RED, fillOf("<style><![CDATA[ rect { fill: red; } ]]></style>"
				+ "<rect width='10' height='10'/>"));
	}

	@Test
	@DisplayName("an unsupported selector is skipped without touching the rest")
	void unsupportedSelectorIsSkipped() {
		assertEquals(Color.RED, fillOf("<style>g > rect { fill: yellow; } rect { fill: red; }</style>"
				+ "<rect width='10' height='10'/>"));
	}

	@Test
	@DisplayName("rules do not leak into the next document")
	void rulesAreScopedToOneDocument() {
		fillOf("<style>rect { fill: red; }</style><rect width='10' height='10'/>");

		assertEquals(Color.BLUE, fillOf("<rect fill='blue' width='10' height='10'/>"));
	}

	private Paint fillOf(String body) {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg'>" + body + "</svg>");
		Rectangle rect = findFirstRectangle(parser.getRoot());
		assertNotNull(rect, "the document should contain a rectangle");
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
