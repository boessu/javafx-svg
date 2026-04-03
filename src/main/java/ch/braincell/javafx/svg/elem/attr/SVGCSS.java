package ch.braincell.javafx.svg.elem.attr;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import ch.braincell.javafx.svg.loader.SVGLoader;

public class SVGCSS extends SVGFunctionAttribute<String> {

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

	public SVGCSS(String qName) {
		super(qName, toString);
	}

	public static final Function<String, String> toString = css -> {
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
			value = (value == null) ? "" : value.trim();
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

		if (result.isBlank()) {
			return "";
		}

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
				target.put(fxKey, SVGColor.toHexColor.apply(color, opacity));
			}
			source.remove(svgKey);
			source.remove(opacityKey);
		}
	}

}
