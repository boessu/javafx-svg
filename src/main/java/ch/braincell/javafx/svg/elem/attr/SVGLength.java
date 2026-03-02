package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

public class SVGLength extends SVGNumber<Double> {

	public SVGLength(String qName) {
		super(qName, toDouble);
	}

	public static final Function<String, Double> toDouble = length -> {
		Double result = null;
		String unit = null;

		if (length != null) {
			if (Character.isDigit(length.charAt(length.length() - 1))) {
				result = Double.parseDouble(length);
			} else {
				result = Double.parseDouble(length.substring(0, length.length() - 2));
				unit = length.substring(length.length() - 2);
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
}
