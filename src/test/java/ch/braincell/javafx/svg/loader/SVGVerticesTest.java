package ch.braincell.javafx.svg.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.loader.SVGVertices.Vertex;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.SVGPath;

@DisplayName("marker vertex extraction")
class SVGVerticesTest {

	private static final double TOLERANCE = 1e-6;

	@Test
	@DisplayName("a line yields both endpoints and its direction")
	void lineHasTwoVertices() {
		Line line = new Line(0, 0, 10, 0);

		List<Vertex> vertices = SVGVertices.of(line);

		assertEquals(2, vertices.size());
		assertVertex(0, 0, 0, vertices.get(0));
		assertVertex(10, 0, 0, vertices.get(1));
	}

	@Test
	@DisplayName("an interior vertex points along the bisector of both segments")
	void interiorVertexBisects() {
		Polyline polyline = new Polyline();
		polyline.getPoints().addAll(0.0, 0.0, 10.0, 0.0, 10.0, 10.0);

		List<Vertex> vertices = SVGVertices.of(polyline);

		assertEquals(3, vertices.size());
		// Arriving at 0 rad and leaving at PI/2 rad.
		assertEquals(Math.PI / 4, vertices.get(1).angle(), TOLERANCE);
	}

	@Test
	@DisplayName("a polygon comes back to its first point")
	void polygonCloses() {
		Polygon polygon = new Polygon(0, 0, 10, 0, 10, 10);

		List<Vertex> vertices = SVGVertices.of(polygon);

		assertEquals(4, vertices.size());
		assertEquals(0.0, vertices.get(3).x(), TOLERANCE);
		assertEquals(0.0, vertices.get(3).y(), TOLERANCE);
	}

	@Test
	@DisplayName("path linetos are followed, including the shorthand forms")
	void pathLinesAreWalked() {
		List<Vertex> vertices = SVGVertices.of(path("M0,0 L10,0 V10 H0 Z"));

		assertEquals(5, vertices.size());
		assertEquals(10.0, vertices.get(1).x(), TOLERANCE);
		assertEquals(10.0, vertices.get(2).y(), TOLERANCE);
		assertEquals(0.0, vertices.get(3).x(), TOLERANCE);
		assertEquals(0.0, vertices.get(4).y(), TOLERANCE);
	}

	@Test
	@DisplayName("a repeated coordinate pair after a moveto continues as a lineto")
	void impliedLinetoAfterMoveto() {
		List<Vertex> vertices = SVGVertices.of(path("M0,0 10,0 20,0"));

		assertEquals(3, vertices.size());
		assertEquals(20.0, vertices.get(2).x(), TOLERANCE);
	}

	@Test
	@DisplayName("relative commands accumulate")
	void relativeCommandsAccumulate() {
		List<Vertex> vertices = SVGVertices.of(path("m5,5 l10,0 l0,10"));

		assertEquals(3, vertices.size());
		assertEquals(15.0, vertices.get(1).x(), TOLERANCE);
		assertEquals(15.0, vertices.get(2).y(), TOLERANCE);
	}

	@Test
	@DisplayName("a cubic curve is entered and left along its control points")
	void cubicTangents() {
		List<Vertex> vertices = SVGVertices.of(path("M0,0 C0,10 10,10 10,0"));

		assertEquals(2, vertices.size());
		assertEquals(Math.PI / 2, vertices.get(0).angle(), TOLERANCE);
		assertEquals(-Math.PI / 2, vertices.get(1).angle(), TOLERANCE);
	}

	@Test
	@DisplayName("a quarter arc is entered and left tangentially")
	void arcTangents() {
		// Quarter of a circle around the origin, from (10,0) to (0,10).
		List<Vertex> vertices = SVGVertices.of(path("M10,0 A10,10 0 0 1 0,10"));

		assertEquals(2, vertices.size());
		assertEquals(Math.PI / 2, vertices.get(0).angle(), TOLERANCE);
		assertEquals(Math.PI, vertices.get(1).angle(), TOLERANCE);
	}

	@Test
	@DisplayName("arc flags are read even when nothing separates them")
	void arcFlagsWithoutSeparators() {
		List<Vertex> vertices = SVGVertices.of(path("M10,0A10,10 0 010,10"));

		assertEquals(2, vertices.size());
		assertEquals(0.0, vertices.get(1).x(), TOLERANCE);
		assertEquals(10.0, vertices.get(1).y(), TOLERANCE);
	}

	@Test
	@DisplayName("a shape that cannot carry markers yields nothing")
	void unsupportedShapeIsEmpty() {
		assertEquals(List.of(), SVGVertices.of(new javafx.scene.shape.Circle(5)));
	}

	private static SVGPath path(String content) {
		SVGPath path = new SVGPath();
		path.setContent(content);
		return path;
	}

	private static void assertVertex(double x, double y, double angle, Vertex vertex) {
		assertEquals(x, vertex.x(), TOLERANCE);
		assertEquals(y, vertex.y(), TOLERANCE);
		assertEquals(angle, vertex.angle(), TOLERANCE);
	}
}
