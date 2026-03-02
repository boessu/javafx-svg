package ch.braincell.javafx.svg.elem.attr;

import java.util.Map;
import java.util.function.BiFunction;

import javafx.beans.value.WritableValue;

public abstract class SVGBiFunctionAttribute<TYPE> {
	private final String attribute;
	private final BiFunction<String, TYPE, TYPE> convert;

	protected SVGBiFunctionAttribute(String qName, BiFunction<String, TYPE, TYPE> convert) {
		this.attribute = qName;
		this.convert = convert;
	}
	
	public TYPE get(Map<String, String> attributes, TYPE relative) {
		return get(attributes, relative, null);
	}
	
	public TYPE get(Map<String, String> attributes, TYPE relative, TYPE defaultValue) {
		String value = attributes.get(attribute);
		if (isNone(attributes))
			return null;
		else if (value != null)
			return convert.apply(value, relative);
		return defaultValue;
	}
	
	public boolean set(WritableValue<TYPE> property, Map<String, String> attributes, TYPE relative) {
		TYPE result = get(attributes, relative);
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
