package ch.braincell.javafx.svg.paint;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.xml.sax.Attributes;

import ch.braincell.javafx.svg.elem.attr.SVGTransform;
import ch.braincell.javafx.svg.elem.attr.SVGType;
import javafx.geometry.Point2D;
import javafx.scene.transform.Transform;

public abstract class SVGGradient {
	private StringBuilder Css;
	private final String Id;
	private final Attributes gradientAttributes;
	private final List<String> currentStops;
	private boolean proportional;
	private static Map<String, List<String>> gradientStops = new HashMap<>(); // TODO: there should be a better solution
																				// than this

	public SVGGradient(String qName, Attributes attributes) {
		Id = attributes.getValue("id");
		String gradientUnits = attributes.getValue("gradientUnits");
		String spreadMethod = attributes.getValue("spreadMethod");

		proportional = !"userSpaceOnUse".equalsIgnoreCase(gradientUnits);
		Css = startGradient(attributes, proportional);
		if (spreadMethod != null) {
			Css.append("repeat".equalsIgnoreCase(spreadMethod) ? "repeat, "
					: "reflect".equalsIgnoreCase(spreadMethod) ? "reflect, " : "");
		}
		this.gradientAttributes = attributes;
		currentStops = new ArrayList<>();
	}

	public void stop(Attributes stopAttributes) {
		String offset = stopAttributes.getValue("offset");

		// Prefer inline style if present
		String style = stopAttributes.getValue("style");
		String stopColor = extractStyleValue(style, "stop-color");
		String stopOpacity = extractStyleValue(style, "stop-opacity");

		// Fallback to individual attributes
		if (stopColor == null)
			stopColor = stopAttributes.getValue("stop-color");
		if (stopOpacity == null)
			stopOpacity = stopAttributes.getValue("stop-opacity");

		String color = SVGType.toHexColor.apply(stopColor, stopOpacity);
		currentStops.add(color + " " + offset);
	}

	public String end() {
		String href = gradientAttributes != null ? gradientAttributes.getValue("xlink:href") : null;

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

	public static void clear() {
		gradientStops.clear();
	}

	public String getId() {
		return Id;
	}

	protected String extractStyleValue(String style, String key) {
		if (style == null) {
			return null;
		}
		Pattern pattern = Pattern.compile("(?i)\\b" + Pattern.quote(key) + "\\b\\s*:\\s*([^;]+)");
		Matcher matcher = pattern.matcher(style);
		return matcher.find() ? matcher.group(1).trim() : null;
	}

	public Attributes getAttributes() {
		return gradientAttributes;
	}

	public List<String> getCurrentStops() {
		return currentStops;
	}

	protected double parseCoord(String value, double defaultValuePercent) {
		if (value == null || value.isEmpty())
			return proportional ? defaultValuePercent : 100 * defaultValuePercent;
		value = value.trim();
		try {
			if (value.endsWith("%")) {
				return Double.parseDouble(value.replace("%", "")) / 100.0;
			} else {
				double val = Double.parseDouble(value);
				return proportional ? val / 100.0 : val;
			}
		} catch (NumberFormatException e) {
			return 0.5;
		}
	}

	protected String formatCoord(double value) {
		return proportional ? String.format("%.1f%%", value * 100) : String.format("%.1fpx", value);
	}

	protected String formatRadius(String r, double defaultValuePercent) {
		if (r == null || r.isEmpty())
			return proportional ? String.format("%.1f%%", defaultValuePercent * 100) : String.format("%.1fpx", 100 * defaultValuePercent);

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

	protected Point2D applyGradientTransform(Attributes attributes, double x, double y) {
		String transformStr = attributes.getValue("gradientTransform");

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

	public void debugGradientCss(String label) {
		System.out.println("[" + label + "] Gradient ID: " + getId());
		System.out.println("[" + label + "] CSS: " + Css.toString());
		System.out.println("[" + label + "] Stops:");
		for (String stop : currentStops) {
			System.out.println("  → " + stop);
		}
	}

	public abstract StringBuilder startGradient(Attributes attributes, boolean proportional);
}