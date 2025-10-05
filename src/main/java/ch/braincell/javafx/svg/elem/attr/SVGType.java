package ch.braincell.javafx.svg.elem.attr;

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
			{ "stroke-dasharray:", "-fx-stroke-dash-array:" }, // the commas should be replaced by space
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
	public static final Function<String, Double> toDouble = t -> t != null ? Double.parseDouble(t) : null;
	public static final Function<String, Double> lengthToDouble = fpString -> {
		Double result = null;
		String unit = null;

		if (fpString != null) {
			if (fpString.matches("[+|-]? [[0-9]+|[0-9]*\".\"[0-9]+]")) {
				result = Double.parseDouble(fpString);
			} else {
				result = Double.parseDouble(fpString.substring(0, fpString.length() - 2));
				unit = fpString.substring(fpString.length() - 2);
			}

			switch (unit) {
			case "in" -> result = result * 96;
			case "cm" -> result = result * 37.795;
			case "mm" -> result = result * 3.7795;
			case "pt" -> result = result * 1.3333;
			case "pc" -> result = result * 16;
			}
		}
		return result;
	};

	public static final Function<String, String> toCSS = css -> {
		if (css != null && !css.isBlank()) {
			for (String[] replaceCSS : cssReplace) {
				if (css.indexOf(replaceCSS[0]) == 0) {
					css = css.replaceFirst(replaceCSS[0], replaceCSS[1]);
				} else if (css.indexOf(replaceCSS[0]) > 0) {
					css = css.replaceFirst(";[\\s]*" + replaceCSS[0], ";" + replaceCSS[1]);
				}
			}
			int strokeDashArray = css.indexOf("-fx-stroke-dash-array:");
			if (strokeDashArray != -1) {
				// -fx-stroke-dash-array: --> the commas should be replaced by space
				int strokeDashArrayEnd = css.substring(strokeDashArray).indexOf(';');
				strokeDashArrayEnd = strokeDashArrayEnd == -1 ? css.length() : strokeDashArrayEnd + strokeDashArray;
				css = css.substring(0, strokeDashArray)
						+ css.substring(strokeDashArray, strokeDashArrayEnd).replace(',', ' ')
						+ css.substring(strokeDashArrayEnd);
			}
			// TODO: Text-align start center end justify vs. -fx-text-alignment [ left |
			// center | right | justify ]

			// translate linearGradient and radialGradient SVG references into gradients
			// within JavaFX CSS.
			Matcher matcher = urlPattern.matcher(css);
			while (matcher.find()) {
				String url = matcher.group(0);
				String reference = matcher.group(1);
				String painter = SVGLoader.getPaintServer(reference);
				painter = painter == null ? "none" : painter;
				css = css.replace(url, painter);
			}
		}
		return css;
	};
}
