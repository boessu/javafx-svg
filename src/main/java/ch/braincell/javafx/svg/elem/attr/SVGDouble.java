package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

public class SVGDouble extends SVGNumber<Double> {

	public SVGDouble(String qName) {
		super(qName, toDouble);
	}
	
	public static final Function<String, Double> toDouble = doubleString -> {
		return doubleString != null ? Double.parseDouble(doubleString) : null;
	};

}
