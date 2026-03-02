package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

public class SVGObject<TYPE> extends SVGFunctionAttribute<TYPE> {

	public SVGObject(String qName, Function<String, TYPE> convert) {
		super(qName, convert);
	}
}
