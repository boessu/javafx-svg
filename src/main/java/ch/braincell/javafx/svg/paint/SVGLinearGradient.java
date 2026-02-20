package ch.braincell.javafx.svg.paint;

import java.util.Map;

import javafx.geometry.Point2D;

public class SVGLinearGradient extends SVGGradient {
	public SVGLinearGradient(Map<String, String> attributes) {
		super("linearGradient", attributes);
	}

	@Override
	public StringBuilder startGradient(Map<String, String> attributes, boolean proportional) {
		String x1 = attributes.get("x1");
		String y1 = attributes.get("y1");
		String x2 = attributes.get("x2");
		String y2 = attributes.get("y2");

		double x1Val = parseCoord(x1, 0.0);
		double y1Val = parseCoord(y1, 0.0);
		double x2Val = parseCoord(x2, 1.0);
		double y2Val = parseCoord(y2, 0.0);

		// Apply transform if present
		Point2D p1 = applyGradientTransform(attributes, x1Val, y1Val);
		Point2D p2 = applyGradientTransform(attributes, x2Val, y2Val);

		return new StringBuilder("linear-gradient(from ").append(formatCoord(p1.getX())).append(" ")
				.append(formatCoord(p1.getY())).append(" to ")
				.append(formatCoord(p2.getX())).append(" ").append(formatCoord(p2.getY()))
				.append(", ");
	}
}
