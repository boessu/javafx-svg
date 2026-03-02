package ch.braincell.javafx.svg.elem.attr;

import java.util.Map;
import java.util.function.Function;

import javafx.beans.value.WritableNumberValue;
import javafx.beans.value.WritableValue;

abstract class SVGNumber<TYPE extends Number> extends SVGFunctionAttribute<TYPE>{

	protected SVGNumber(String qName, Function<String, TYPE> convert) {
		super(qName, convert);
	}

	@SuppressWarnings("unchecked")
	public boolean set(WritableNumberValue number, Map<String, String> attributes) {
		return super.set((WritableValue<TYPE>) number, attributes);
	}
}
