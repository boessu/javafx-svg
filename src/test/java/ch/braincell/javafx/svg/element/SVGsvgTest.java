package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.shape.Rectangle;

@DisplayName("SVG root element (viewBox and coordinate transformation) tests")
class SVGsvgTest {

	private final SVGParser parser = new SVGParser();

	private static final double TOLERANCE = 1e-9;

	@Test
	@DisplayName("a viewBox smaller than the viewport scales user coordinates up")
	void viewBoxScalesToViewport() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100' width='200' height='200'>"
				+ "<circle cx='50' cy='50' r='10' fill='green'/>"
				+ "</svg>";

		assertMapsTo(svgGroup(svg), 50, 50, 100, 100);
	}

	@Test
	@DisplayName("a viewBox origin offset moves that point to the viewport origin")
	void viewBoxOffsetTranslatesOrigin() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='10 20 100 100' width='100' height='100'>"
				+ "<rect x='10' y='10' width='50' height='50' fill='yellow'/>"
				+ "</svg>";

		assertMapsTo(svgGroup(svg), 10, 20, 0, 0);
	}

	@Test
	@DisplayName("a viewBox without width and height renders at its own scale")
	void viewBoxWithoutDimensionsIsUnscaled() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'>"
				+ "<rect x='10' y='10' width='80' height='80' fill='blue'/>"
				+ "</svg>";

		assertMapsTo(svgGroup(svg), 10, 10, 10, 10);
	}

	/** viewBox 100x50 into a 200x200 viewport: uniform scale 2, content 200x100. */
	private static final String NON_UNIFORM = "<svg xmlns='http://www.w3.org/2000/svg'"
			+ " viewBox='0 0 100 50' width='200' height='200'%s>"
			+ "<rect x='0' y='0' width='100' height='50' fill='orange'/>"
			+ "</svg>";

	@Test
	@DisplayName("by default a non-uniform viewBox scales uniformly and is centred")
	void nonUniformViewBoxIsScaledUniformlyAndCentred() {
		// xMidYMid meet: scale min(2,4)=2, vertical slack (200-100)/2 = 50.
		assertMapsTo(svgGroup(NON_UNIFORM.formatted("")), 10, 10, 20, 70);
	}

	@Test
	@DisplayName("preserveAspectRatio='none' scales each axis independently")
	void preserveAspectRatioNoneStretches() {
		assertMapsTo(svgGroup(NON_UNIFORM.formatted(" preserveAspectRatio='none'")), 10, 10, 20, 40);
	}

	@Test
	@DisplayName("xMinYMin aligns the scaled viewBox to the viewport origin")
	void xMinYMinDoesNotCentre() {
		assertMapsTo(svgGroup(NON_UNIFORM.formatted(" preserveAspectRatio='xMinYMin meet'")), 10, 10, 20, 20);
	}

	@Test
	@DisplayName("xMidYMax pushes the scaled viewBox to the bottom of the viewport")
	void xMidYMaxAlignsToBottom() {
		// The whole vertical slack of 100 goes above the content.
		assertMapsTo(svgGroup(NON_UNIFORM.formatted(" preserveAspectRatio='xMidYMax'")), 10, 10, 20, 120);
	}

	@Test
	@DisplayName("slice scales up to cover the viewport and overflows the other axis")
	void sliceCoversTheViewport() {
		// scale max(2,4)=4, content 400x200, horizontal overflow centred: (200-400)/2 = -100.
		assertMapsTo(svgGroup(NON_UNIFORM.formatted(" preserveAspectRatio='xMidYMid slice'")), 10, 10, -60, 40);
	}

	@Test
	@DisplayName("a malformed preserveAspectRatio falls back to the default alignment")
	void malformedPreserveAspectRatioUsesDefault() {
		assertMapsTo(svgGroup(NON_UNIFORM.formatted(" preserveAspectRatio='wobble'")), 10, 10, 20, 70);
	}

	@Test
	@DisplayName("a comma separated viewBox is accepted")
	void commaSeparatedViewBoxIsAccepted() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0,0,100,100' width='200' height='200'>"
				+ "<rect x='0' y='0' width='100' height='100' fill='teal'/>"
				+ "</svg>";

		assertMapsTo(svgGroup(svg), 50, 50, 100, 100);
	}

	@Test
	@DisplayName("a malformed viewBox is ignored rather than fatal")
	void malformedViewBoxIsIgnored() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 abc 100' width='200' height='200'>"
				+ "<rect x='0' y='0' width='10' height='10' fill='red'/>"
				+ "</svg>";

		Group group = assertDoesNotThrow(() -> svgGroup(svg));
		assertTrue(group.getTransforms().isEmpty(), "an unparsable viewBox should apply no transform");
		assertMapsTo(group, 10, 10, 10, 10);
	}

	@Test
	@DisplayName("width and height without a viewBox apply no transform")
	void dimensionsWithoutViewBoxApplyNoTransform() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' width='150' height='150'>"
				+ "<rect width='150' height='150' fill='teal'/>"
				+ "</svg>";

		Group group = svgGroup(svg);
		assertTrue(group.getTransforms().isEmpty());
		assertMapsTo(group, 10, 10, 10, 10);
	}

	@Test
	@DisplayName("shapes inside a viewBox are rendered")
	void viewBoxContentIsRendered() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'>"
				+ "<rect x='0' y='0' width='100' height='100' fill='orange'/>"
				+ "</svg>";

		assertFalse(svgGroup(svg).getChildren().isEmpty(), "the viewBox group should contain the rect");
	}

	@Test
	@DisplayName("a nested svg element parses without errors")
	void parsesNestedViewBox() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 200' width='400' height='400'>"
				+ "<svg viewBox='0 0 100 100' x='50' y='50' width='100' height='100'>"
				+ "  <circle cx='50' cy='50' r='20' fill='purple'/>"
				+ "</svg>"
				+ "</svg>";

		Group outer = assertDoesNotThrow(() -> svgGroup(svg));
		assertMapsTo(outer, 100, 100, 200, 200);
	}

	@Test
	@DisplayName("x and y offset a nested viewport in the parent's coordinate system")
	void nestedViewportIsOffsetByXY() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 200' width='200' height='200'>"
				+ "<svg viewBox='0 0 100 100' x='50' y='30' width='100' height='100'>"
				+ "  <circle cx='50' cy='50' r='20' fill='purple'/>"
				+ "</svg>"
				+ "</svg>";

		assertMapsTo(nestedSvgGroup(svg), 0, 0, 50, 30);
	}

	@Test
	@DisplayName("a nested viewport scales its own viewBox on top of the offset")
	void nestedViewportCombinesOffsetAndScale() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 200' width='200' height='200'>"
				+ "<svg viewBox='0 0 50 50' x='10' y='10' width='100' height='100'>"
				+ "  <circle cx='25' cy='25' r='5' fill='purple'/>"
				+ "</svg>"
				+ "</svg>";

		// viewBox 50 -> viewport 100 doubles the coordinates, then the offset shifts them.
		assertMapsTo(nestedSvgGroup(svg), 25, 25, 60, 60);
	}

	@Test
	@DisplayName("x and y are ignored on the outermost svg element")
	void outermostViewportIgnoresXY() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100' width='100' height='100'"
				+ " x='40' y='40'>"
				+ "<rect width='10' height='10' fill='orange'/>"
				+ "</svg>";

		assertMapsTo(svgGroup(svg), 0, 0, 0, 0);
	}

	@Test
	@DisplayName("a nested viewport clips its content to the viewBox it maps")
	void nestedViewportClipsToItsViewBox() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 200' width='200' height='200'>"
				+ "<svg viewBox='0 0 100 100' x='10' y='10' width='50' height='50'>"
				+ "  <circle cx='50' cy='50' r='200' fill='purple'/>"
				+ "</svg>"
				+ "</svg>";

		assertClip(nestedSvgGroup(svg), 0, 0, 100, 100);
	}

	@Test
	@DisplayName("a nested viewport without a viewBox clips to its own width and height")
	void nestedViewportWithoutViewBoxClipsToSize() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 200' width='200' height='200'>"
				+ "<svg x='10' y='10' width='40' height='30'>"
				+ "  <rect width='500' height='500' fill='purple'/>"
				+ "</svg>"
				+ "</svg>";

		assertClip(nestedSvgGroup(svg), 0, 0, 40, 30);
	}

	@Test
	@DisplayName("slice overflow is trimmed by the viewport clip")
	void sliceOverflowIsClipped() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 200' width='200' height='200'>"
				+ "<svg viewBox='0 0 100 50' width='200' height='200' preserveAspectRatio='xMidYMid slice'>"
				+ "  <rect width='100' height='50' fill='purple'/>"
				+ "</svg>"
				+ "</svg>";

		// scale 4 and a centred horizontal overflow leave only the middle 50 user units visible.
		assertClip(nestedSvgGroup(svg), 25, 0, 50, 50);
	}

	@Test
	@DisplayName("the outermost viewport clips to its viewBox")
	void outermostViewportIsClipped() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100' width='100' height='100'>"
				+ "<rect width='10' height='10' fill='orange'/>"
				+ "</svg>";

		assertClip(svgGroup(svg), 0, 0, 100, 100);
	}

	@Test
	@DisplayName("a percentage size leaves the outermost viewport unclipped")
	void percentageSizedRootIsNotClipped() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' width='100%' height='100%'>"
				+ "<rect width='10' height='10' fill='orange'/>"
				+ "</svg>";

		assertNull(svgGroup(svg).getClip(), "a percentage refers to a containing block we do not have");
	}

	@Test
	@DisplayName("a percentage size falls back to the viewBox for the clip")
	void percentageSizedRootClipsToViewBox() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 40 30' width='100%' height='100%'>"
				+ "<rect width='10' height='10' fill='orange'/>"
				+ "</svg>";

		assertClip(svgGroup(svg), 0, 0, 40, 30);
	}

	@Test
	@DisplayName("a root without size or viewBox is not clipped")
	void unsizedRootIsNotClipped() {
		String svg = "<svg xmlns='http://www.w3.org/2000/svg'>"
				+ "<rect width='10' height='10' fill='orange'/>"
				+ "</svg>";

		assertNull(svgGroup(svg).getClip(), "an unsized viewport has no bounds to clip to");
	}

	/** @return the Group created for the {@code <svg>} nested inside the outermost one. */
	private Group nestedSvgGroup(String svg) {
		Group outer = svgGroup(svg);
		assertFalse(outer.getChildren().isEmpty(), "the outer <svg> should contain the nested one");
		return assertInstanceOf(Group.class, outer.getChildren().get(0));
	}

	/** @return the Group created for the outermost {@code <svg>} element. */
	private Group svgGroup(String svg) {
		parser.parse(svg);
		Group root = parser.getRoot();
		assertFalse(root.getChildren().isEmpty(), "root should contain the <svg> group");
		return assertInstanceOf(Group.class, root.getChildren().get(0));
	}

	private static void assertMapsTo(Group group, double localX, double localY, double x, double y) {
		Point2D mapped = group.localToParent(localX, localY);
		assertEquals(x, mapped.getX(), TOLERANCE, "x of " + mapped);
		assertEquals(y, mapped.getY(), TOLERANCE, "y of " + mapped);
	}

	/** Asserts the viewport clip, whose bounds are in the group's own user space. */
	private static void assertClip(Group group, double x, double y, double width, double height) {
		Rectangle clip = assertInstanceOf(Rectangle.class, group.getClip(), "viewport should be clipped");
		assertEquals(x, clip.getX(), TOLERANCE, "clip x");
		assertEquals(y, clip.getY(), TOLERANCE, "clip y");
		assertEquals(width, clip.getWidth(), TOLERANCE, "clip width");
		assertEquals(height, clip.getHeight(), TOLERANCE, "clip height");
	}
}
