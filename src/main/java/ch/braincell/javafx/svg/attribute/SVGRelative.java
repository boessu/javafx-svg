package ch.braincell.javafx.svg.attribute;

import java.util.function.BiFunction;

/**
 * SVG relative coordinate attribute handler that converts SVG relative values with optional reference units.
 * 
 * This class handles SVG attributes that represent relative coordinates or measurements, which may include:
 * <ul>
 *   <li>Plain numeric values (interpreted as absolute values)</li>
 *   <li>Percentage values (e.g., "50%") - relative to a reference value</li>
 *   <li>Unit-based values (e.g., "10cm", "5in") - converted to pixels with reference units</li>
 *   <li>em and ex units - relative to font size</li>
 * </ul>
 * 
 * The conversion uses a reference value to calculate relative measurements, making it particularly
 * useful for attributes like font-size related measurements or percentage-based coordinates.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGRelative extends SVGBiFunctionAttribute<Double> {

    /**
     * Constructs a new SVGRelative handler with the specified attribute name and conversion function.
     * 
     * @param qName The name of the SVG relative attribute (e.g., "x", "y", "font-size")
     * @param convert The bi-function to convert string values with reference, typically using toDouble
     */
    protected SVGRelative(String qName, BiFunction<String, Double, Double> convert) {
        super(qName, toDouble);
    }

    /**
     * Bi-function that converts SVG relative coordinate strings to double values.
     * 
     * This function handles various relative coordinate formats:
     * <ul>
     *   <li>Plain numbers - treated as absolute values</li>
     *   <li>Percentage values (e.g., "50%") - converted relative to reference value</li>
     *   <li>Unit-based values (e.g., "10cm", "5in") - converted to pixels with reference units</li>
     *   <li>em and ex units - relative to font size reference</li>
     * </ul>
     * 
     * For percentage values, the calculation is: value * reference / 100
     * For unit-based values, the conversion factors are:
     * <ul>
     *   <li>inches: 96 pixels per inch</li>
     *   <li>centimeters: 37.795 pixels per cm</li>
     *   <li>millimeters: 3.7795 pixels per mm</li>
     *   <li>points: 1.3333 pixels per point</li>
     *   <li>picas: 16 pixels per pica</li>
     *   <li>em/ex: multiplied by reference value</li>
     * </ul>
     * 
     * @param fpString The SVG relative coordinate string
     * @param fpReference The reference value used for percentage and unit calculations
     * @return The converted double value, or null if the input is null or invalid
     */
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
