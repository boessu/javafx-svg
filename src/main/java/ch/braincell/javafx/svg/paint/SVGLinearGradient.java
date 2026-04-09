package ch.braincell.javafx.svg.paint;

import java.util.Map;

import javafx.geometry.Point2D;

/**
 * Implementation class for SVG linear gradients. This class handles the
 * specific parsing and conversion of linear gradient definitions from SVG
 * format to CSS compatible gradient strings that can be used with JavaFX.
 * 
 * Linear gradients transition colors along a straight line between two points.
 * This implementation supports:
 * <ul>
 * <li>Specifying start and end points with x1, y1, x2, y2 attributes</li>
 * <li>Handling coordinate transformations through gradientTransform</li>
 * <li>Converting SVG coordinate systems to JavaFX compatible formats</li>
 * </ul>
 * 
 * The resulting CSS gradient string follows the format:
 * {@code linear-gradient(from x1 y1 to x2 y2, color1 offset1, color2 offset2, ...)}
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGLinearGradient extends SVGGradient {

	/**
	 * Constructs an SVGLinearGradient instance with the specified attributes.
	 * 
	 * @param attributes A map of attribute key-value pairs for the linear gradient
	 *                   element
	 */

	public SVGLinearGradient(Map<String, String> attributes) {
		super("linearGradient", attributes);
	}

	/**
	 * Generates the CSS gradient start syntax for a linear gradient. This method
	 * parses the x1, y1, x2, y2 coordinates and creates the appropriate CSS
	 * linear-gradient declaration.
	 * 
	 * @param attributes   The gradient attributes
	 * @param proportional Whether coordinates should be treated as proportional
	 * @return A StringBuilder containing the initial linear gradient syntax
	 */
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
				.append(formatCoord(p1.getY())).append(" to ").append(formatCoord(p2.getX())).append(" ")
				.append(formatCoord(p2.getY())).append(", ");
	}
}
