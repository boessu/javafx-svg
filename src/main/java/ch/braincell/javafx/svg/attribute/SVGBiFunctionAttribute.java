package ch.braincell.javafx.svg.attribute;

import java.util.Map;
import java.util.function.BiFunction;

import javafx.beans.value.WritableValue;

/**
 * Abstract base class for SVG attribute handling that processes two-parameter SVG attributes.
 * 
 * This class provides a foundation for converting SVG attribute values that require two parameters
 * (such as color values with opacity). It handles the common pattern of retrieving an attribute
 * value from a map, applying a conversion function with both the attribute value and a relative
 * reference value, and setting it on a writable property if the value is present and not "none".
 * 
 * The class provides methods for:
 * <ul>
 *   <li>Retrieving attribute values with optional default values</li>
 *   <li>Setting JavaFX properties with converted values</li>
 *   <li>Detecting "none" values which typically indicate the absence of a value</li>
 * </ul>
 * 
 * Subclasses should implement the conversion logic by providing an appropriate BiFunction
 * that converts string values to the target type, using both the attribute value and a relative reference.
 * 
 * @param <TYPE> The type of value that this attribute handles
 * 
 * @author boessu
 * @since 1.0
 */
public abstract class SVGBiFunctionAttribute<TYPE> {
    /** The name of the SVG attribute this handler processes */
    private final String attribute;
    
    /** The function used to convert string values to the target type with two parameters */
    private final BiFunction<String, TYPE, TYPE> convert;

    /**
     * Constructs a new SVGBiFunctionAttribute with the specified attribute name and conversion function.
     * 
     * @param qName The name of the SVG attribute (e.g., "fill", "stroke")
     * @param convert The bi-function to convert string values to the target type, using both
     *                the attribute value and a relative reference value
     */
    protected SVGBiFunctionAttribute(String qName, BiFunction<String, TYPE, TYPE> convert) {
        this.attribute = qName;
        this.convert = convert;
    }
    
    /**
     * Retrieves the attribute value from the provided map using the relative reference.
     * 
     * @param attributes The map containing SVG attributes
     * @param relative The relative reference value used in conversion
     * @return The converted attribute value, or null if not present or if it's a "none" value
     */
    public TYPE get(Map<String, String> attributes, TYPE relative) {
        return get(attributes, relative, null);
    }
    
    /**
     * Retrieves the attribute value from the provided map with an optional default value,
     * using the relative reference for conversion.
     * 
     * @param attributes The map containing SVG attributes
     * @param relative The relative reference value used in conversion
     * @param defaultValue The default value to return if the attribute is not present or is "none"
     * @return The converted attribute value, or the default value if not present or if it's a "none" value
     */
    public TYPE get(Map<String, String> attributes, TYPE relative, TYPE defaultValue) {
        String value = attributes.get(attribute);
        if (isNone(attributes))
            return null;
        else if (value != null)
            return convert.apply(value, relative);
        return defaultValue;
    }
    
    /**
     * Sets the value of a writable property from the attribute map using the relative reference.
     * 
     * @param property The writable property to set
     * @param attributes The map containing SVG attributes
     * @param relative The relative reference value used in conversion
     * @return true if the property was successfully set, false otherwise
     */
    public boolean set(WritableValue<TYPE> property, Map<String, String> attributes, TYPE relative) {
        TYPE result = get(attributes, relative);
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
        return value != null && value.toLowerCase().equals("none");
    }
}
