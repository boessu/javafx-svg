package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

import org.xml.sax.Attributes;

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
		if (value != null && !value.toLowerCase().equals("none"))
			return convert.apply(value);
		return defaultValue;
	}
}
