package ch.braincell.javafx.svg.attribute;

import java.util.Map;
import java.util.function.Function;

import javafx.beans.value.WritableValue;

/**
 * Abstract base class for SVG attribute handling that processes single-parameter SVG attributes.
 * 
 * This class provides a foundation for converting SVG attribute values from their string
 * representation into JavaFX-compatible types. It handles the common pattern of retrieving
 * an attribute value from a map, applying a conversion function, and setting it on a writable
 * property if the value is present and not "none".
 * 
 * The class provides methods for:
 * <ul>
 *   <li>Retrieving attribute values with optional default values</li>
 *   <li>Setting JavaFX properties with converted values</li>
 *   <li>Detecting "none" values which typically indicate the absence of a value</li>
 * </ul>
 * 
 * Subclasses should implement the conversion logic by providing an appropriate Function
 * that converts String values to the target type.
 * 
 * @param <TYPE> The type of value that this attribute handles
 * 
 * @author boessu
 * @since 1.0
 */
abstract class SVGFunctionAttribute<TYPE> {
    /** The name of the SVG attribute this handler processes */
    private final String attribute;
    
    /** The function used to convert string values to the target type */
    private final Function<String, TYPE> convert;

    /**
     * Constructs a new SVGFunctionAttribute with the specified attribute name and conversion function.
     * 
     * @param qName The name of the SVG attribute (e.g., "fill", "stroke-width")
     * @param convert The function to convert string values to the target type
     */
    protected SVGFunctionAttribute(String qName, Function<String, TYPE> convert) {
        this.attribute = qName;
        this.convert = convert;
    }

    /**
     * @return The name of the SVG attribute this handler processes
     */
    String attributeName() {
        return attribute;
    }
    
    /**
     * Retrieves the attribute value from the provided map.
     * 
     * @param attributes The map containing SVG attributes
     * @return The converted attribute value, or null if not present or if it's a "none" value
     */
    public TYPE get(Map<String, String> attributes) {
        return get(attributes, null);
    }
    
    /**
     * Retrieves the attribute value from the provided map with an optional default value.
     * 
     * @param attributes The map containing SVG attributes
     * @param defaultValue The default value to return if the attribute is not present or is "none"
     * @return The converted attribute value, or the default value if not present or if it's a "none" value
     */
    public TYPE get(Map<String, String> attributes, TYPE defaultValue) {
        String value = attributes.get(attribute);
        if (isNone(attributes))
            return null;
        else if (value != null)
            return convert.apply(value);
        return defaultValue;
    }
    
    /**
     * Sets the value of a writable property from the attribute map.
     * 
     * @param property The writable property to set
     * @param attributes The map containing SVG attributes
     * @return true if the property was successfully set, false otherwise
     */
    public boolean set(WritableValue<TYPE> property, Map<String, String> attributes) {
        TYPE result = get(attributes);
        if (result != null) {
            property.setValue(result);
            return true;
        }
        return false;
    }
    
    /**
     * Checks if the attribute value is "none", which typically indicates the absence of a value.
     * 
     * @param attributes The map containing SVG attributes
     * @return true if the attribute value is "none" (case-insensitive), false otherwise
     */
    public boolean isNone(Map<String, String> attributes) {
        String value = attributes.get(attribute);
        return value != null && "none".equalsIgnoreCase(value);
    }
}
