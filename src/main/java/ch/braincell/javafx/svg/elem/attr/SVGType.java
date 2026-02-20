package ch.braincell.javafx.svg.elem.attr;

import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ch.braincell.javafx.svg.SVGLoader;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

public class SVGType {

	private final static Pattern urlPattern = Pattern.compile("url\\(#([_a-zA-Z0-9\\-\\.]+)\\)");

	private static final String[][] cssReplace = { //
//			{ "background-image:", "-fx-background-image:" }, //
			{ "dominant-baseline:", "-fx-alignment:" }, // approximate vertical alignment
			{ "baseline-shift:", "-fx-translate-y:" }, // simulate baseline shift with vertical translation
			{ "background-color:", "-fx-background-color:" }, //
			{ "background-position:", "-fx-background-position:" }, //
			{ "background-repeat:", "-fx-background-repeat:" }, //
			{ "background-size:", "-fx-background-size:" }, //
			{ "border-color:", "-fx-border-color:" }, //
			{ "border-image-repeat:", "-fx-border-image-repeat:" }, //
			{ "border-image-slice:", "-fx-border-image-slice:" }, //
//			{ "border-image-source:", "-fx-border-image-source:" }, //
			{ "border-image-width:", "-fx-border-image-width:" }, //
			{ "border-radius:", "-fx-border-radius:" }, //
			{ "border-style:", "-fx-border-style:" }, //
			{ "border-width:", "-fx-border-width:" }, //
			{ "padding:", "-fx-padding:" }, //
			{ "opacity:", "-fx-opacity:" }, //
			{ "stroke:", "-fx-stroke:" }, //
			{ "stroke-width:", "-fx-stroke-width:" }, //
//			{ "stroke-opacity:", "-fx-stroke-opacity:" }, //
			{ "stroke-dasharray:", "-fx-stroke-dash-array:" }, // SVG to JavaFX stroke dash array
			{ "stroke-dashoffset:", "-fx-stroke-dash-offset:" }, //
			{ "stroke-linecap:", "-fx-stroke-line-cap:" }, //
			{ "stroke-linejoin:", "-fx-stroke-line-join:" }, //
			{ "stroke-miterlimit:", "-fx-stroke-miter-limit:" }, //
			{ "background-blend-mode:", "-fx-blend-mode:" }, //
			{ "mix-blend-mode:", "-fx-blend-mode:" }, //
			{ "cursor:", "-fx-cursor:" }, //
			{ "rotate:", "-fx-rotate:" }, //
			{ "font:", "-fx-font:" }, //
			{ "font-family:", "-fx-font-family:" }, //
			{ "font-size:", "-fx-font-size:" }, //
			{ "font-style:", "-fx-font-style:" }, //
			{ "font-weight:", "-fx-font-weight:" }, //
			{ "text-anchor:", "-fx-text-alignment:" }, // SVG to JavaFX text alignment
			{ "text-decoration: underline", "-fx-underline: true" },
			{ "text-decoration: line-through", "-fx-strikethrough: true" },
			{ "fill:", "-fx-fill:" } //
	};

