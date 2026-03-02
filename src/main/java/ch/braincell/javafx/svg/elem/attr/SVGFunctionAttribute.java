package ch.braincell.javafx.svg.elem.attr;

import java.util.Map;
import java.util.function.Function;

import javafx.beans.value.WritableValue;

abstract class SVGFunctionAttribute<TYPE> {
	private final String attribute;
	private final Function<String, TYPE> convert;

	protected SVGFunctionAttribute(String qName, Function<String, TYPE> convert) {
		this.attribute = qName;
		this.convert = convert;
	}
	
	public TYPE get(Map<String, String> attributes) {
		return get(attributes, null);
	}
	
	public TYPE get(Map<String, String> attributes, TYPE defaultValue) {
		String value = attributes.get(attribute);
		if (isNone(attributes))
			return null;
		else if (value != null)
			return convert.apply(value);
		return defaultValue;
	}
	
	public boolean set(WritableValue<TYPE> property, Map<String, String> attributes) {
		TYPE result = get(attributes);
		if (result != null) {
			property.setValue(result);
			return true;
		}
		return false;
	}
	
	public boolean isNone(Map<String, String> attributes) {
		String value = attributes.get(attribute);
		return value != null && value.toLowerCase().equals("none");
	}
}
