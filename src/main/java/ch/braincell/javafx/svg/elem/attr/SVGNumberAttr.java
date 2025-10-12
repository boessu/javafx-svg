package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

import org.xml.sax.Attributes;

import javafx.beans.value.WritableNumberValue;
import javafx.beans.value.WritableValue;

public abstract class SVGNumberAttr<TYPE extends Number> extends SVGAttribute<TYPE>{

	protected SVGNumberAttr(String qName, Function<String, TYPE> convert) {
		super(qName, convert);
	}

	@SuppressWarnings("unchecked")
	public boolean set(WritableNumberValue number, Attributes attributes) {
		return super.set((WritableValue<TYPE>) number, attributes);
	}
}
