package ch.braincell.javafx.svg.paint;

import org.xml.sax.Attributes;

import javafx.geometry.Point2D;

public class SVGRadialGradient extends SVGGradient {

	public SVGRadialGradient(Attributes attributes) {
		super("radialGradient", attributes);
	}

	@Override
	public StringBuilder startGradient(Attributes attributes) {
		String cx = attributes.getValue("cx");
		String cy = attributes.getValue("cy");
		String r = attributes.getValue("r");
		String fx = attributes.getValue("fx");
		String fy = attributes.getValue("fy");
		String spreadMethod = attributes.getValue("spreadMethod");
		String gradientUnits = attributes.getValue("gradientUnits");

		boolean proportional = !"userSpaceOnUse".equalsIgnoreCase(gradientUnits);

		double cxVal = parseCoord(cx, proportional);
		double cyVal = parseCoord(cy, proportional);
		double fxVal = fx != null ? parseCoord(fx, proportional) : cxVal;
		double fyVal = fy != null ? parseCoord(fy, proportional) : cyVal;

		// Apply gradientTransform using shared utility
		Point2D center = applyGradientTransform(attributes, cxVal, cyVal);
		Point2D focus = applyGradientTransform(attributes, fxVal, fyVal);

		StringBuilder currentCss = new StringBuilder("radial-gradient(");

		if (fx != null && fy != null && (!focus.equals(center))) {
			double angle = Math.toDegrees(Math.atan2(focus.getY() - center.getY(), focus.getX() - center.getX()));
			double dist = Math.hypot(focus.getX() - center.getX(), focus.getY() - center.getY());
			currentCss.append(String.format("focus-angle %.1fdeg, focus-distance %.1f%%, ", angle, dist * 100));
		}

		String radius = formatRadius(r, proportional);
		currentCss.append("center ").append(formatCoord(center.getX(), proportional)).append(" ").append(formatCoord(center.getY(), proportional))
				.append(", radius ").append(radius).append(", ");

		if (spreadMethod != null) {
			currentCss.append("repeat".equalsIgnoreCase(spreadMethod) ? "repeat, "
					: "reflect".equalsIgnoreCase(spreadMethod) ? "reflect, " : "");
		}

		return currentCss;
	}
}
