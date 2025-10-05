package ch.braincell.javafx.svg.paint;

import org.xml.sax.Attributes;

public class SVGLinearGradient extends SVGGradient {

	public SVGLinearGradient(Attributes attributes) {
		super("linearGradient", attributes);
	}

	@Override
	public StringBuilder startGradient(Attributes attributes) {
		String x1 = attributes.getValue("x1");
		String y1 = attributes.getValue("y1");
		String x2 = attributes.getValue("x2");
		String y2 = attributes.getValue("y2");

		return new StringBuilder("linear-gradient(from ")
				.append(x1).append(" ").append(y1).append(" to ")
				.append(x2).append(" ").append(y2).append(", ");
	}

}
