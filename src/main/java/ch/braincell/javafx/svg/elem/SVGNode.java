package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import ch.braincell.javafx.svg.elem.attr.SVGDouble;
import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGTransform;
import ch.braincell.javafx.svg.elem.attr.SVGType;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;

public abstract class SVGNode<TYPE extends Node> extends SVGElement<TYPE>{
	protected final static SVGObject<String> id = new SVGObject<>("id", SVGType.toString);
	protected final static SVGObject<String> style = new SVGObject<>("style", SVGType.toCSS);
	protected final static SVGObject<String> styleClass = new SVGObject<>("class", SVGType.toString);
	protected final static SVGObject<String> href = new SVGObject<>("href", SVGType.toString);
	protected final static SVGObject<String> xhref = new SVGObject<>("xlink:href", SVGType.toString);
	protected final static SVGDouble x = new SVGDouble("x", SVGType.toDouble);
	protected final static SVGDouble y = new SVGDouble("y", SVGType.toDouble);
	protected final static SVGDouble width = new SVGDouble("width", SVGType.toDouble);
	protected final static SVGDouble height = new SVGDouble("height", SVGType.toDouble);
	protected final static SVGTransform transform = SVGTransform.transform;
	
	protected SVGNode(String qName) {
		super(qName);
	}

	@Override
	public TYPE begin(Attributes attributes) {
		TYPE node = super.begin(attributes);
		node.setId(id.get(attributes));
		node.setStyle(style.get(attributes));
		node.getStyleClass().add(styleClass.get(attributes));
		node.getTransforms().addAll(transform.get(attributes));
		return node;
	}

	public final TYPE begin(Attributes attributes, EventHandler<? super MouseEvent> mouseEvent) {
		TYPE node = begin(attributes);
		if (mouseEvent != null) {
			node.setOnMouseClicked(mouseEvent);
		}
		return node;
	}
	
	@Override
	public void end(Node element, String text) {
		// do nothing.
	}
	
	public final TYPE cloneNode(Node original) {
		@SuppressWarnings("unchecked")
		TYPE clone = cloneNodeOriginal((TYPE) original);
		clone.setId(original.getId());
		clone.setStyle(original.getStyle());
		clone.getStyleClass().addAll(original.getStyleClass());
		clone.getTransforms().addAll(original.getTransforms());
		
		return clone;
	}
	
	protected abstract TYPE cloneNodeOriginal(TYPE original);
}
