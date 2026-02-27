package ch.braincell.javafx.svg.elem.attr;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import ch.braincell.javafx.svg.loader.SVGLoader;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

public class SVGType {

	private final static Pattern urlPattern = Pattern.compile("url\\(#([_a-zA-Z0-9\\-\\.]+)\\)");

	private static final Map<String, String> translationMap;

	static {
		Map<String, String> tempMap = new HashMap<>();
//		{ "background-image:", "-fx-background-image:" }, //
		tempMap.put("background-color", "-fx-background-color");
		tempMap.put("background-position", "-fx-background-position");
		tempMap.put("background-repeat", "-fx-background-repeat");
		tempMap.put("background-size", "-fx-background-size");
		tempMap.put("border-color", "-fx-border-color");
		tempMap.put("border-image-repeat", "-fx-border-image-repeat");
		tempMap.put("border-image-slice", "-fx-border-image-slice");
//		{ "border-image-source:", "-fx-border-image-source:" }, //
		tempMap.put("border-image-width", "-fx-border-image-width");
		tempMap.put("border-radius", "-fx-border-radius");
		tempMap.put("border-style", "-fx-border-style");
		tempMap.put("border-width", "-fx-border-width");
		tempMap.put("padding", "-fx-padding");
		tempMap.put("opacity", "-fx-opacity");
		tempMap.put("stroke-width", "-fx-stroke-width");
		tempMap.put("stroke-dashoffset", "-fx-stroke-dash-offset");
		tempMap.put("stroke-linecap", "-fx-stroke-line-cap");
		tempMap.put("stroke-linejoin", "-fx-stroke-line-join");
		tempMap.put("stroke-miterlimit", "-fx-stroke-miter-limit");
		tempMap.put("background-blend-mode", "-fx-blend-mode");
		tempMap.put("mix-blend-mode", "-fx-blend-mode");
		tempMap.put("cursor", "-fx-cursor");
		tempMap.put("rotate", "-fx-rotate");
		tempMap.put("font-family", "-fx-font-family");
		tempMap.put("font-size", "-fx-font-size");
		tempMap.put("font-style", "-fx-font-style");
		tempMap.put("font-weight", "-fx-font-weight");

		// create unmodifiable map (secure & performance)
		translationMap = Collections.unmodifiableMap(tempMap);
	}

	public static final Function<String, Paint> toPaint = t -> {
		if (urlPattern.matcher(t).matches()) {
			// cut out "id" in url(#id)
			return Paint.valueOf(SVGLoader.getPaintServer(t.substring(5, t.length() - 1)));
		}
		return Paint.valueOf(t);
	};
	public static final Function<String, String> toString = t -> t != null ? t : null;
	public static final Function<String, Collection<String>> toStringList = t -> {
		if (t != null && !t.isBlank()) {
			return List.of(t.split("\\s+"));
		}
		return List.of();
	};
	public static final Function<String, Double> toDouble = t -> t != null ? Double.parseDouble(t) : null;
	public static final Function<String, Double> lengthToDouble = fpString -> {
		Double result = null;
		String unit = null;

		if (fpString != null) {
			if (Character.isDigit(fpString.charAt(fpString.length() - 1))) {
				result = Double.parseDouble(fpString);
			} else {
				result = Double.parseDouble(fpString.substring(0, fpString.length() - 2));
				unit = fpString.substring(fpString.length() - 2);
				switch (unit) {
				case "in" -> result = result * 96;
				case "cm" -> result = result * 37.795;
				case "mm" -> result = result * 3.7795;
				case "pt" -> result = result * 1.3333;
				case "pc" -> result = result * 16;
				}
			}
		}
		return result;
	};

	public static final BiFunction<String, Double, Double> relativeToDouble = (fpString, fpReference) -> {
		Double result = null;
		String unit = null;

		if (fpString != null) {
			if (fpString.matches("[+-]?((\\d+(\\.\\d*)?)|(\\.\\d+))([eE][+-]?\\d+)?")) {
				result = Double.parseDouble(fpString);
			} else {
				if (fpString.charAt(fpString.length() - 1) == '%') {
					result = Double.parseDouble(fpString.substring(0, fpString.length() - 1));
					result = result * fpReference / 100;
				} else {
					result = Double.parseDouble(fpString.substring(0, fpString.length() - 2));
					unit = fpString.substring(fpString.length() - 2);

					switch (unit) {
					case "in" -> result = result * 96;
					case "cm" -> result = result * 37.795;
					case "mm" -> result = result * 3.7795;
					case "pt" -> result = result * 1.3333;
					case "pc" -> result = result * 16;
					case "em" -> result = result * fpReference;
					case "ex" -> result = result * fpReference;
					}
				}
			}
		}
		return result;
	};

