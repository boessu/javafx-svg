package ch.braincell.javafx.svg.attribute;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * SVG double list attribute handler that converts comma-separated string lists
 * to collections of Double values.
 * 
 * This class handles SVG attributes that contain multiple numeric values
 * separated by commas, converting them into immutable collections of Double
 * objects. It's particularly useful for attributes like "points" in polygon
 * elements or other SVG geometric properties that require multiple numeric
 * coordinates.
 * 
 * The conversion process splits the input string by commas, parses each
 * component as a double, and returns an immutable list of the resulting values.
 * Empty or blank inputs result in empty collections.
 * 
 * Example usage:
 * <ul>
 * <li>"10,20,30" → [10.0, 20.0, 30.0]</li>
 * <li>"1.5,2.7,3.14" → [1.5, 2.7, 3.14]</li>
 * <li>"" or null → []</li>
 * </ul>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGDoubleList extends SVGObject<Collection<Double>> {

    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = Logger.getLogger(SVGDoubleList.class.getName());

	/**
	 * Constructs a new SVGDoubleList handler with the specified attribute name.
	 * 
	 * @param qName The name of the SVG double list attribute (e.g., "points",
	 *              "viewBox")
	 */
	public SVGDoubleList(String qName) {
		super(qName, toDoubleList);
	}

	/**
	 * Conversion function that parses comma-separated double values into a
	 * collection of Double objects.
	 * 
	 * This function processes the input string by:
	 * <ol>
	 * <li>Splitting on commas</li>
	 * <li>Parsing each component as a Double</li>
	 * <li>Returning an immutable list of the parsed values</li>
	 * </ol>
	 * 
	 * For example:
	 * <ul>
	 * <li>"10,20,30" → [10.0, 20.0, 30.0]</li>
	 * <li>"10 20 30" → [10.0, 20.0, 30.0]</li>
	 * <li>"1.5,2.7,3.14" → [1.5, 2.7, 3.14]</li>
	 * <li>"" or null → []</li>
	 * </ul>
	 * 
	 * @param doubleList The comma- or space-separated string containing multiple
	 *                   numeric values
	 * @return An immutable collection of Double values, or an empty collection for
	 *         null/empty input
	 */
	public static final Function<String, Collection<Double>> toDoubleList = doubleList -> {
		if (doubleList != null && !doubleList.isBlank()) {
			List<Double> doubles = new ArrayList<>();
			String[] doubleArray = doubleList.split("[,\\s]+");
			for (String doubleString : doubleArray) {
				try {
					doubles.add(Double.parseDouble(doubleString.trim()));
				} catch (NumberFormatException e) {
					LOGGER.warning("Invalid double in list: " + doubleString);
					// Continue with remaining values
				}
			}
			return doubles;
		}
		return List.of();
	};
}
