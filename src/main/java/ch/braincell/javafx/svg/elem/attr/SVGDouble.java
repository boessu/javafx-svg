package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

public class SVGDouble extends SVGNumberAttr<Double>{

	public SVGDouble(String qName, Function<String, Double> convert) {
		super(qName, convert);
	}

}
