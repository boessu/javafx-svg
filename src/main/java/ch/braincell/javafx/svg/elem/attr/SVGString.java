package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;

public class SVGString extends SVGObject<String> {

	public SVGString(String qName) {
		super(qName, toString);
	}

	public static final Function<String, String> toString = string -> {
		return string;
	};

}