	public static final BiFunction<String, String, String> toHexColor = (String colorStr, String opacityStr) -> {
		if (colorStr == null || colorStr.equalsIgnoreCase("none")) {
			return "transparent";
		}

		if (colorStr.startsWith("url(")) {
			return colorStr;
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
		double alpha = parseOpacity(opacityStr, color.getOpacity());
		alpha = Math.max(0.0, Math.min(1.0, alpha));

		color = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

		int r = (int) Math.round(color.getRed() * 255);
		int g = (int) Math.round(color.getGreen() * 255);
		int b = (int) Math.round(color.getBlue() * 255);
		int a = (int) Math.round(color.getOpacity() * 255);

		return String.format("#%02x%02x%02x%02x", r, g, b, a);
	};

	public static final Function<String, String> toCSS = css -> {
		if (css == null || css.isBlank())
			return css;

		// 1. split into Map (e.g. "fill:red;opacity:0.5" -> {fill=red, opacity=0.5})
		Map<String, String> rawProps = new LinkedHashMap<>();
		for (String part : css.split(";")) {
			String[] kv = part.split(":", 2);
			if (kv.length == 2) {
				rawProps.put(kv[0].trim(), kv[1].trim());
			}
		}

		Map<String, String> resultProps = new LinkedHashMap<>();

		// 2. special cases: Fill & Stroke (Opacity)
		handlePaintAndOpacity(rawProps, resultProps, "fill", "-fx-fill", "fill-opacity");
		handlePaintAndOpacity(rawProps, resultProps, "stroke", "-fx-stroke", "stroke-opacity");

		// 3. convert the rest of the keys with translation map
		for (Map.Entry<String, String> entry : rawProps.entrySet()) {
			String key = entry.getKey();
			String value = entry.getValue();
			String targetKey = translationMap.getOrDefault(key, key);

			// special case text decoration
			switch (key) {
			case "text-decoration" -> {
				if (value.contains("underline"))
					resultProps.put("-fx-underline", "true");
				if (value.contains("line-through"))
					resultProps.put("-fx-strikethrough", "true");
			}
			// Normalizes SVG text-anchor values to JavaFX -fx-text-alignment equivalents.
			// SVG uses 'start', 'middle', 'end'; JavaFX expects 'left', 'center', 'right'.
			case "text-anchor" -> resultProps.put("-fx-text-alignment",
					value.replace("start", "left").replace("middle", "center").replace("end", "right"));
			// Converts SVG dominant-baseline values to approximate JavaFX -fx-alignment
			// values. This is a best-effort mapping for vertical alignment in layout
			// containers.
			case "dominant-baseline" -> resultProps.put("-fx-alignment",
					value.replace("auto", "center").replace("middle", "center").replace("central", "center")
							.replace("text-after-edge", "bottom").replace("text-before-edge", "top")
							.replace("hanging", "top").replace("alphabetic", "baseline")
							.replace("ideographic", "baseline"));
			// Replaces commas in -fx-stroke-dash-array values with spaces, as required by
			// JavaFX. Ensures stroke dash patterns are correctly parsed.
			case "stroke-dasharray" -> resultProps.put("-fx-stroke-dash-array", value.replace(',', ' '));

			// Translates SVG baseline-shift values (e.g. 'super', 'sub') to JavaFX vertical
			// translation. Approximates superscript/subscript using -fx-translate-y.
			case "baseline-shift" ->
				resultProps.put("-fx-translate-y", value.replace("super", "-0.5em").replace("sub", "0.5em"));
			default -> {
				// Fallback für Paint-Server in anderen Attributen
				if (value.startsWith("url(#")) {
					String id = value.substring(5, value.length() - 1);
					String painter = SVGLoader.getPaintServer(id);
					resultProps.put(targetKey, painter != null ? painter : "none");
				} else {
					resultProps.put(targetKey, value);
				}
			}
			}
		}

		// 4. back to css string in the correct order.
		String result = resultProps.entrySet().stream().map(e -> e.getKey() + ": " + e.getValue())
				.collect(Collectors.joining("; "));

		return result + ";";
	};

	private static void handlePaintAndOpacity(Map<String, String> source, Map<String, String> target, String svgKey,
            String fxKey, String opacityKey) {
        if (source.containsKey(svgKey) || source.containsKey(opacityKey)) {
            String color = source.getOrDefault(svgKey, svgKey.equals("fill") ? "black" : "none");
            String opacity = source.get(opacityKey);

            if (color.startsWith("url(#")) {
                String id = color.substring(5, color.length() - 1);
                String painter = SVGLoader.getPaintServer(id);
                target.put(fxKey, painter != null ? painter : "none");
            } else {
                target.put(fxKey, toHexColor.apply(color, opacity));
            }
            source.remove(svgKey);
            source.remove(opacityKey);
        }
    }
	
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
