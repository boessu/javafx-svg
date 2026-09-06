package ch.braincell.javafx.svg.attribute;

import java.util.function.BiFunction;
import java.util.logging.Logger;

import javafx.scene.paint.Color;

/**
 * SVG color attribute handler that converts SVG color values to JavaFX-compatible hex color strings.
 * 
 * This class handles the conversion of SVG color specifications to JavaFX color format. It supports
 * various SVG color formats including:
 * <ul>
 *   <li>Named colors (e.g., "red", "blue")</li>
 *   <li>Hexadecimal color codes (e.g., "#FF0000", "#ff0000")</li>
 *   <li>RGB color specifications (e.g., "rgb(255, 0, 0)")</li>
 *   <li>Color functions with opacity (e.g., "rgba(255, 0, 0, 0.5)")</li>
 *   <li>URL references to gradient or pattern definitions</li>
 * </ul>
 * 
 * The conversion process handles opacity through the stop-opacity attribute and converts all
 * colors to a 4-component hexadecimal format suitable for JavaFX color handling.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGColor extends SVGBiFunctionAttribute<String> {
    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = Logger.getLogger(SVGColor.class.getName());

    /**
     * Constructs a new SVGColor handler with the specified attribute name.
     * 
     * @param qName The name of the SVG color attribute (e.g., "fill", "stroke")
     * @param convert The bi-function to convert color values, typically using the predefined toHexColor function
     */
    protected SVGColor(String qName, BiFunction<String, String, String> convert) {
        super(qName, toHexColor);
    }

    /**
     * Conversion function that transforms SVG color specifications to JavaFX hex color strings.
     * 
     * This function handles various SVG color formats:
     * <ul>
     *   <li>If the color is "none", returns "transparent"</li>
     *   <li>If the color is a URL reference (e.g., "url(#gradient)"), returns it as-is</li>
     *   <li>Attempts to parse as web color using Color.web()</li>
     *   <li>Fallbacks to RGB parsing for rgb(...) notation</li>
     *   <li>Applies opacity through stop-opacity if present</li>
     *   <li>Converts all colors to 4-component hexadecimal format</li>
     * </ul>
     * 
     * The resulting color string is in the format "#RRGGBBAA" where:
     * <ul>
     *   <li>RR = red component (00-FF)</li>
     *   <li>GG = green component (00-FF)</li>
     *   <li>BB = blue component (00-FF)</li>
     *   <li>AA = alpha component (00-FF)</li>
     * </ul>
     */
    public static final BiFunction<String, String, String> toHexColor = (String colorStr, String opacityStr) -> {
        if (colorStr == null || colorStr.equalsIgnoreCase("none")) {
            return "transparent";
        }

        String cs = colorStr.trim();
        if (cs.startsWith("url(")) {
            return cs;
        }

        Color color;
        try {
            color = Color.web(cs);
        } catch (Exception e) {
            // Fallback for rgb(...) notation; otherwise default to black
            if (cs.startsWith("rgb(")) {
                try {
                    String[] parts = cs.substring(4, cs.length() - 1).split(",");
                    if (parts.length >= 3) {
                        int r = Integer.parseInt(parts[0].trim());
                        int g = Integer.parseInt(parts[1].trim());
                        int b = Integer.parseInt(parts[2].trim());
                        // Validate bounds
                        r = Math.max(0, Math.min(255, r));
                        g = Math.max(0, Math.min(255, g));
                        b = Math.max(0, Math.min(255, b));
                        color = Color.rgb(r, g, b);
                    } else {
                        color = Color.BLACK;
                    }
                } catch (NumberFormatException | IndexOutOfBoundsException ex) {
                    LOGGER.warning("Invalid rgb color format: " + cs);
                    color = Color.BLACK;
                }
            } else {
                color = Color.BLACK;
            }
        }

        // Apply stop-opacity if present
        double alpha = parseOpacity(opacityStr, color.getOpacity());
        alpha = Math.max(0.0, Math.min(1.0, alpha));

        color = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

        int r = (int) Math.round(color.getRed() * 255);
        int g = (int) Math.round(color.getGreen() * 255);
        int b = (int) Math.round(color.getBlue() * 255);
        int a = (int) Math.round(color.getOpacity() * 255);

        return String.format("#%02x%02x%02x%02x", r, g, b, a);
    };

    /**
     * Parses opacity values from string representations.
     * 
     * Handles both percentage and decimal formats:
     * <ul>
     *   <li>For percentages (e.g., "50%"), converts to decimal (0.5)</li>
     *   <li>For decimals (e.g., "0.5"), uses as-is</li>
     *   <li>Returns default value for invalid or empty strings</li>
     * </ul>
     * 
     * @param opacityStr The string representation of opacity
     * @param defaultValue The default value to return if parsing fails
     * @return The parsed opacity value (0.0-1.0)
     */
    private static double parseOpacity(String opacityStr, double defaultValue) {
        if (opacityStr == null || opacityStr.isBlank()) {
            return defaultValue;
        }
        try {
            String trimmed = opacityStr.trim();
            if (trimmed.endsWith("%")) {
                return Double.parseDouble(trimmed.substring(0, trimmed.length() - 1)) / 100.0;
            }
            return Double.parseDouble(trimmed);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