	public static final Function<String, Paint> toPaint = t -> {
		if (urlPattern.matcher(t).matches()) {
			// cut out "id" in url(#id)
			return Paint.valueOf(SVGLoader.getPaintServer(t.substring(5, t.length() - 1)));
		}
		return Paint.valueOf(t);
	};
	public static final Function<String, String> toString = t -> t != null ? t : null;
	public static final Function<String, Collection<String>> toStringList = t -> {
		if (t != null &&  !t.isBlank()) {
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

	public static final Function<String, String> toCSS = css -> {
		if (css == null || css.isBlank())
			return css;

		for (String[] replaceCSS : cssReplace) {
			if (css.startsWith(replaceCSS[0])) {
				css = css.replaceFirst(replaceCSS[0], replaceCSS[1]);
			} else if (css.contains(replaceCSS[0])) {
				css = css.replaceFirst(";[\\s]*" + replaceCSS[0], ";" + replaceCSS[1]);
			}
		}

		css = normalizeStrokeDashArray(css);
		css = normalizeTextAlignment(css);
		css = normalizeDominantBaseline(css);
		css = normalizeBaselineShift(css);
		css = resolvePaintServerReferences(css);

		return css;
	};

	public static final BiFunction<String, String, String> toHexColor = (String colorStr, String opacityStr) -> {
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
	};

	/**
	 * Normalizes SVG text-anchor values to JavaFX -fx-text-alignment equivalents.
	 * SVG uses 'start', 'middle', 'end'; JavaFX expects 'left', 'center', 'right'.
	 *
	 * @param css the CSS string to transform
	 * @return the updated CSS string with normalized text alignment
	 */
	private static String normalizeTextAlignment(String css) {
		int index = css.indexOf("-fx-text-alignment:");
		if (index == -1)
			return css;

		int end = css.indexOf(';', index);
		end = end == -1 ? css.length() : end;

		String original = css.substring(index, end);
		String normalized = original.replace("start", "left").replace("middle", "center").replace("end", "right");

		return css.substring(0, index) + normalized + css.substring(end);
	}

	/**
	 * Converts SVG dominant-baseline values to approximate JavaFX -fx-alignment
	 * values. This is a best-effort mapping for vertical alignment in layout
	 * containers.
	 *
	 * @param css the CSS string to transform
	 * @return the updated CSS string with normalized vertical alignment
	 */
	private static String normalizeDominantBaseline(String css) {
		int index = css.indexOf("-fx-alignment:");
		if (index == -1)
			return css;

		int end = css.indexOf(';', index);
		end = end == -1 ? css.length() : end;

		String original = css.substring(index, end);
		String normalized = original.replace("auto", "center").replace("middle", "center").replace("central", "center")
				.replace("text-after-edge", "bottom").replace("text-before-edge", "top").replace("hanging", "top")
				.replace("alphabetic", "baseline").replace("ideographic", "baseline");

		return css.substring(0, index) + normalized + css.substring(end);
	}

	/**
	 * Translates SVG baseline-shift values (e.g. 'super', 'sub') to JavaFX vertical
	 * translation. Approximates superscript/subscript using -fx-translate-y.
	 *
	 * @param css the CSS string to transform
	 * @return the updated CSS string with simulated baseline shift
	 */
	private static String normalizeBaselineShift(String css) {
		int index = css.indexOf("-fx-translate-y:");
		if (index == -1)
			return css;

		int end = css.indexOf(';', index);
		end = end == -1 ? css.length() : end;

		String original = css.substring(index, end);
		String normalized = original.replace("super", "-0.5em").replace("sub", "0.5em");

		return css.substring(0, index) + normalized + css.substring(end);
	}

	/**
	 * Replaces commas in -fx-stroke-dash-array values with spaces, as required by
	 * JavaFX. Ensures stroke dash patterns are correctly parsed.
	 *
	 * @param css the CSS string to transform
	 * @return the updated CSS string with corrected dash array formatting
	 */
	private static String normalizeStrokeDashArray(String css) {
		int index = css.indexOf("-fx-stroke-dash-array:");
		if (index == -1)
			return css;

		int end = css.substring(index).indexOf(';');
		end = end == -1 ? css.length() : end + index;

		String replaced = css.substring(index, end).replace(',', ' ');
		return css.substring(0, index) + replaced + css.substring(end);
	}

	/**
	 * Resolves SVG paint server references (e.g. url(#id)) to actual gradient or
	 * paint definitions. Replaces url(...) with the resolved paint string from
	 * SVGLoader.
	 *
	 * @param css the CSS string to transform
	 * @return the updated CSS string with resolved paint references
	 */
	private static String resolvePaintServerReferences(String css) {
		Matcher matcher = urlPattern.matcher(css);
		while (matcher.find()) {
			String url = matcher.group(0);
			String reference = matcher.group(1);
			String painter = SVGLoader.getPaintServer(reference);
			painter = painter == null ? "none" : painter;
			css = css.replace(url, painter);
		}
		return css;
	}
}
