package ch.braincell.javafx.svg.attribute;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import ch.braincell.javafx.svg.loader.SVGLoader;

/**
 * SVG CSS attribute handler that converts SVG style attributes to JavaFX CSS properties.
 * 
 * This class provides the conversion logic for transforming SVG CSS style declarations
 * into JavaFX-compatible CSS property strings. It handles the mapping between SVG-specific
 * CSS property names and their JavaFX equivalents, along with special processing for
 * color values, opacity, and other SVG-specific features.
 * 
 * The conversion process includes:
 * <ul>
 *   <li>Mapping SVG property names to JavaFX property names</li>
 *   <li>Converting color values with opacity handling</li>
 *   <li>Processing special SVG attributes like text-decoration and text-anchor</li>
 *   <li>Handling gradient and pattern references through URL parsing</li>
 * </ul>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGCSS extends SVGFunctionAttribute<String> {

    /**
     * A mapping of SVG CSS properties to their JavaFX equivalents.
     * This map provides the translation between SVG and JavaFX property names.
     */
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

   /**
     * Constructs a new SVGCSS handler with the specified attribute name.
     * 
     * @param qName The name of the SVG CSS attribute (typically "style")
     */
    public SVGCSS(String qName) {
		super(qName, toString);
	}

   /**
     * Conversion function that transforms SVG CSS style strings to JavaFX CSS properties.
     * 
     * This function performs the following transformations:
     * <ol>
     *   <li>Splits the CSS string into individual property-value pairs</li>
     *   <li>Handles special cases for fill and stroke colors with opacity</li>
     *   <li>Maps SVG property names to JavaFX property names</li>
     *   <li>Processes special SVG attributes like text-decoration, text-anchor, etc.</li>     *   <li>Converts color values to hex format with alpha channel</li>
     *   <li>Handles gradient and pattern URL references</li>
     *   <li>Reconstructs the final CSS string in proper order</li>
     * </ol>
     * 
     * The function handles special SVG-to-JavaFX mappings:
     * <ul>
     *   <li>fill-opacity → -fx-fill-opacity</li>
     *   <li>stroke-opacity → -fx-stroke-opacity</li>
     *   <li>text-decoration → -fx-underline and -fx-strikethrough</li>
     *   <li>stroke-dasharray → -fx-stroke-dash-array</li>
     * </ul>
     * <p>
     * {@code text-anchor}, {@code dominant-baseline} and {@code baseline-shift} are
     * dropped here on purpose: they position text runs and are resolved during
     * layout, because no JavaFX CSS property expresses them on a Text node.
     * </p>
     */
	public static final Function<String, String> toString = css -> toCss(css, null, null, null);

	/**
	 * Converts an SVG style declaration into JavaFX CSS.
	 * 
	 * @param css The SVG style declaration
	 * @param inheritedColor The {@code color} property in scope, may be {@code null}
	 * @param baseFill The {@code fill} the element carries otherwise, may be {@code null}
	 * @param baseStroke The {@code stroke} the element carries otherwise, may be {@code null}
	 * @return The equivalent JavaFX CSS declaration
	 */
	private static String toCss(String css, String inheritedColor, String baseFill, String baseStroke) {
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

		// A 'color' declaration in the same rule wins over the one inherited from an ancestor.
		String currentColor = rawProps.containsKey("color") ? rawProps.remove("color") : inheritedColor;

		// 2. special cases: Fill & Stroke (Opacity)
		handlePaintAndOpacity(rawProps, resultProps, "fill", "-fx-fill", "fill-opacity", currentColor, baseFill,
				baseFill, baseStroke);
		handlePaintAndOpacity(rawProps, resultProps, "stroke", "-fx-stroke", "stroke-opacity", currentColor,
				baseStroke, baseFill, baseStroke);

		// 3. convert the rest of the keys with translation map
		for (Map.Entry<String, String> entry : rawProps.entrySet()) {
			String key = entry.getKey();
			if (key.equals("filter") || key.equals("display")) {
				continue;
			}
			String value = entry.getValue();
			value = (value == null) ? "" : value.trim();
			value = resolveInitialOrUnset(key, value, rawProps, baseFill, baseStroke);
			String targetKey = translationMap.getOrDefault(key, key);

			// special case text decoration
			switch (key) {
			case "text-decoration" -> {
				if (value.contains("underline"))
					resultProps.put("-fx-underline", "true");
				if (value.contains("line-through"))
					resultProps.put("-fx-strikethrough", "true");
			}
			case "text-anchor", "dominant-baseline", "baseline-shift" -> {
				// Positioning of text runs, resolved during layout. No JavaFX CSS property
				// expresses these on a Text node, so passing them on would only emit
				// declarations that are silently dropped or warned about.
			}
			// Replaces commas in -fx-stroke-dash-array values with spaces, as required by
			// JavaFX. Ensures stroke dash patterns are correctly parsed.
			case "stroke-dasharray" -> resultProps.put("-fx-stroke-dash-array", value.replace(',', ' '));

			default -> {
				// Fallback für Paint-Server in anderen Attributen
				String resolved = SVGPaint.resolveCurrentColor(value, currentColor);
				if (resolved.startsWith("url(#")) {
					resultProps.put(targetKey, SVGPaint.toCssPaint(resolved));
				} else {
					resultProps.put(targetKey, resolved);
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
	}

	@Override
	public String get(Map<String, String> attributes, String defaultValue) {
		String value = attributes.get(attributeName());
		if (isNone(attributes)) {
			return null;
		} else if (value != null) {
			return toCss(value, attributes.get("color"), attributes.get("fill"), attributes.get("stroke"));
		}
		return defaultValue;
	}

	/**
	 * Recomputes the style at the end of the document if it references a paint server that is
	 * not registered yet, mirroring {@link SVGPaint#resolveWhenComplete}.
	 * 
	 * @param attributes The attributes of the element being converted
	 * @param setter Receives the recomputed style once the whole document has been read
	 */
	public void resolveWhenComplete(Map<String, String> attributes, Consumer<String> setter) {
		String value = attributes.get(attributeName());
		if (value == null || !SVGPaint.hasUnresolvedReference(value)) {
			return;
		}
		String color = attributes.get("color");
		String baseFill = attributes.get("fill");
		String baseStroke = attributes.get("stroke");
		SVGLoader.deferPaintResolution(() -> setter.accept(toCss(value, color, baseFill, baseStroke)));
	}

    /**
     * Handles the conversion of SVG paint properties (fill/stroke) with their associated opacity.
     * 
     * This method processes both the main color property and its corresponding opacity property,
     * combining them into a single JavaFX-compatible color value.
     * 
     * @param source The original map of CSS properties
     * @param target The result map where converted properties are stored
     * @param svgKey The SVG property name (e.g., "fill", "stroke")
     * @param fxKey The corresponding JavaFX property name (e.g., "-fx-fill", "-fx-stroke")
     * @param opacityKey The associated opacity property name (e.g., "fill-opacity", "stroke-opacity")
     * @param currentColor The {@code color} property in scope, may be {@code null}
     * @param basePaint The paint the element carries otherwise, may be {@code null}
     */
	private static void handlePaintAndOpacity(Map<String, String> source, Map<String, String> target, String svgKey,
			String fxKey, String opacityKey, String currentColor, String basePaint, String baseFill, String baseStroke) {
		if (source.containsKey(svgKey) || source.containsKey(opacityKey)) {
			// An opacity on its own must not invent a paint: the element keeps the one it
			// has from its own attribute or from the ancestor it inherits from.
			String fallback = basePaint != null ? basePaint : svgKey.equals("fill") ? "black" : "none";
			String color = source.getOrDefault(svgKey, fallback);
			String opacity = source.get(opacityKey);

			color = resolveInitialOrUnset(svgKey, color, source, baseFill, baseStroke);
			if (opacity != null) {
				opacity = resolveInitialOrUnset(opacityKey, opacity, source, baseFill, baseStroke);
			}
			color = SVGPaint.resolveCurrentColor(color, currentColor);
			if (color.startsWith("url(#")) {
				target.put(fxKey, SVGPaint.toCssPaint(color));
			} else {
				target.put(fxKey, SVGColor.toHexColor.apply(color, opacity));
			}
			source.remove(svgKey);
			source.remove(opacityKey);
		}
	}

	private static String resolveInitialOrUnset(String key, String value, Map<String, String> properties,
			String baseFill, String baseStroke) {
		if (!"initial".equalsIgnoreCase(value) && !"unset".equalsIgnoreCase(value)) {
			return value;
		}
		if ("unset".equalsIgnoreCase(value)) {
			if ("fill".equals(key) && baseFill != null) {
				return baseFill;
			}
			if ("stroke".equals(key) && baseStroke != null) {
				return baseStroke;
			}
		}
		return switch (key) {
		case "color", "fill" -> "black";
		case "stroke" -> "none";
		case "fill-opacity", "stroke-opacity", "opacity" -> "1";
		case "fill-rule" -> "nonzero";
		case "stroke-width" -> "1";
		case "stroke-linecap" -> "butt";
		case "stroke-linejoin" -> "miter";
		case "stroke-dasharray" -> "none";
		case "font-weight", "font-style" -> "normal";
		case "text-anchor" -> "start";
		case "dominant-baseline" -> "auto";
		case "visibility" -> "visible";
		default -> value;
		};
	}

}
