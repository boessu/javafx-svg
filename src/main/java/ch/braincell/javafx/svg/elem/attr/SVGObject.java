package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

import org.xml.sax.Attributes;

public class SVGObject<TYPE> extends SVGAttribute<TYPE> {

	public SVGObject(String qName, Function<String, TYPE> convert) {
		super(qName, convert);
	}
	
	@Override
	public TYPE get(Attributes attributes) {
		return super.get(attributes);
	}
	
	@Override
	public TYPE get(Attributes attributes, TYPE defaultValue) {
		return super.get(attributes, defaultValue);
	}
}
