package ch.braincell.javafx.svg.elem.attr;

import java.util.function.BiFunction;

public class SVGRelative extends SVGBiFunctionAttribute<Double> {

	protected SVGRelative(String qName, BiFunction<String, Double, Double> convert) {
		super(qName, toDouble);
	}
	
	public static final BiFunction<String, Double, Double> toDouble = (fpString, fpReference) -> {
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
}
