package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.JavaFXTestToolkit;
import ch.braincell.javafx.svg.SVGParser;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

@DisplayName("<text> and <tspan> tests")
class SVGTextTest {

	private static final double TOLERANCE = 1e-9;

	private final SVGParser parser = new SVGParser();

	@BeforeAll
	static void initToolkit() {
		JavaFXTestToolkit.init();
	}

	@Test
	@DisplayName("a plain text element keeps its content and position")
	void plainTextIsPositioned() {
		List<Text> runs = runsOf("<text x='10' y='20'>Hello</text>");

		assertEquals(1, runs.size());
		assertEquals("Hello", runs.get(0).getText());
		assertEquals(10.0, runs.get(0).getX(), TOLERANCE);
		assertEquals(20.0, runs.get(0).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("a text element becomes a group of runs")
	void textIsAGroup() {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg'><text>Hello</text></svg>");
		Node svg = parser.getRoot().getChildren().get(0);

		assertInstanceOf(Group.class, ((Parent) svg).getChildrenUnmodifiable().get(0));
	}

	@Test
	@DisplayName("the content around a tspan survives")
	void contentAroundATspanSurvives() {
		List<Text> runs = runsOf("<text x='0' y='0'>a<tspan>b</tspan>c</text>");

		assertEquals(List.of("a", "b", "c"), runs.stream().map(Text::getText).toList());
	}

	@Test
	@DisplayName("a tspan can override the fill of its text element")
	void tspanOverridesFill() {
		List<Text> runs = runsOf("<text fill='blue'>a<tspan fill='red'>b</tspan></text>");

		assertEquals(Color.BLUE, runs.get(0).getFill());
		assertEquals(Color.RED, runs.get(1).getFill());
	}

	@Test
	@DisplayName("a tspan inherits the fill of its text element")
	void tspanInheritsFill() {
		List<Text> runs = runsOf("<text fill='blue'><tspan>b</tspan></text>");

		assertEquals(Color.BLUE, runs.get(0).getFill());
	}

	@Test
	@DisplayName("a tspan with its own x and y starts a new line")
	void absolutePositioningStartsANewLine() {
		List<Text> runs = runsOf("<text x='5' y='5'>"
				+ "<tspan x='10' y='20'>Line1</tspan><tspan x='10' y='40'>Line2</tspan></text>");

		assertEquals(2, runs.size());
		assertEquals(10.0, runs.get(0).getX(), TOLERANCE);
		assertEquals(20.0, runs.get(0).getY(), TOLERANCE);
		assertEquals(10.0, runs.get(1).getX(), TOLERANCE);
		assertEquals(40.0, runs.get(1).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("a tspan without a position continues the previous run")
	void runsWithoutAPositionFlow() {
		List<Text> runs = runsOf("<text x='10' y='20'>ab<tspan>cd</tspan></text>");

		assertEquals(10.0, runs.get(0).getX(), TOLERANCE);
		double expected = 10.0 + runs.get(0).getLayoutBounds().getWidth();
		assertEquals(expected, runs.get(1).getX(), TOLERANCE);
		assertEquals(20.0, runs.get(1).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("dx and dy shift a run relative to the previous one")
	void relativeOffsetsShiftTheRun() {
		List<Text> runs = runsOf("<text x='10' y='20'><tspan>ab</tspan><tspan dx='3' dy='7'>cd</tspan></text>");

		double flowed = 10.0 + runs.get(0).getLayoutBounds().getWidth();
		assertEquals(flowed + 3.0, runs.get(1).getX(), TOLERANCE);
		assertEquals(27.0, runs.get(1).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("the whitespace between two tspans is kept")
	void whitespaceBetweenRunsIsKept() {
		List<Text> runs = runsOf("<text><tspan>Hello</tspan> <tspan>World</tspan></text>");

		assertEquals(List.of("Hello", " ", "World"), runs.stream().map(Text::getText).toList());
	}

	@Test
	@DisplayName("indentation around the content is not rendered")
	void surroundingIndentationIsTrimmed() {
		List<Text> runs = runsOf("<text x='0' y='0'>\n    Hello\n</text>");

		assertEquals(List.of("Hello"), runs.stream().map(Text::getText).toList());
	}

	@Test
	@DisplayName("a nested tspan inherits from the tspan around it")
	void nestedTspanInherits() {
		List<Text> runs = runsOf("<text><tspan fill='red'>a<tspan>b</tspan></tspan></text>");

		assertEquals(List.of("a", "b"), runs.stream().map(Text::getText).toList());
		assertEquals(Color.RED, runs.get(0).getFill());
		assertEquals(Color.RED, runs.get(1).getFill());
	}

	@Test
	@DisplayName("a tspan can carry its own font size")
	void tspanCarriesItsOwnFont() {
		List<Text> runs = runsOf("<text font-size='10'>a<tspan font-size='30'>b</tspan></text>");

		assertTrue(runs.get(1).getFont().getSize() > runs.get(0).getFont().getSize(),
				"the tspan should use the larger font");
	}

	@Test
	@DisplayName("text without an explicit fill still renders black")
	void textDefaultsToBlack() {
		List<Text> runs = runsOf("<text>Hello</text>");

		assertEquals(Color.BLACK, runs.get(0).getFill());
	}

	@Test
	@DisplayName("a css rule can target tspan elements")
	void cssRulesApplyToTspan() {
		List<Text> runs = runsOf("<style>.hot { fill: red; }</style>"
				+ "<text><tspan class='hot'>b</tspan></text>");

		assertEquals(Color.RED, runs.get(0).getFill());
	}

	@Test
	@DisplayName("a text definition still renders through use")
	void textInsideDefsRendersViaUse() {
		List<Text> runs = runsOf("<defs><text id='t' x='7' y='9' fill='red'>Hello</text></defs>"
				+ "<use href='#t'/>");

		assertEquals(List.of("Hello"), runs.stream().map(Text::getText).toList());
		assertEquals(7.0, runs.get(0).getX(), TOLERANCE);
		assertEquals(9.0, runs.get(0).getY(), TOLERANCE);
		assertEquals(Color.RED, runs.get(0).getFill());
	}

	@Test
	@DisplayName("a tspan inside a definition is flattened into one run")
	void tspanInsideDefsIsFlattened() {
		// Known limitation: a definition stores a single string per element, so the
		// styling and positioning of its tspans cannot survive. Keeping the characters
		// is still better than dropping the whole run.
		List<Text> runs = runsOf("<defs><text id='t' x='0' y='0'>a<tspan fill='red'>b</tspan>c</text></defs>"
				+ "<use href='#t'/>");

		assertEquals(List.of("abc"), runs.stream().map(Text::getText).toList());
	}

	@Test
	@DisplayName("text-anchor middle centres the run on the x position")
	void textAnchorMiddleCentresTheRun() {
		List<Text> runs = runsOf("<text x='100' y='50' text-anchor='middle'>Hello World</text>");

		Text run = runs.get(0);
		assertEquals(100.0 - run.getLayoutBounds().getWidth() / 2, run.getX(), TOLERANCE);
	}

	@Test
	@DisplayName("text-anchor end puts the run's right edge on the x position")
	void textAnchorEndAlignsTheRunToTheLeft() {
		List<Text> runs = runsOf("<text x='100' y='50' text-anchor='end'>Hello World</text>");

		Text run = runs.get(0);
		assertEquals(100.0 - run.getLayoutBounds().getWidth(), run.getX(), TOLERANCE);
	}

	@Test
	@DisplayName("text-anchor start leaves the run where it is")
	void textAnchorStartIsTheDefault() {
		List<Text> anchored = runsOf("<text x='100' y='50' text-anchor='start'>Hello World</text>");
		List<Text> plain = runsOf("<text x='100' y='50'>Hello World</text>");

		assertEquals(100.0, anchored.get(0).getX(), TOLERANCE);
		assertEquals(100.0, plain.get(0).getX(), TOLERANCE);
	}

	@Test
	@DisplayName("text-anchor is applied to the whole chunk, not to each run")
	void textAnchorCoversEveryRunOfTheChunk() {
		List<Text> runs = runsOf("<text x='100' y='50' text-anchor='middle'>Hello <tspan>World</tspan></text>");

		double total = runs.stream().mapToDouble(run -> run.getLayoutBounds().getWidth()).sum();
		assertEquals(2, runs.size());
		assertEquals(100.0 - total / 2, runs.get(0).getX(), TOLERANCE);
		assertEquals(100.0 - total / 2 + runs.get(0).getLayoutBounds().getWidth(), runs.get(1).getX(), TOLERANCE);
	}

	@Test
	@DisplayName("an absolutely positioned run starts a chunk that is anchored on its own")
	void absolutePositionStartsANewAnchoredChunk() {
		List<Text> runs = runsOf(
				"<text x='100' y='50' text-anchor='middle'>Hello<tspan x='300' y='80'>World</tspan></text>");

		assertEquals(100.0 - runs.get(0).getLayoutBounds().getWidth() / 2, runs.get(0).getX(), TOLERANCE);
		assertEquals(300.0 - runs.get(1).getLayoutBounds().getWidth() / 2, runs.get(1).getX(), TOLERANCE);
	}

	@Test
	@DisplayName("text-anchor is read from a style declaration too")
	void textAnchorFromStyleApplies() {
		List<Text> runs = runsOf("<text x='100' y='50' style='text-anchor:middle'>Hello World</text>");

		Text run = runs.get(0);
		assertEquals(100.0 - run.getLayoutBounds().getWidth() / 2, run.getX(), TOLERANCE);
	}

	@Test
	@DisplayName("dominant-baseline moves the text origin")
	void dominantBaselineSetsTheTextOrigin() {
		assertEquals(VPos.CENTER, runsOf("<text x='0' y='0' dominant-baseline='middle'>Hi</text>").get(0)
				.getTextOrigin());
		assertEquals(VPos.TOP, runsOf("<text x='0' y='0' dominant-baseline='hanging'>Hi</text>").get(0)
				.getTextOrigin());
		assertEquals(VPos.BASELINE, runsOf("<text x='0' y='0'>Hi</text>").get(0).getTextOrigin());
	}

	@Test
	@DisplayName("baseline-shift raises a run without moving the ones after it")
	void baselineShiftRaisesOnlyItsOwnRun() {
		List<Text> runs = runsOf("<text x='0' y='50' font-size='20'>a<tspan baseline-shift='super'>b</tspan>c</text>");

		assertEquals(50.0, runs.get(0).getY(), TOLERANCE);
		assertEquals(40.0, runs.get(1).getY(), TOLERANCE);
		assertEquals(50.0, runs.get(2).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("a tspan that also wraps other tspans keeps its own offset")
	void mixedTspanKeepsItsOffset() {
		List<Text> runs = runsOf("<text x='10' y='20'><tspan dx='5'>AA<tspan dx='5'>BB</tspan></tspan></text>");

		assertEquals(15.0, runs.get(0).getX(), TOLERANCE);
		assertEquals(15.0 + runs.get(0).getLayoutBounds().getWidth() + 5.0, runs.get(1).getX(), TOLERANCE);
	}

	@Test
	@DisplayName("a dissolved tspan hands its absolute position on")
	void mixedTspanKeepsItsAbsolutePosition() {
		List<Text> runs = runsOf("<text x='10' y='20'><tspan x='60' y='80'>AA<tspan>BB</tspan></tspan></text>");

		assertEquals(60.0, runs.get(0).getX(), TOLERANCE);
		assertEquals(80.0, runs.get(0).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("the text element applies its own dx and dy")
	void textCarriesRelativeOffsets() {
		List<Text> runs = runsOf("<text x='10' y='20' dx='5' dy='7'>AA</text>");

		assertEquals(15.0, runs.get(0).getX(), TOLERANCE);
		assertEquals(27.0, runs.get(0).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("a list of coordinates positions the run by its first value")
	void coordinateListsUseTheirFirstValue() {
		List<Text> runs = runsOf("<text x='10 20 30' y='40,50'>AAA</text>");

		assertEquals(10.0, runs.get(0).getX(), TOLERANCE);
		assertEquals(40.0, runs.get(0).getY(), TOLERANCE);
	}

	@Test
	@DisplayName("a list of offsets shifts the run by its first value")
	void offsetListsUseTheirFirstValue() {
		List<Text> runs = runsOf("<text x='10' y='20'>AA<tspan dx='3 9 9'>BB</tspan></text>");

		assertEquals(10.0 + runs.get(0).getLayoutBounds().getWidth() + 3.0, runs.get(1).getX(), TOLERANCE);
	}

	private List<Text> runsOf(String body) {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg'>" + body + "</svg>");
		List<Text> runs = new ArrayList<>();
		collect(parser.getRoot(), runs);
		return runs;
	}

	private void collect(Node node, List<Text> target) {
		if (node instanceof Text text) {
			target.add(text);
		}
		if (node instanceof Parent parent) {
			for (Node child : parent.getChildrenUnmodifiable()) {
				collect(child, target);
			}
		}
	}
}
