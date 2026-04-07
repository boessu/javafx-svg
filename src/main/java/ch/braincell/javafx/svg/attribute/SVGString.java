package ch.braincell.javafx.svg.attribute;

import java.util.function.Function;

/**
 * SVG string attribute handler that provides basic string conversion for SVG attributes.
 * 
 * This class serves as a simple wrapper for SVG attributes that are already in string format
 * and don't require complex conversion logic. It passes through the original string value
 * unchanged, making it suitable for attributes like "id", "class", or other text-based SVG properties.
 * 
 * The class extends SVGFunctionAttribute to provide the standard attribute handling methods
 * while maintaining the simplicity of direct string-to-string conversion.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGString extends SVGFunctionAttribute<String> {

    /**
     * Constructs a new SVGString handler with the specified attribute name.
     * 
     * @param qName The name of the SVG string attribute (e.g., "id", "class", "xml:base")
     */
    public SVGString(String qName) {
        super(qName, toString);
    }

    /**
     * Simple string conversion function that returns the input string unchanged.
     * 
     * This function serves as a basic identity converter for string attributes,
     * preserving the original string value without any modification or processing.
     * 
     * @param string The input string to be returned as-is
     * @return The same string that was passed in
     */
    public static final Function<String, String> toString = string -> {
        return string;
    };
}
