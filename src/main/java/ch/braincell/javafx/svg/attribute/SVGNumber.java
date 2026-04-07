package ch.braincell.javafx.svg.attribute;

import java.util.Map;
import java.util.function.Function;

import javafx.beans.value.WritableNumberValue;
import javafx.beans.value.WritableValue;

/**
 * Abstract base class for SVG numeric attributes that extends SVGFunctionAttribute.
 * 
 * This class provides a foundation for handling SVG attributes that represent numeric values.
 * It extends the basic SVGFunctionAttribute to provide additional functionality specifically
 * tailored for numeric types, including a specialized set method that works with WritableNumberValue.
 * 
 * The class is designed to handle SVG numeric attributes such as width, height, x, y coordinates,
 * and other dimension-related properties that need to be converted from string representations
 * to JavaFX-compatible numeric values.
 * 
 * @param <TYPE> The type of numeric value that this attribute handles (must extend Number)
 * 
 * @author boessu
 * @since 1.0
 */
abstract class SVGNumber<TYPE extends Number> extends SVGFunctionAttribute<TYPE>{

    /**
     * Constructs a new SVGNumber with the specified attribute name and conversion function.
     * 
     * @param qName The name of the SVG attribute (e.g., "width", "height", "x", "y")
     * @param convert The function to convert string values to the target numeric type
     */
    protected SVGNumber(String qName, Function<String, TYPE> convert) {
        super(qName, convert);
    }

    /**
     * Sets the value of a writable number property from the attribute map.
     * This method provides a specialized version that works with WritableNumberValue,
     * which is more specific than the generic WritableValue.
     * 
     * @param number The writable number property to set
     * @param attributes The map containing SVG attributes
     * @return true if the property was successfully set, false otherwise
     */
    @SuppressWarnings("unchecked")
    public boolean set(WritableNumberValue number, Map<String, String> attributes) {
        return super.set((WritableValue<TYPE>) number, attributes);
    }
}
