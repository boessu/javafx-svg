package ch.braincell.javafx.svg.elem.attr;

import java.util.function.BiFunction;

import javafx.scene.paint.Color;

public class SVGColor extends SVGBiFunctionAttribute<String> {

	protected SVGColor(String qName, BiFunction<String, String, String> convert) {
		super(qName, toHexColor);
	}

	public static final BiFunction<String, String, String> toHexColor = (String colorStr, String opacityStr) -> {
		if (colorStr == null || colorStr.equalsIgnoreCase("none")) {
			return "transparent";
		}

		String cs = colorStr.trim();
		if (cs.startsWith("url(")) {
			return cs;
		}

		Color color;
		try {
			color = Color.web(cs);
		} catch (Exception e) {
			// Fallback for rgb(...) notation; otherwise default to black
			if (cs.startsWith("rgb(")) {
				try {
					String[] parts = cs.substring(4, cs.length() - 1).split(",");
					int r = Integer.parseInt(parts[0].trim());
					int g = Integer.parseInt(parts[1].trim());
					int b = Integer.parseInt(parts[2].trim());
					color = Color.rgb(r, g, b);
				} catch (Exception ex) {
					color = Color.BLACK;
				}
			} else {
				color = Color.BLACK;
			}
		}

		// Apply stop-opacity if present
		double alpha = parseOpacity(opacityStr, color.getOpacity());
		alpha = Math.max(0.0, Math.min(1.0, alpha));

		color = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

		int r = (int) Math.round(color.getRed() * 255);
		int g = (int) Math.round(color.getGreen() * 255);
		int b = (int) Math.round(color.getBlue() * 255);
		int a = (int) Math.round(color.getOpacity() * 255);

		return String.format("#%02x%02x%02x%02x", r, g, b, a);
	};

	private static double parseOpacity(String opacityStr, double defaultValue) {
		if (opacityStr == null || opacityStr.isBlank()) {
			return defaultValue;
		}
		try {
			String trimmed = opacityStr.trim();
			if (trimmed.endsWith("%")) {
				return Double.parseDouble(trimmed.substring(0, trimmed.length() - 1)) / 100.0;
			}
			return Double.parseDouble(trimmed);
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}
}
