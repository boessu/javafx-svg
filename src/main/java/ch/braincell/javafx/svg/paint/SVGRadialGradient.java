package ch.braincell.javafx.svg.paint;

import java.util.Locale;
import java.util.Map;

import javafx.geometry.Point2D;

/**
 * Implementation class for SVG radial gradients. This class handles the
 * specific parsing and conversion of radial gradient definitions from SVG
 * format to CSS compatible gradient strings that can be used with JavaFX.
 * 
 * Radial gradients transition colors from a center point outward in a circular
 * pattern. This implementation supports:
 * <ul>
 * <li>Specifying center coordinates with cx, cy attributes</li>
 * <li>Defining the gradient radius with r attribute</li>
 * <li>Setting focal points with fx, fy attributes</li>
 * <li>Handling coordinate transformations through gradientTransform</li>
 * <li>Converting SVG coordinate systems to JavaFX compatible formats</li>
 * </ul>
 * 
 * The resulting CSS gradient string follows the format:
 * {@code radial-gradient(center x y, radius r, color1 offset1, color2 offset2, ...)}
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGRadialGradient extends SVGGradient {

	/**
	 * Constructs an SVGRadialGradient instance with the specified attributes.
	 * 
	 * @param attributes A map of attribute key-value pairs for the radial gradient
	 *                   element
	 */
	public SVGRadialGradient(Map<String, String> attributes) {
		super("radialGradient", attributes);
	}

	/**
	 * Generates the CSS gradient start syntax for a radial gradient. This method
	 * parses the center coordinates, focal points, and radius to create the
	 * appropriate CSS radial-gradient declaration.
	 * 
	 * @param attributes   The gradient attributes
	 * @param proportional Whether coordinates should be treated as proportional
	 * @return A StringBuilder containing the initial radial gradient syntax
	 */
	@Override
	public StringBuilder startGradient(Map<String, String> attributes, boolean proportional) {
		String cx = attributes.get("cx");
		String cy = attributes.get("cy");
		String r = attributes.get("r");
		String fx = attributes.get("fx");
		String fy = attributes.get("fy");

		double cxVal = parseCoord(cx, 0.5);
		double cyVal = parseCoord(cy, 0.5);
		double fxVal = fx != null ? parseCoord(fx, 0.5) : cxVal;
		double fyVal = fy != null ? parseCoord(fy, 0.5) : cyVal;

		// Apply gradientTransform using shared utility
		Point2D center = applyGradientTransform(attributes, cxVal, cyVal);
		Point2D focus = applyGradientTransform(attributes, fxVal, fyVal);

		StringBuilder currentCss = new StringBuilder("radial-gradient(");

		if (fx != null && fy != null && (!focus.equals(center))) {
			double angle = Math.toDegrees(Math.atan2(focus.getY() - center.getY(), focus.getX() - center.getX()));
			double dist = Math.hypot(focus.getX() - center.getX(), focus.getY() - center.getY());
			currentCss.append(
					String.format(Locale.ROOT, "focus-angle %.1fdeg, focus-distance %.1f%%, ", angle, dist * 100));
		}

		String radius = formatRadius(r, 0.5);
		currentCss.append("center ").append(formatCoord(center.getX())).append(" ").append(formatCoord(center.getY()))
				.append(", radius ").append(radius).append(", ");

		return currentCss;
	}
}
