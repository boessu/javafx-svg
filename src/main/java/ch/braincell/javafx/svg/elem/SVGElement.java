package ch.braincell.javafx.svg.elem;

import java.util.Map;

public abstract class SVGElement<TYPE> {

	private String qName;
	
	protected SVGElement(String qName) {
		this.qName = qName;
	}

	public String getQName() {
		return qName;
	}

	public TYPE begin(Map<String, String> attributes) {
		TYPE result = create(attributes);
		return result;
	}

	protected abstract TYPE create(Map<String, String>  attributes);
	public abstract void end(TYPE element, String text);
	public abstract Class<TYPE> getType();
}
