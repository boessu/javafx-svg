package ch.braincell.javafx.svg.element;

import java.util.List;
import java.util.Map;

import ch.braincell.javafx.svg.attribute.SVGCSS;
import ch.braincell.javafx.svg.attribute.SVGDouble;
import ch.braincell.javafx.svg.attribute.SVGLength;
import ch.braincell.javafx.svg.attribute.SVGString;
import ch.braincell.javafx.svg.attribute.SVGStringList;
import ch.braincell.javafx.svg.attribute.SVGTransform;
import ch.braincell.javafx.svg.loader.MouseEventHandler;
import javafx.scene.Group;
import javafx.scene.Node;

/**
 * Abstract base class for converting SVG elements that represent graphical
 * nodes into JavaFX Node objects. This class provides common functionality for
 * handling node-specific attributes such as ID, style, class, transform, and
 * data attributes. It extends {@link SVGElement} to provide the basic
 * conversion framework while adding node-specific processing capabilities.
 * 
 * The key features of this class include:
 * <ul>
 * <li>Handling standard node attributes like {@code id}, {@code class},
 * {@code style}, and {@code transform}</li>
 * <li>Support for data attributes through the "data-" prefix</li>
 * <li>Mouse event handling capabilities via {@link MouseEventHandler}</li>
 * <li>Cloning functionality to create deep copies of nodes</li>
 * </ul>
 * 
 * @param <TYPE> The type of JavaFX Node that this converter creates
 * 
 * @author boessu
 * @since 1.0
 */
public abstract class SVGNode<TYPE extends Node> extends SVGElement<TYPE> {
	/**
	 * SVG attribute handler for the {@code id} attribute which uniquely identifies
	 * an element.
	 */
	protected final static SVGString id = new SVGString("id");

	/**
	 * SVG attribute handler for the {@code style} attribute which contains
	 * CSS-style properties.
	 */
	public final static SVGCSS style = new SVGCSS("style");

	/**
	 * SVG attribute handler for the {@code class} attribute which assigns one or
	 * more class names.
	 */
	protected final static SVGStringList styleClass = new SVGStringList("class");

	/**
	 * SVG attribute handler for the {@code href} attribute used in various SVG
	 * elements.
	 */
	protected final static SVGString href = new SVGString("href");

	/**
	 * SVG attribute handler for the {@code xlink:href} attribute which specifies
	 * the URI of an image or other resource.
	 */
	protected final static SVGString xhref = new SVGString("xlink:href");

	/**
	 * SVG attribute handler for the {@code x} attribute which defines the
	 * x-coordinate position.
	 */
	public final static SVGLength x = new SVGLength("x");

	/**
	 * SVG attribute handler for the {@code y} attribute which defines the
	 * y-coordinate position.
	 */
	public final static SVGLength y = new SVGLength("y");

	/**
	 * SVG attribute handler for the {@code width} attribute which defines the width
	 * dimension.
	 */
	public final static SVGLength width = new SVGLength("width");

	/**
	 * SVG attribute handler for the {@code height} attribute which defines the
	 * height dimension.
	 */
	public final static SVGLength height = new SVGLength("height");

	/**
	 * SVG attribute handler for the {@code transform} attribute which applies
	 * transformations to elements.
	 */
	public final static SVGTransform transform = SVGTransform.transform;

	// text specific attributes
	/**
	 * SVG attribute handler for the {@code text-decoration} attribute which
	 * controls text decoration styles.
	 */
	protected final static SVGString textDecoration = new SVGString("text-decoration");

	/**
	 * Font attribute handler used specifically for text elements to convert
	 * font-related attributes into JavaFX Font objects.
	 */
	protected final static AttrFont font = new AttrFont();

	/**
	 * SVG attribute handler for the {@code opacity} attribute, which fades the
	 * element as a whole. Unlike {@code fill-opacity} it is not inherited: a group
	 * composites its finished content, it does not pass the value on.
	 */
	protected final static SVGDouble opacity = new SVGDouble("opacity");

