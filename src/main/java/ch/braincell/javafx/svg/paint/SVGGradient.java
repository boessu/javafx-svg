package ch.braincell.javafx.svg.paint;

import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.xml.sax.Attributes;

import ch.braincell.javafx.svg.elem.attr.SVGTransform;
import javafx.geometry.Point2D;
import javafx.scene.transform.Transform;

public abstract class SVGGradient {
	private StringBuilder Css;
	private final String Id;
	private final Attributes gradientAttributes;
	private final List<String> currentStops;
	private static Map<String, List<String>> gradientStops = new HashMap<>(); // TODO: there should be a better solution
																				// than this

	public SVGGradient(String qName, Attributes attributes) {
		Id = attributes.getValue("id");
		Css = startGradient(attributes);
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

		String color = toHex(stopColor, stopOpacity);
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

	protected String toHex(String colorStr, String opacityStr) {
		if (colorStr == null || colorStr.isEmpty()) {
			return "#000000ff";
		}

		Color color;
		try {
			// If colorStr includes alpha (e.g., rgba or #rrggbbaa), parse it directly
			color = Color.web(colorStr);
		} catch (Exception e) {
			// Fallback for rgb(...) or named colors
			try {
				if (colorStr.startsWith("rgb(")) {
					String[] parts = colorStr.substring(4, colorStr.length() - 1).split(",");
					int r = Integer.parseInt(parts[0].trim());
					int g = Integer.parseInt(parts[1].trim());
					int b = Integer.parseInt(parts[2].trim());
					color = Color.rgb(r, g, b);
				} else {
					color = Color.web(colorStr); // handles named colors like "red"
				}
			} catch (Exception ex) {
				color = Color.BLACK;
			}
		}

		// Apply stop-opacity if present
		double alpha = color.getOpacity(); // default from parsed color
		if (opacityStr != null && !opacityStr.isEmpty()) {
			try {
				alpha = Double.parseDouble(opacityStr);
			} catch (NumberFormatException ignored) {
			}
		}

		color = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

		int r = (int) Math.round(color.getRed() * 255);
		int g = (int) Math.round(color.getGreen() * 255);
		int b = (int) Math.round(color.getBlue() * 255);
		int a = (int) Math.round(color.getOpacity() * 255);

		return String.format("#%02x%02x%02x%02x", r, g, b, a);
	}

	public Attributes getAttributes() {
		return gradientAttributes;
	}

	public List<String> getCurrentStops() {
		return currentStops;
	}

	protected double parseCoord(String value, boolean proportional) {
		if (value == null || value.isEmpty())
			return 0.5;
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

	private String formatPercent(double value) {
		return String.format("%.1f%%", value * 100);
	}

	protected String formatCoord(double value, boolean proportional) {
		return proportional ? formatPercent(value) : String.format("%.1fpx", value);
	}

	protected String formatRadius(String r, boolean proportional) {
		if (r == null || r.isEmpty())
			return proportional ? "100%" : "100px";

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

	public abstract StringBuilder startGradient(Attributes attributes);
}