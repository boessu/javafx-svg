package ch.braincell.javafx.svg.paint;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ch.braincell.javafx.svg.attribute.SVGColor;
import ch.braincell.javafx.svg.attribute.SVGLength;
import ch.braincell.javafx.svg.attribute.SVGTransform;
import javafx.geometry.Point2D;
import javafx.scene.transform.Transform;

/**
 * Abstract base class for SVG gradient implementations. This class provides
 * common functionality for handling gradient definitions in SVG files and
 * converting them into CSS-compatible gradient strings that can be used with
 * JavaFX.
 * 
 * SVG gradients are complex elements that define color transitions across a
 * shape. This abstract class handles:
 * <ul>
 * <li>Gradient coordinate parsing and transformation</li>
 * <li>Stop point processing for color transitions</li>
 * <li>Gradient attribute handling (spread methods, units)</li>
 * <li>Conversion of SVG gradient definitions to CSS format</li>
 * </ul>
 * 
 * Subclasses must implement the {@link #startGradient(Map, boolean)} method to
 * generate the appropriate CSS gradient syntax for their specific gradient
 * type.
 * 
 * @author boessu
 * @since 1.0
 */
public abstract class SVGGradient {
	private StringBuilder Css;
	private final String Id;
	private final Map<String, String> gradientAttributes;
	private final List<String> currentStops;
	private boolean proportional;
	private static Map<String, List<String>> gradientStops = new HashMap<>();

	/**
	 * Constructs an SVGGradient instance with the specified type and attributes.
	 * 
	 * @param qName      The qualified name of the gradient element
	 * @param attributes A map of attribute key-value pairs for the gradient element
	 */

	public SVGGradient(String qName, Map<String, String> attributes) {
		Id = attributes.get("id");
		String gradientUnits = attributes.get("gradientUnits");
		String spreadMethod = attributes.get("spreadMethod");

		proportional = !"userSpaceOnUse".equalsIgnoreCase(gradientUnits);
		Css = startGradient(attributes, proportional);
		if (spreadMethod != null) {
			Css.append("repeat".equalsIgnoreCase(spreadMethod) ? "repeat, "
					: "reflect".equalsIgnoreCase(spreadMethod) ? "reflect, " : "");
		}
		this.gradientAttributes = attributes;
		currentStops = new ArrayList<>();
	}

	/**
	 * Processes a stop point within the gradient definition. This method extracts
	 * color and opacity information from stop attributes and converts it to a
	 * CSS-compatible format.
	 * 
	 * @param stopAttributes A map of attribute key-value pairs for the stop element
	 */
	public void stop(Map<String, String> stopAttributes) {
		String offset = stopAttributes.get("offset");

		// Prefer inline style if present
		String style = stopAttributes.get("style");
		String stopColor = extractStyleValue(style, "stop-color");
		String stopOpacity = extractStyleValue(style, "stop-opacity");

		// Fallback to individual attributes
		if (stopColor == null)
			stopColor = stopAttributes.get("stop-color");
		if (stopOpacity == null)
			stopOpacity = stopAttributes.get("stop-opacity");

		String color = SVGColor.toHexColor.apply(stopColor, stopOpacity);
		currentStops.add(color + " " + offset);
	}

	/**
	 * Finalizes the gradient definition and returns the CSS string representation.
	 * This method processes inherited stops from referenced gradients and builds
	 * the complete CSS gradient string for use in JavaFX styling.
	 * 
	 * @return A CSS-compatible gradient string
	 */
	public String end() {
		String href = gradientAttributes != null ? gradientAttributes.get("xlink:href") : null;

		if (href != null && href.startsWith("#")) {
			String refId = href.substring(1);
			List<String> inheritedStops = gradientStops.get(refId);
			if (inheritedStops != null) {
				for (String stop : inheritedStops) {
					Css.append(stop).append(", ");
				}
			}
		}

		for (String stop : currentStops) {
			Css.append(stop).append(", ");
		}

		// remove last comma
		int lastComma = Css.lastIndexOf(", ");
		if (lastComma != -1)
			Css.delete(lastComma, Css.length());

		Css.append(")");

		gradientStops.put(Id, new ArrayList<>(currentStops));

		return Css.toString();
	}

