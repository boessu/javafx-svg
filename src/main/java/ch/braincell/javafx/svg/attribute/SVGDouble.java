package ch.braincell.javafx.svg.attribute;

import java.util.function.Function;
import java.util.logging.Logger;

/**
 * SVG double attribute handler that converts SVG numeric string values to Double values.
 * 
 * This class provides a specialized implementation for handling SVG attributes that represent
 * floating-point numeric values. It extends SVGNumber to provide the specific conversion
 * logic for Double types, making it suitable for attributes like width, height, x, y coordinates,
 * and other dimension-related properties that require decimal precision.
 * 
 * The conversion process parses string representations of numbers into Double values,
 * handling the common case where SVG attributes are specified as numeric strings.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGDouble extends SVGNumber<Double> {

    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = Logger.getLogger(SVGDouble.class.getName());

    /**
     * Constructs a new SVGDouble handler with the specified attribute name.
     * 
     * @param qName The name of the SVG double attribute (e.g., "width", "height", "x", "y")
     */
	public SVGDouble(String qName) {
		super(qName, toDouble);
	}
	
    /**
     * Conversion function that parses string representations of numbers to Double values.
     * 
     * This function converts string representations of numbers to Double objects,
     * returning null for null or empty input strings. It handles the standard numeric
     * format and returns the parsed Double value.
     * 
     * @param doubleString The string representation of a number
     * @return The parsed Double value, or null if the input is null or empty
     */
	public static final Function<String, Double> toDouble = doubleString -> {
		if (doubleString == null || doubleString.isBlank()) {
			return null;
		}
		try {
			return Double.parseDouble(doubleString.trim());
		} catch (NumberFormatException e) {
			LOGGER.warning("Invalid double value: " + doubleString);
			return null;
		}
	};
}
