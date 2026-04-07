package ch.braincell.javafx.svg.attribute;

import java.util.function.Function;

/**
 * Generic SVG object attribute handler that provides a basic framework for converting SVG attributes
 * to arbitrary object types.
 * 
 * This class serves as a foundation for handling SVG attributes that don't fit into the more
 * specific categories of numeric, string, or color attributes. It provides a generic approach
 * for converting string representations of SVG attributes into custom object types using a provided
 * conversion function.
 * 
 * The class is designed to be extended by more specific implementations that handle particular
 * attribute types, such as lists of strings or complex data structures.
 * 
 * @param <TYPE> The type of object that this attribute handler converts to
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGObject<TYPE> extends SVGFunctionAttribute<TYPE> {

    /**
     * Constructs a new SVGObject handler with the specified attribute name and conversion function.
     * 
     * @param qName The name of the SVG attribute (e.g., "class", "id", or custom attributes)
     * @param convert The function to convert string values to the target type
     */
    public SVGObject(String qName, Function<String, TYPE> convert) {
        super(qName, convert);
    }
}
