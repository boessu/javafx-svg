package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

import ch.braincell.javafx.svg.SVGLoader;
import javafx.scene.paint.Paint;

public class SVGType {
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
		if (t.matches("url\\(#[A-Za-z][A-Za-z0-9\\-\\.]*\\)")) {
			return Paint.valueOf(SVGLoader.getPaintServer(t.substring(4, t.length() - 1)));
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
			case "in":
				result = result * 96;
				break;
			case "cm":
				result = result * 37.795;
				break;
			case "mm":
				result = result * 3.7795;
				break;
			case "pt":
				result = result * 1.3333;
				break;
			case "pc":
				result = result * 16;
				break;
			}
		}
		return result;
	};

	public static final Function<String, String> toCSS = css -> {
		if (css != null) {
			for (String[] replaceCSS : cssReplace) {
				css = css.replace(replaceCSS[0], replaceCSS[1]);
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
		}
		return css;
	};
}
