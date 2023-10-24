package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

import org.xml.sax.Attributes;

import javafx.beans.value.WritableNumberValue;

public abstract class SVGNumberAttr<TYPE extends Number> extends SVGAttribute<TYPE>{

	protected SVGNumberAttr(String qName, Function<String, TYPE> convert) {
		super(qName, convert);
	}

	public boolean set(WritableNumberValue number, Attributes attributes) {
		TYPE result = get(attributes);
		if (result != null) {
			number.setValue(result);
			return true;
		}
		return false;
	}
}
