package ch.braincell.javafx.svg.loader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ch.braincell.javafx.svg.attribute.SVGDouble;
import ch.braincell.javafx.svg.attribute.SVGDoubleList;
import ch.braincell.javafx.svg.attribute.SVGLength;
import ch.braincell.javafx.svg.define.Define;
import ch.braincell.javafx.svg.define.DefineHandler;
import ch.braincell.javafx.svg.loader.SVGVertices.Vertex;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.Shape;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

/**
 * Places the {@code <marker>} definitions referenced by a shape.
 * <p>
 * JavaFX has no equivalent concept, so every marker becomes an ordinary node of
 * its own, placed next to the shape it decorates and transformed onto the
 * vertex it belongs to.
 * </p>
 *
 * @author boessu
 * @since 1.0
 */
class MarkerHandler {

	private static final double DEFAULT_SIZE = 3.0;

	private final DefineHandler defineHandler;

	MarkerHandler(DefineHandler defineHandler) {
		this.defineHandler = defineHandler;
	}

	/**
	 * Tells whether a shape references any marker at all, so that the caller can
	 * skip the bookkeeping for the vast majority of shapes.
	 *
	 * @param attributes the attributes of the shape
	 * @return {@code true} if at least one marker property is present
	 */
	static boolean referencesMarkers(Map<String, String> attributes) {
		return attributes.containsKey("marker") || attributes.containsKey("marker-start")
				|| attributes.containsKey("marker-mid") || attributes.containsKey("marker-end");
	}

	/**
	 * Builds the marker instances of one shape.
	 *
	 * @param shape       the shape carrying the marker properties
	 * @param attributes  the attributes of the shape
	 * @param mouseEvents the handlers to attach to the created nodes
	 * @return the marker nodes, ready to be added to the scene graph
	 */
	List<Node> build(Shape shape, Map<String, String> attributes, MouseEventHandler mouseEvents) {
		String shorthand = referenceOf(attributes.get("marker"));
		String start = firstOf(referenceOf(attributes.get("marker-start")), shorthand);
		String mid = firstOf(referenceOf(attributes.get("marker-mid")), shorthand);
		String end = firstOf(referenceOf(attributes.get("marker-end")), shorthand);
		if (start == null && mid == null && end == null)
			return List.of();

		List<Vertex> vertices = SVGVertices.of(shape);
		List<Node> markers = new ArrayList<>();
		for (int i = 0; i < vertices.size(); i++) {
			boolean atStart = i == 0;
			String id = atStart ? start : i == vertices.size() - 1 ? end : mid;
			Node marker = instance(id, vertices.get(i), shape, atStart, mouseEvents);
			if (marker != null)
				markers.add(marker);
		}
		return markers;
	}

	private Node instance(String id, Vertex vertex, Shape shape, boolean atStart, MouseEventHandler mouseEvents) {
		if (id == null)
			return null;
		Define define = defineHandler.get(id);
		if (define == null || !"marker".equals(define.getElementName()))
			return null;
		Node content = defineHandler.inflate(define, mouseEvents);
		if (content == null)
			return null;

		Map<String, String> marker = define.getAttributes();
		double width = length(marker.get("markerWidth"), DEFAULT_SIZE);
		double height = length(marker.get("markerHeight"), DEFAULT_SIZE);
		double refX = length(marker.get("refX"), 0.0);
		double refY = length(marker.get("refY"), 0.0);

		double minX = 0.0;
		double minY = 0.0;
		double scaleX = 1.0;
		double scaleY = 1.0;
		List<Double> viewBox = new ArrayList<>(SVGDoubleList.toDoubleList.apply(marker.get("viewBox")));
		if (viewBox.size() == 4 && viewBox.get(2) > 0 && viewBox.get(3) > 0) {
			minX = viewBox.get(0);
			minY = viewBox.get(1);
			scaleX = width / viewBox.get(2);
			scaleY = height / viewBox.get(3);
		}

		// The default markerUnits ties the marker size to the stroke it decorates.
		double strokeScale = "userSpaceOnUse".equals(marker.get("markerUnits")) ? 1.0 : shape.getStrokeWidth();
		double angle = orientation(marker.get("orient"), vertex.angle(), atStart);

		Group holder = new Group(content);
		holder.getTransforms().addAll( //
				new Translate(vertex.x(), vertex.y()), //
				new Rotate(Math.toDegrees(angle)), //
				new Scale(strokeScale, strokeScale), //
				// refX/refY are given in viewBox units and must land on the vertex.
				new Translate(-(refX - minX) * scaleX, -(refY - minY) * scaleY), //
				new Scale(scaleX, scaleY), //
				new Translate(-minX, -minY));
		return holder;
	}

	private static double orientation(String orient, double vertexAngle, boolean atStart) {
		if (orient == null)
			return 0.0;
		String value = orient.trim();
		if (value.equals("auto"))
			return vertexAngle;
		if (value.equals("auto-start-reverse"))
			return atStart ? vertexAngle + Math.PI : vertexAngle;
		Double fixed = SVGDouble.toDouble.apply(value);
		return fixed == null ? 0.0 : Math.toRadians(fixed);
	}

	private static String referenceOf(String value) {
		if (value == null)
			return null;
		String trimmed = value.trim();
		if (!trimmed.startsWith("url(") || !trimmed.endsWith(")"))
			return null;
		String id = trimmed.substring(4, trimmed.length() - 1).trim();
		if (!id.startsWith("#"))
			return null;
		return id.substring(1).trim();
	}

	private static String firstOf(String value, String fallback) {
		return value != null ? value : fallback;
	}

	private static double length(String value, double fallback) {
		Double parsed = SVGLength.toDouble.apply(value);
		return parsed == null ? fallback : parsed;
	}
}
