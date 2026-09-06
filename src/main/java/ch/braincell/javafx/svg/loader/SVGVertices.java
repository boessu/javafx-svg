package ch.braincell.javafx.svg.loader;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;

/**
 * Extracts the vertices a marker can be placed on, together with the direction
 * in which the outline travels through each of them.
 * <p>
 * JavaFX keeps the {@code d} attribute of an {@link SVGPath} as an opaque
 * string, so the path data has to be parsed a second time here. This copy only
 * feeds marker placement; the shape itself is still rendered by JavaFX, so a
 * gap in this parser can never damage the drawing.
 * </p>
 *
 * @author boessu
 * @since 1.0
 */
final class SVGVertices {

	private static final Pattern NUMBER = Pattern
			.compile("[+-]?(?:\\d*\\.\\d+|\\d+\\.?)(?:[eE][+-]?\\d+)?");

	private static final double EPSILON = 1e-9;

	/**
	 * @param angle direction of travel in radians; at an interior vertex this is
	 *              the bisector of the incoming and the outgoing direction
	 */
	record Vertex(double x, double y, double angle) {
	}

	private SVGVertices() {
	}

	/**
	 * Returns the vertices of a shape in document order, or an empty list for a
	 * shape that cannot carry markers.
	 *
	 * @param shape the shape to walk
	 * @return the vertices, first to last
	 */
	static List<Vertex> of(Shape shape) {
		Collector collector = new Collector();
		if (shape instanceof Line line) {
			collector.moveTo(line.getStartX(), line.getStartY());
			collector.lineTo(line.getEndX(), line.getEndY());
		} else if (shape instanceof Polygon polygon) {
			corners(collector, polygon.getPoints(), true);
		} else if (shape instanceof Polyline polyline) {
			corners(collector, polyline.getPoints(), false);
		} else if (shape instanceof SVGPath path) {
			walk(path.getContent(), collector);
		}
		return collector.vertices();
	}

	private static void corners(Collector collector, List<Double> points, boolean close) {
		if (points.size() < 2)
			return;
		collector.moveTo(points.get(0), points.get(1));
		for (int i = 2; i + 1 < points.size(); i += 2)
			collector.lineTo(points.get(i), points.get(i + 1));
		if (close)
			collector.lineTo(points.get(0), points.get(1));
	}

	private static void walk(String data, Collector collector) {
		if (data == null || data.isBlank())
			return;
		Reader reader = new Reader(data);
		char command = 0;
		char previous = 0;
		double x = 0;
		double y = 0;
		double subpathX = 0;
		double subpathY = 0;
		double controlX = 0;
		double controlY = 0;
		while (true) {
			reader.skipSeparators();
			if (!reader.hasMore())
				break;
			if (reader.atCommand())
				command = reader.readCommand();
			if (command == 0)
				break;
			boolean relative = Character.isLowerCase(command);
			double originX = relative ? x : 0;
			double originY = relative ? y : 0;
			switch (Character.toUpperCase(command)) {
			case 'M' -> {
				x = originX + reader.readNumber();
				y = originY + reader.readNumber();
				collector.moveTo(x, y);
				subpathX = x;
				subpathY = y;
				// A second coordinate pair after a moveto continues as a lineto.
				command = relative ? 'l' : 'L';
			}
			case 'L' -> {
				x = originX + reader.readNumber();
				y = originY + reader.readNumber();
				collector.lineTo(x, y);
			}
			case 'H' -> {
				x = originX + reader.readNumber();
				collector.lineTo(x, y);
			}
			case 'V' -> {
				y = originY + reader.readNumber();
				collector.lineTo(x, y);
			}
			case 'C' -> {
				double x1 = originX + reader.readNumber();
				double y1 = originY + reader.readNumber();
				double x2 = originX + reader.readNumber();
				double y2 = originY + reader.readNumber();
				double endX = originX + reader.readNumber();
				double endY = originY + reader.readNumber();
				collector.segment(endX, endY, cubicStart(x, y, x1, y1, x2, y2, endX, endY),
						cubicEnd(x, y, x1, y1, x2, y2, endX, endY));
				controlX = x2;
				controlY = y2;
				x = endX;
				y = endY;
			}
			case 'S' -> {
				boolean smooth = previous == 'C' || previous == 'S';
				double x1 = smooth ? 2 * x - controlX : x;
				double y1 = smooth ? 2 * y - controlY : y;
				double x2 = originX + reader.readNumber();
				double y2 = originY + reader.readNumber();
				double endX = originX + reader.readNumber();
				double endY = originY + reader.readNumber();
				collector.segment(endX, endY, cubicStart(x, y, x1, y1, x2, y2, endX, endY),
						cubicEnd(x, y, x1, y1, x2, y2, endX, endY));
				controlX = x2;
				controlY = y2;
				x = endX;
				y = endY;
			}
			case 'Q' -> {
				double x1 = originX + reader.readNumber();
				double y1 = originY + reader.readNumber();
				double endX = originX + reader.readNumber();
				double endY = originY + reader.readNumber();
				collector.segment(endX, endY, quadraticStart(x, y, x1, y1, endX, endY),
						quadraticEnd(x, y, x1, y1, endX, endY));
				controlX = x1;
				controlY = y1;
				x = endX;
				y = endY;
			}
			case 'T' -> {
				boolean smooth = previous == 'Q' || previous == 'T';
				double x1 = smooth ? 2 * x - controlX : x;
				double y1 = smooth ? 2 * y - controlY : y;
				double endX = originX + reader.readNumber();
				double endY = originY + reader.readNumber();
				collector.segment(endX, endY, quadraticStart(x, y, x1, y1, endX, endY),
						quadraticEnd(x, y, x1, y1, endX, endY));
				controlX = x1;
				controlY = y1;
				x = endX;
				y = endY;
			}
			case 'A' -> {
				double radiusX = reader.readNumber();
				double radiusY = reader.readNumber();
				double rotation = reader.readNumber();
				boolean largeArc = reader.readFlag();
				boolean sweep = reader.readFlag();
				double endX = originX + reader.readNumber();
				double endY = originY + reader.readNumber();
				double[] angles = arcAngles(x, y, radiusX, radiusY, rotation, largeArc, sweep, endX, endY);
				collector.segment(endX, endY, angles[0], angles[1]);
				x = endX;
				y = endY;
			}
			case 'Z' -> {
				collector.lineTo(subpathX, subpathY);
				x = subpathX;
				y = subpathY;
			}
			default -> {
				return; // unknown command, the rest cannot be trusted
			}
			}
			previous = Character.toUpperCase(command);
		}
	}