	/**
	 * Clears all stored gradient stop information. This method should be called
	 * when cleaning up or resetting the gradient system.
	 */
	public static void clear() {
		gradientStops.clear();
	}

	/**
	 * Returns the ID of this gradient definition.
	 * 
	 * @return The gradient ID
	 */
	public String getId() {
		return Id;
	}

	/**
	 * Extracts a specific CSS property value from an inline style string.
	 * 
	 * @param style The inline style string
	 * @param key   The CSS property name to extract
	 * @return The value of the specified property, or null if not found
	 */
	protected String extractStyleValue(String style, String key) {
		if (style == null) {
			return null;
		}
		Pattern pattern = Pattern.compile("(?i)\\b" + Pattern.quote(key) + "\\b\\s*:\\s*([^;]+)");
		Matcher matcher = pattern.matcher(style);
		return matcher.find() ? matcher.group(1).trim() : null;
	}

	/**
	 * Returns the gradient attributes map.
	 * 
	 * @return The gradient attributes
	 */
	public Map<String, String> getAttributes() {
		return gradientAttributes;
	}

	/**
	 * Returns the current list of stop points for this gradient.
	 * 
	 * @return The list of stop points
	 */
	public List<String> getCurrentStops() {
		return currentStops;
	}

	/**
	 * Parses coordinate values from SVG attributes, handling both absolute and
	 * percentage values.
	 * 
	 * @param value               The coordinate value string
	 * @param defaultValuePercent The default value as a percentage
	 * @return The parsed coordinate value
	 */
	protected double parseCoord(String value, double defaultValuePercent) {
		if (value == null || value.isEmpty())
			return proportional ? defaultValuePercent : 100 * defaultValuePercent;

		value = value.trim();
		try {
			if (value.endsWith("%")) {
				return Double.parseDouble(value.replace("%", "")) / 100.0;
			} else {
				double px = SVGLength.toDouble.apply(value);
				return proportional ? px / 100.0 : px;
			}
		} catch (NumberFormatException e) {
			return 0.5;
		}
	}

	/**
	 * Formats coordinate values for CSS output.
	 * 
	 * @param value The coordinate value
	 * @return The formatted string representation
	 */
	protected String formatCoord(double value) {
		return proportional ? String.format("%.1f%%", value * 100) : String.format("%.1fpx", value);
	}

	/**
	 * Formats radius values for CSS output, handling both percentage and pixel
	 * units.
	 * 
	 * @param r                   The radius string
	 * @param defaultValuePercent The default value as a percentage
	 * @return The formatted radius string
	 */
	protected String formatRadius(String r, double defaultValuePercent) {
		if (r == null || r.isEmpty())
			return proportional ? String.format("%.1f%%", defaultValuePercent * 100)
					: String.format("%.1fpx", 100 * defaultValuePercent);

		r = r.trim();
		if (r.endsWith("%") || r.endsWith("px"))
			return r;

		try {
			double val = Double.parseDouble(r);
			return proportional ? String.format("%.1f%%", val) : String.format("%.1fpx", val);
		} catch (NumberFormatException e) {
			return proportional ? "100%" : "100px";
		}
	}

	/**
	 * Applies gradient transformation to coordinates.
	 * 
	 * @param attributes The element attributes containing transform information
	 * @param x          The x-coordinate
	 * @param y          The y-coordinate
	 * @return The transformed point
	 */
	protected Point2D applyGradientTransform(Map<String, String> attributes, double x, double y) {
		String transformStr = attributes.get("gradientTransform");

		if (transformStr == null || transformStr.isEmpty()) {
			return new Point2D(x, y);
		}

		Collection<Transform> transforms = SVGTransform.gradientTransform.get(attributes);

		Point2D point = new Point2D(x, y);
		for (Transform t : transforms) {
			point = t.transform(point);
		}
		return point;
	}

	/**
	 * Abstract method that must be implemented by subclasses to generate the CSS
	 * gradient start syntax.
	 * 
	 * @param attributes   The gradient attributes
	 * @param proportional Whether coordinates should be treated as proportional
	 * @return A StringBuilder containing the initial gradient syntax
	 */
	public abstract StringBuilder startGradient(Map<String, String> attributes, boolean proportional);
}