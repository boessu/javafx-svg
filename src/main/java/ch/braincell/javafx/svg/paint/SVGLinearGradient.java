package ch.braincell.javafx.svg.paint;

import org.xml.sax.Attributes;

import javafx.geometry.Point2D;

public class SVGLinearGradient extends SVGGradient {
	public SVGLinearGradient(Attributes attributes) {
		super("linearGradient", attributes);
	}

	@Override
	public StringBuilder startGradient(Attributes attributes) {
		String x1 = attributes.getValue("x1");
		String y1 = attributes.getValue("y1");
		String x2 = attributes.getValue("x2");
		String y2 = attributes.getValue("y2");
		String gradientUnits = attributes.getValue("gradientUnits");

		boolean proportional = !"userSpaceOnUse".equalsIgnoreCase(gradientUnits);

		double x1Val = parseCoord(x1, proportional);
		double y1Val = parseCoord(y1, proportional);
		double x2Val = parseCoord(x2, proportional);
		double y2Val = parseCoord(y2, proportional);

		// Apply transform if present
		Point2D p1 = applyGradientTransform(attributes, x1Val, y1Val);
		Point2D p2 = applyGradientTransform(attributes, x2Val, y2Val);

		return new StringBuilder("linear-gradient(from ").append(formatCoord(p1.getX(), proportional)).append(" ")
				.append(formatCoord(p1.getY(), proportional)).append(" to ")
				.append(formatCoord(p2.getX(), proportional)).append(" ").append(formatCoord(p2.getY(), proportional))
				.append(", ");
	}
}