	private static double cubicStart(double x0, double y0, double x1, double y1, double x2, double y2, double x3,
			double y3) {
		if (apart(x0, y0, x1, y1))
			return Math.atan2(y1 - y0, x1 - x0);
		if (apart(x0, y0, x2, y2))
			return Math.atan2(y2 - y0, x2 - x0);
		return Math.atan2(y3 - y0, x3 - x0);
	}

	private static double cubicEnd(double x0, double y0, double x1, double y1, double x2, double y2, double x3,
			double y3) {
		if (apart(x2, y2, x3, y3))
			return Math.atan2(y3 - y2, x3 - x2);
		if (apart(x1, y1, x3, y3))
			return Math.atan2(y3 - y1, x3 - x1);
		return Math.atan2(y3 - y0, x3 - x0);
	}

	private static double quadraticStart(double x0, double y0, double x1, double y1, double x2, double y2) {
		return apart(x0, y0, x1, y1) ? Math.atan2(y1 - y0, x1 - x0) : Math.atan2(y2 - y0, x2 - x0);
	}

	private static double quadraticEnd(double x0, double y0, double x1, double y1, double x2, double y2) {
		return apart(x1, y1, x2, y2) ? Math.atan2(y2 - y1, x2 - x1) : Math.atan2(y2 - y0, x2 - x0);
	}

	private static boolean apart(double x0, double y0, double x1, double y1) {
		return Math.abs(x1 - x0) > EPSILON || Math.abs(y1 - y0) > EPSILON;
	}

