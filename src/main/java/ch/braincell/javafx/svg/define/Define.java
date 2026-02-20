package ch.braincell.javafx.svg.define;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class Define {
	private final String elementName;
	private final String id;
	private String text;
	private final boolean container;
	private final Map<String, String> attributes;
	private final List<Define> childs;
	private Define parent;
	
	public Define(final String elementName, final Map<String, String> attributes, final boolean container) {
		this.id = attributes.get("id");
		this.elementName = elementName;
		this.attributes = attributes;
		this.childs = new ArrayList<>();
		this.container = container;
	}
	
	public String getId() {
		return id;
	}

	public String getElementName() {
		return elementName;
	}

	public Define getParent() {
		return parent;
	}

	private void setParent(Define parent) {
		this.parent = parent;
	}

	public String getText() {
		return text;
	}
	
	public void setText(String text) {
		this.text = text;
	}

	public Map<String, String> getAttributes() {
		return attributes;
	}

	public void addChild(Define child) {
		childs.add(child);
		child.setParent(this);
	}
	
	public Collection<Define> getChilds() {
		return childs;
	}

	public boolean isContainer() {
		return container;
	}

	@Override
	public String toString() {
		return "Define [elementName=" + elementName + ", id=" + id + ", text=" + text + ", container=" + container
				+ ", attributes=" + attributes + ", childs=" + childs + ", parent=" + parent + "]";
	}
}
