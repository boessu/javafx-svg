package ch.braincell.javafx.svg.attribute;

import java.util.Locale;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * SVG length attribute handler that converts SVG length units to JavaFX-compatible pixel values.
 * 
 * This class provides conversion logic for SVG length attributes, handling various unit specifications
 * and converting them to pixel values suitable for JavaFX rendering. It supports common SVG length units
 * including:
 * <ul>
 *   <li>Pixel units (no suffix) - converted directly</li>
 *   <li>Inches (in) - converted to 96 pixels per inch</li>
 *   <li>Centimeters (cm) - converted to 37.795 pixels per cm</li>
 *   <li>Millimeters (mm) - converted to 3.7795 pixels per mm</li>
 *   <li>Points (pt) - converted to 1.3333 pixels per point</li>
 *   <li>Picas (pc) - converted to 16 pixels per pica</li>
 * </ul>
 * 
 * The conversion is essential for rendering SVG elements in JavaFX, where measurements are typically
 * expressed in pixels.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGLength extends SVGNumber<Double> {
    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = Logger.getLogger(SVGLength.class.getName());

    /**
     * Constructs a new SVGLength handler with the specified attribute name.
     * 
     * @param qName The name of the SVG length attribute (e.g., "width", "height", "x", "y")
     */
    public SVGLength(String qName) {
        super(qName, toDouble);
    }

    /**
     * Conversion function that parses SVG length strings with units and converts to pixel values.
     * 
     * This function handles different length formats:
     * <ul>
     *   <li>Plain numbers (no unit) - treated as pixels</li>
     *   <li>Numbers with units (e.g., "10cm", "5in") - converted to pixels</li>
     * </ul>
     * 
     * For unit conversion, the following factors are applied:
     * <ul>
     *   <li>inches: 96 pixels per inch</li>
     *   <li>centimeters: 37.795 pixels per cm</li>
     *   <li>millimeters: 3.7795 pixels per mm</li>
     *   <li>points: 1.3333 pixels per point</li>
     *   <li>picas: 16 pixels per pica</li>
     * </ul>
     * 
     * @param length The SVG length string (e.g., "10cm", "5in", "20")
     * @return The converted pixel value, or null if the input is null or empty
     */
    public static final Function<String, Double> toDouble = length -> {
        if (length == null || length.isBlank()) {
            return null;
        }

        String trimmed = length.trim();
        int end = trimmed.length();
        while (end > 0 && !Character.isDigit(trimmed.charAt(end - 1)) && trimmed.charAt(end - 1) != '.') {
            end--;
        }
        String unit = trimmed.substring(end).toLowerCase(Locale.ROOT);

        try {
            double result = Double.parseDouble(trimmed.substring(0, end));
            return switch (unit) {
                case "in" -> result * 96;
                case "cm" -> result * 37.795;
                case "mm" -> result * 3.7795;
                case "pt" -> result * 1.3333;
                case "pc" -> result * 16;
                // "", "px", "%" and font-relative units are used as they stand: a
                // percentage needs a viewport this parser does not track.
                default -> result;
            };
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            LOGGER.warning("Invalid SVG length value: " + length);
            return 0.0; // Safe default
        }
    };

    /**
     * Reports whether a length is expressed as a percentage of its viewport, which
     * this parser cannot resolve to an absolute value.
     *
     * @param length the raw attribute value, may be {@code null}
     * @return {@code true} if the value ends with a percent sign
     */
    public static boolean isPercentage(String length) {
        return length != null && length.trim().endsWith("%");
    }
}