	/**
	 * Constructs an SVG node converter with the specified qualified name.
	 * 
	 * @param qName The tag name of the SVG element (e.g., "circle", "rect", "text")
	 */
	protected SVGNode(String qName) {
		super(qName);
	}

	/**
	 * Creates a JavaFX Node from the provided SVG attributes and applies common
	 * node-specific properties. This method handles standard node attributes like
	 * ID, style, class, transform, and data attributes. It calls the abstract
	 * {@link #create(Map)} method to create the specific node type.
	 * 
	 * @param attributes Map containing SVG element attributes
	 * @return A new JavaFX Node instance with properties set according to the SVG
	 *         attributes
	 */
	@Override
	public TYPE begin(Map<String, String> attributes) {
		TYPE node = super.begin(attributes);
		node.setId(id.get(attributes));
		node.setStyle(style.get(attributes));
		style.resolveWhenComplete(attributes, node::setStyle);
		String display = attributes.get("display");
		if (display != null && display.trim().equalsIgnoreCase("none")) {
			node.setVisible(false);
		}
		String visibility = inlineStyleValue(attributes.get("style"), "visibility");
		if (visibility == null || visibility.equalsIgnoreCase("inherit")
				|| visibility.equalsIgnoreCase("unset")) {
			visibility = attributes.get("visibility");
		} else if (visibility.equalsIgnoreCase("initial")) {
			visibility = "visible";
		}
		// Groups stay visible so descendants can override inherited visibility.
		if (!(node instanceof Group) && visibility != null
				&& (visibility.trim().equalsIgnoreCase("hidden")
						|| visibility.trim().equalsIgnoreCase("collapse"))) {
			node.setVisible(false);
		}
		opacity.set(node.opacityProperty(), attributes);
		node.getStyleClass().addAll(styleClass.get(attributes, List.of()));
		node.getTransforms().addAll(transform.get(attributes));
		buildDataStore(node, attributes);
		return node;
	}

	private static String inlineStyleValue(String style, String property) {
		if (style == null || style.isBlank()) {
			return null;
		}
		String value = null;
		for (String declaration : style.split(";")) {
			int colon = declaration.indexOf(':');
			if (colon >= 0 && declaration.substring(0, colon).trim().equals(property)) {
				value = declaration.substring(colon + 1).trim();
			}
		}
		return value;
	}

	/**
	 * Creates a JavaFX Node from the provided SVG attributes and applies common
	 * node-specific properties, including mouse event handlers.
	 * 
	 * @param attributes Map containing SVG element attributes
	 * @param mouse      Mouse event handler containing click, enter, and exit event
	 *                   handlers
	 * @return A new JavaFX Node instance with properties set according to the SVG
	 *         attributes and mouse handlers
	 */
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

	/**
	 * Processes the completed JavaFX node and any associated text content. This
	 * method is called during the "end" phase of element processing, typically
	 * after all child elements have been processed. For nodes that don't require
	 * text processing, this method does nothing by default.
	 * 
	 * @param element The JavaFX node that was created by the {@link #create(Map)}
	 *                method
	 * @param text    The text content associated with this element (may be null or
	 *                empty)
	 */
	@Override
	public void end(Node element, String text) {
		// do nothing.
	}

	/**
	 * Processes the completed JavaFX node, with the attributes that produced it
	 * still at hand. Elements that turn their character data into child nodes need
	 * them to style those children.
	 *
	 * @param element    The JavaFX node that was created by the
	 *                   {@link #create(Map)} method
	 * @param text       The text content associated with this element (may be null
	 *                   or empty)
	 * @param attributes The attributes of the element
	 */
	public void end(Node element, String text, Map<String, String> attributes) {
		end(element, text);
	}

	/**
	 * Builds a data store of "data-" attributes defined in the SVG graphics. These
	 * attributes are stored in the node's properties map for later retrieval.
	 * 
	 * @param node       The JavaFX Node to which the data attributes will be added
	 * @param attributes Map containing SVG element attributes
	 */
	private void buildDataStore(TYPE node, Map<String, String> attributes) {
		attributes.forEach((k, v) -> {
			if (k.startsWith("data-"))
				node.getProperties().put(k, v);
		});
	}
}
