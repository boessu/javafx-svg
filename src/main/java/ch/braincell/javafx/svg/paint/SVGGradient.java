package ch.braincell.javafx.svg.paint;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.xml.sax.Attributes;

public abstract class SVGGradient {
	
	private StringBuilder Css;
	private final String Id;
	private final Attributes gradientAttributes;
	private final List<String> currentStops;
	private static Map<String, List<String>> gradientStops = new HashMap<>();
	
	public SVGGradient(String qName, Attributes attributes) {
		Id = attributes.getValue("id");
		Css = startGradient(attributes);
		this.gradientAttributes = attributes;
		currentStops = new ArrayList<>();
	}
	
	private String getAttrString(Attributes attributes) {
		StringBuilder result = new StringBuilder();
		for (int i=0 ; i < attributes.getLength() ; i++) {
			result.append(attributes.getQName(i)).append(" = ").append(attributes.getValue(i)).append(";");
		}
		
		return result.toString();
	}
	
	public void stop(Attributes stopAttributes) {
		String offset = stopAttributes.getValue("offset");
		String style = stopAttributes.getValue("style");
		String stopColor = extractStyleValue(style, "stop-color");
		String stopOpacity = extractStyleValue(style, "stop-opacity");

		if (stopColor == null) stopColor = stopAttributes.getValue("stop-color");
		if (stopOpacity == null) stopOpacity = stopAttributes.getValue("stop-opacity");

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

	private String toHex(String colorStr, String opacityStr) {
		if (colorStr == null) {
			return "#000000";
		}

		Color color;
		try {
			if (colorStr.startsWith("rgb(")) {
				String[] parts = colorStr.substring(4, colorStr.length() - 1).split(",");
				int r = Integer.parseInt(parts[0].trim());
				int g = Integer.parseInt(parts[1].trim());
				int b = Integer.parseInt(parts[2].trim());
				color = new Color(r, g, b);
			} else {
				color = Color.decode(colorStr);
			}
		} catch (Exception e) {
			color = Color.BLACK;
		}

		int alpha = 255;
		if (opacityStr != null) {
			try {
				alpha = (int) (Double.parseDouble(opacityStr) * 255);
			} catch (NumberFormatException ignored) {
			}
		}

		return String.format("#%02x%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}

	public Attributes getAttributes() {
	    return gradientAttributes;
	}

	public List<String> getCurrentStops() {
	    return currentStops;
	}
	
	public abstract StringBuilder startGradient(Attributes attributes);
}
