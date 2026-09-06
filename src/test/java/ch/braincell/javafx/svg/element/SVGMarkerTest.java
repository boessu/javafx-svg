package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.Node;

@DisplayName("<marker> tests")
class SVGMarkerTest {

	private static final double TOLERANCE = 1e-6;

	/** An arrow whose reference point sits in its middle, so it is easy to locate. */
	private static final String ARROW = "<defs><marker id='a' markerWidth='10' markerHeight='10' "
			+ "refX='5' refY='5' orient='auto'><circle cx='5' cy='5' r='5'/></marker></defs>";

	private final SVGParser parser = new SVGParser();

	@Test
	@DisplayName("a shape without marker properties gains no extra node")
	void shapeWithoutMarkersIsUntouched() {
		assertEquals(1, contentOf(ARROW + "<line x1='0' y1='0' x2='10' y2='0'/>").size());
	}

	@Test
	@DisplayName("marker-start and marker-end are placed on both ends of a line")
	void markersSitOnBothEnds() {
		List<Node> markers = markersOf(
				ARROW + "<line x1='10' y1='20' x2='110' y2='20' marker-start='url(#a)' marker-end='url(#a)'/>");

		assertEquals(2, markers.size());
		assertPoint(10, 20, referencePointOf(markers.get(0)));
		assertPoint(110, 20, referencePointOf(markers.get(1)));
	}

	@Test
	@DisplayName("marker-mid is placed on the interior vertices only")
	void markerMidSitsOnInteriorVertices() {
		List<Node> markers = markersOf(
				ARROW + "<polyline points='0,0 50,0 50,50' marker-mid='url(#a)'/>");

		assertEquals(1, markers.size());
		assertPoint(50, 0, referencePointOf(markers.get(0)));
	}

	@Test
	@DisplayName("orient auto turns the marker into the direction of travel")
	void orientAutoRotatesTheMarker() {
		List<Node> markers = markersOf(
				ARROW + "<line x1='10' y1='20' x2='10' y2='120' marker-start='url(#a)'/>");

		// The line runs downwards, so the marker's own x axis has to point down too.
		Node marker = markers.get(0);
		Point2D reference = referencePointOf(marker);
		Point2D alongMarker = marker.localToParent(6, 5);
		assertPoint(reference.getX(), reference.getY() + 1, alongMarker);
	}

	@Test
	@DisplayName("a fixed orient angle ignores the direction of travel")
	void fixedOrientIgnoresTheDirection() {
		List<Node> markers = markersOf("<defs><marker id='b' refX='0' refY='0' orient='0'>"
				+ "<circle r='1'/></marker></defs>"
				+ "<line x1='0' y1='0' x2='0' y2='100' marker-start='url(#b)'/>");

		assertPoint(1, 0, markers.get(0).localToParent(1, 0));
	}

	@Test
	@DisplayName("markers scale with the stroke width by default")
	void markersScaleWithTheStrokeWidth() {
		List<Node> markers = markersOf(ARROW
				+ "<line x1='0' y1='0' x2='100' y2='0' stroke-width='3' marker-start='url(#a)'/>");

		assertPoint(3, 0, markers.get(0).localToParent(6, 5));
	}

	@Test
	@DisplayName("markerUnits userSpaceOnUse keeps the marker independent of the stroke")
	void userSpaceOnUseIgnoresTheStrokeWidth() {
		List<Node> markers = markersOf("<defs><marker id='b' refX='0' refY='0' markerUnits='userSpaceOnUse'>"
				+ "<circle r='1'/></marker></defs>"
				+ "<line x1='0' y1='0' x2='100' y2='0' stroke-width='3' marker-start='url(#b)'/>");

		assertPoint(1, 0, markers.get(0).localToParent(1, 0));
	}

	@Test
	@DisplayName("a viewBox scales the marker content into the marker size")
	void viewBoxScalesTheContent() {
		List<Node> markers = markersOf("<defs><marker id='b' viewBox='0 0 10 10' markerWidth='20' markerHeight='20' "
				+ "refX='0' refY='0' markerUnits='userSpaceOnUse'><circle r='1'/></marker></defs>"
				+ "<line x1='0' y1='0' x2='100' y2='0' marker-start='url(#b)'/>");

		// The viewBox is half the marker size, so content distances double.
		assertPoint(2, 0, markers.get(0).localToParent(1, 0));
	}

	@Test
	@DisplayName("markers work on a path and follow its vertices")
	void markersFollowAPath() {
		List<Node> markers = markersOf(ARROW
				+ "<path d='M0,0 L40,0 L40,40' marker-start='url(#a)' marker-mid='url(#a)' marker-end='url(#a)'/>");

		assertEquals(3, markers.size());
		assertPoint(0, 0, referencePointOf(markers.get(0)));
		assertPoint(40, 0, referencePointOf(markers.get(1)));
		assertPoint(40, 40, referencePointOf(markers.get(2)));
	}

	@Test
	@DisplayName("a marker defined after the shape is still resolved")
	void markerDefinedLaterIsResolved() {
		List<Node> markers = markersOf("<line x1='10' y1='20' x2='110' y2='20' marker-start='url(#a)'/>" + ARROW);

		assertEquals(1, markers.size());
		assertPoint(10, 20, referencePointOf(markers.get(0)));
	}

	@Test
	@DisplayName("each vertex gets its own copy of the marker content")
	void everyVertexGetsItsOwnCopy() {
		List<Node> markers = markersOf(
				ARROW + "<line x1='0' y1='0' x2='10' y2='0' marker-start='url(#a)' marker-end='url(#a)'/>");

		Node first = ((Group) markers.get(0)).getChildren().get(0);
		Node second = ((Group) markers.get(1)).getChildren().get(0);
		assertNotSame(first, second);
	}

	@Test
	@DisplayName("the marker shorthand covers all three positions")
	void shorthandCoversEveryPosition() {
		assertEquals(3, markersOf(ARROW + "<polyline points='0,0 10,0 20,0' marker='url(#a)'/>").size());
	}

	@Test
	@DisplayName("a reference that names no marker is ignored")
	void danglingReferenceIsIgnored() {
		assertEquals(0, markersOf(ARROW + "<line x1='0' y1='0' x2='10' y2='0' marker-start='url(#nope)'/>").size());
	}

	@Test
	@DisplayName("markers are drawn above the shape they decorate")
	void markersAreDrawnAboveTheShape() {
		List<Node> content = contentOf(ARROW + "<line x1='0' y1='0' x2='10' y2='0' marker-start='url(#a)'/>");

		assertEquals(2, content.size());
		assertTrue(content.get(0) instanceof javafx.scene.shape.Line);
	}

	/** The reference point of a marker has to land exactly on its vertex. */
	private Point2D referencePointOf(Node marker) {
		return marker.localToParent(5, 5);
	}

	private List<Node> markersOf(String body) {
		List<Node> content = contentOf(body);
		return ((Group) content.get(content.size() - 1)).getChildren();
	}

	private List<Node> contentOf(String body) {
		parser.parse("<svg xmlns='http://www.w3.org/2000/svg'>" + body + "</svg>");
		Group svg = (Group) parser.getRoot().getChildren().get(0);
		return List.copyOf(svg.getChildrenUnmodifiable());
	}

	private static void assertPoint(double x, double y, Point2D actual) {
		assertEquals(x, actual.getX(), TOLERANCE);
		assertEquals(y, actual.getY(), TOLERANCE);
	}
}
