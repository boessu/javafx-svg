package ch.braincell.javafx.svg.elem;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import ch.braincell.javafx.svg.elem.attr.SVGDouble;
import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGTransform;
import ch.braincell.javafx.svg.elem.attr.SVGType;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;

public abstract class SVGNode<TYPE extends Node> extends SVGElement<TYPE>{
	protected final static SVGObject<String> id = new SVGObject<>("id", SVGType.toString);
	public final static SVGObject<String> style = new SVGObject<>("style", SVGType.toCSS);
	protected final static SVGObject<Collection<String>> styleClass = new SVGObject<>("class", SVGType.toStringList);
	protected final static SVGObject<String> href = new SVGObject<>("href", SVGType.toString);
	protected final static SVGObject<String> xhref = new SVGObject<>("xlink:href", SVGType.toString);
	public final static SVGDouble x = new SVGDouble("x", SVGType.lengthToDouble);
	public final static SVGDouble y = new SVGDouble("y", SVGType.lengthToDouble);
	public final static SVGDouble width = new SVGDouble("width", SVGType.lengthToDouble);
	public final static SVGDouble height = new SVGDouble("height", SVGType.lengthToDouble);
	public final static SVGTransform transform = SVGTransform.transform;

	// text specific attributes
	protected final static SVGObject<String> textDecoration = new SVGObject<>("text-decoration", SVGType.toString);
	protected final static AttrFont font = new AttrFont();
	
	protected SVGNode(String qName) {
		super(qName);
	}

	@Override
	public TYPE begin(Map<String, String> attributes) {
		TYPE node = super.begin(attributes);
		node.setId(id.get(attributes));
		node.setStyle(style.get(attributes));
		node.getStyleClass().addAll(styleClass.get(attributes, List.of()));
		node.getTransforms().addAll(transform.get(attributes));
		buildDataStore(node, attributes);
		return node;
	}

	public final TYPE begin(Map<String, String>  attributes, EventHandler<? super MouseEvent> mouseEvent) {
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
	
	/**
	 * Build data store of "data-"-attributes defined in the SVG graphics. We put
	 * them into the {@link Node#getProperties()}.
	 * 
	 * @param attributes attributes of the elements
	 */
	private void buildDataStore(TYPE node, Map<String, String> attributes) {
		attributes.forEach((k, v) -> {
			if (k.startsWith("data-"))
				node.getProperties().put(k, v);
		});
	}

	
	protected abstract TYPE cloneNodeOriginal(TYPE original);
}
