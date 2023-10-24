package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

import ch.braincell.javafx.svg.SVGLoader;
import javafx.scene.paint.Paint;

public class SVGType {
	public static final Function<String, Paint> toPaint = t -> {
		if (t.matches("url\\(#[A-Za-z][A-Za-z0-9\\-\\.]*\\)")) {
			return Paint.valueOf(SVGLoader.getPaintServer(t.substring(4, t.length()-1)));
		}
		return Paint.valueOf(t);
	};
	public static final Function<String, String> toString = t -> t != null ? t : null;
	public static final Function<String, Double> toDouble = t -> t != null ? Double.parseDouble(t) : null;
	public static final Function<String, String> toCSS = t -> {
		if (t != null) {
			t = t.replace("opacity:", "-fx-opacity");
			t = t.replace("stroke:", "-fx-stroke:");
			t = t.replace("stroke-width:", "-fx-stroke-width:");
			t = t.replace("stroke-dasharray:", "-fx-stroke-dash-array:");
			
		}
		return t;
	};
	
}
