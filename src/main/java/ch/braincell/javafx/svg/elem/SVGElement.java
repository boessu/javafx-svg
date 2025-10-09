package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

public abstract class SVGElement<TYPE> {

	private String qName;
	
	protected SVGElement(String qName) {
		this.qName = qName;
	}

	public String getQName() {
		return qName;
	}

	public TYPE begin(Attributes attributes) {
		TYPE result = create(attributes);
		return result;
	}

	protected abstract TYPE create(Attributes attributes);
	public abstract void end(TYPE element, String text);
	public abstract Class<TYPE> getType();
}
