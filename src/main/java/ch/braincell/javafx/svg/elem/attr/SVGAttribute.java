package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

import org.xml.sax.Attributes;

import javafx.beans.value.WritableValue;

public abstract class SVGAttribute<TYPE> {
	private final String attribute;
	private final Function<String, TYPE> convert;

	protected SVGAttribute(String qName, Function<String, TYPE> convert) {
		this.attribute = qName;
		this.convert = convert;
	}
	
	protected TYPE get(Attributes attributes) {
		return get(attributes, null);
	}
	
	protected TYPE get(Attributes attributes, TYPE defaultValue) {
		String value = attributes.getValue(attribute);
		if (isNone(attributes))
			return null;
		else if (value != null)
			return convert.apply(value);
		return defaultValue;
	}
	
	public boolean set(WritableValue<TYPE> property, Attributes attributes) {
		TYPE result = get(attributes);
		if (result != null) {
			property.setValue(result);
			return true;
		}
		return false;
	}
	
	public boolean isNone(Attributes attributes) {
		String value = attributes.getValue(attribute);
		return value != null && value.toLowerCase().equals("none");
	}
}