	/**
	 * Converts an elliptical arc from the endpoint parameterisation SVG uses to the
	 * centre parameterisation, and returns the direction of travel at both ends.
	 *
	 * @return the tangent angle at the start and at the end of the arc
	 */
	private static double[] arcAngles(double x0, double y0, double radiusX, double radiusY, double rotation,
			boolean largeArc, boolean sweep, double x1, double y1) {
		double rx = Math.abs(radiusX);
		double ry = Math.abs(radiusY);
		if (rx < EPSILON || ry < EPSILON) {
			double straight = Math.atan2(y1 - y0, x1 - x0);
			return new double[] { straight, straight };
		}
		double phi = Math.toRadians(rotation);
		double cosPhi = Math.cos(phi);
		double sinPhi = Math.sin(phi);
		double halfDx = (x0 - x1) / 2;
		double halfDy = (y0 - y1) / 2;
		double rotatedX = cosPhi * halfDx + sinPhi * halfDy;
		double rotatedY = -sinPhi * halfDx + cosPhi * halfDy;
		double oversize = (rotatedX * rotatedX) / (rx * rx) + (rotatedY * rotatedY) / (ry * ry);
		if (oversize > 1) {
			double growth = Math.sqrt(oversize);
			rx *= growth;
			ry *= growth;
		}
		double numerator = rx * rx * ry * ry - rx * rx * rotatedY * rotatedY - ry * ry * rotatedX * rotatedX;
		double denominator = rx * rx * rotatedY * rotatedY + ry * ry * rotatedX * rotatedX;
		double factor = denominator < EPSILON ? 0 : Math.sqrt(Math.max(0, numerator / denominator));
		if (largeArc == sweep)
			factor = -factor;
		double centreX = factor * rx * rotatedY / ry;
		double centreY = -factor * ry * rotatedX / rx;
		double startAngle = Math.atan2((rotatedY - centreY) / ry, (rotatedX - centreX) / rx);
		double endAngle = Math.atan2((-rotatedY - centreY) / ry, (-rotatedX - centreX) / rx);
		double sweptAngle = endAngle - startAngle;
		if (!sweep && sweptAngle > 0)
			sweptAngle -= 2 * Math.PI;
		else if (sweep && sweptAngle < 0)
			sweptAngle += 2 * Math.PI;
		double direction = sweptAngle < 0 ? -1 : 1;
		return new double[] { tangent(rx, ry, cosPhi, sinPhi, startAngle, direction),
				tangent(rx, ry, cosPhi, sinPhi, startAngle + sweptAngle, direction) };
	}

	private static double tangent(double rx, double ry, double cosPhi, double sinPhi, double angle, double direction) {
		double dx = -rx * Math.sin(angle) * cosPhi - ry * Math.cos(angle) * sinPhi;
		double dy = -rx * Math.sin(angle) * sinPhi + ry * Math.cos(angle) * cosPhi;
		return Math.atan2(direction * dy, direction * dx);
	}

	/**
	 * Accumulates the points of an outline and the directions meeting in them.
	 */
	private static final class Collector {

		private static final class Point {
			private final double x;
			private final double y;
			private Double incoming;
			private Double outgoing;

			Point(double x, double y) {
				this.x = x;
				this.y = y;
			}
		}

		private final List<Point> points = new ArrayList<>();
		private double currentX;
		private double currentY;

		void moveTo(double x, double y) {
			points.add(new Point(x, y));
			currentX = x;
			currentY = y;
		}

		void lineTo(double x, double y) {
			double angle = Math.atan2(y - currentY, x - currentX);
			segment(x, y, angle, angle);
		}

		void segment(double x, double y, double startAngle, double endAngle) {
			if (points.isEmpty())
				moveTo(currentX, currentY);
			points.get(points.size() - 1).outgoing = startAngle;
			Point end = new Point(x, y);
			end.incoming = endAngle;
			points.add(end);
			currentX = x;
			currentY = y;
		}

		List<Vertex> vertices() {
			List<Vertex> result = new ArrayList<>(points.size());
			for (Point point : points)
				result.add(new Vertex(point.x, point.y, angleOf(point)));
			return result;
		}

		private static double angleOf(Point point) {
			if (point.incoming == null && point.outgoing == null)
				return 0.0;
			if (point.incoming == null)
				return point.outgoing;
			if (point.outgoing == null)
				return point.incoming;
			// Bisecting through the unit vectors keeps the wrap-around at PI harmless.
			return Math.atan2(Math.sin(point.incoming) + Math.sin(point.outgoing),
					Math.cos(point.incoming) + Math.cos(point.outgoing));
		}
	}

	/**
	 * Cursor over path data. Numbers may be separated by whitespace, by commas or
	 * by nothing at all, so a plain split cannot be used.
	 */
	private static final class Reader {

		private final String data;
		private final Matcher matcher;
		private int position;

		Reader(String data) {
			this.data = data;
			this.matcher = NUMBER.matcher(data);
		}

		void skipSeparators() {
			while (position < data.length()
					&& (Character.isWhitespace(data.charAt(position)) || data.charAt(position) == ','))
				position++;
		}

		boolean hasMore() {
			return position < data.length();
		}

		boolean atCommand() {
			return position < data.length() && Character.isLetter(data.charAt(position));
		}

		char readCommand() {
			return data.charAt(position++);
		}

		double readNumber() {
			skipSeparators();
			matcher.region(position, data.length());
			if (!matcher.lookingAt()) {
				position = data.length();
				return 0.0;
			}
			position = matcher.end();
			return Double.parseDouble(matcher.group());
		}

		/** Arc flags are single digits and may be written without any separator. */
		boolean readFlag() {
			skipSeparators();
			return hasMore() && data.charAt(position++) == '1';
		}
	}
}
