package ch.braincell.javafx.svg.elem.attr;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public class SVGStringList extends SVGObject<Collection<String>> {

	public SVGStringList(String qName) {
		super(qName, toStringList);
	}

	public static final Function<String, Collection<String>> toStringList = stringList -> {
		if (stringList != null && !stringList.isBlank()) {
			return List.of(stringList.split("\\s+"));
		}
		return List.of();
	};
	
}
