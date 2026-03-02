package ch.braincell.javafx.svg.elem;

import java.util.List;
import java.util.Map;

import ch.braincell.javafx.svg.elem.attr.SVGCSS;
import ch.braincell.javafx.svg.elem.attr.SVGLength;
import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGString;
import ch.braincell.javafx.svg.elem.attr.SVGStringList;
import ch.braincell.javafx.svg.elem.attr.SVGTransform;
import ch.braincell.javafx.svg.loader.MouseEventHandler;
import javafx.scene.Node;

public abstract class SVGNode<TYPE extends Node> extends SVGElement<TYPE> {
	protected final static SVGString id = new SVGString("id");
	public final static SVGCSS style = new SVGCSS("style");
	protected final static SVGStringList styleClass = new SVGStringList("class");
	protected final static SVGString href = new SVGString("href");
	protected final static SVGString xhref = new SVGString("xlink:href");
	public final static SVGLength x = new SVGLength("x");
	public final static SVGLength y = new SVGLength("y");
	public final static SVGLength width = new SVGLength("width");
	public final static SVGLength height = new SVGLength("height");
	public final static SVGTransform transform = SVGTransform.transform;

	// text specific attributes
	protected final static SVGObject<String> textDecoration = new SVGString("text-decoration");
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

	public final TYPE begin(Map<String, String> attributes, MouseEventHandler mouse) {
		TYPE node = begin(attributes);
		if (mouse.onClick() != null)
			node.setOnMouseClicked(mouse.onClick());
		if (mouse.onEntered() != null)
			node.setOnMouseEntered(mouse.onEntered());
		if (mouse.onExited() != null)
			node.setOnMouseExited(mouse.onExited());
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
