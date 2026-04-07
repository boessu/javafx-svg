package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.Group;

/**
 * SVG element converter for the {@code <g>} (group) element. This class handles
 * the conversion of SVG group attributes into a JavaFX
 * {@link javafx.scene.Group} node.
 * 
 * The {@code <g>} element is used to group SVG elements together. This
 * implementation creates a {@link Group} node that can contain other JavaFX
 * nodes, preserving the hierarchical structure of grouped SVG elements. The
 * group itself can have attributes like {@code id}, {@code class},
 * {@code style}, and {@code transform} that apply to all child elements within
 * the group.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;g id="group1" class="my-group"&gt;
 *   &lt;circle cx="10" cy="10" r="5" /&gt;
 *   &lt;rect x="20" y="20" width="10" height="10" /&gt;
 * &lt;/g&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGGroup extends SVGNode<Group> {

	/**
	 * Default constructor for creating an SVG group element converter. Initializes
	 * the converter with the tag name "g".
	 */
	public SVGGroup() {
		super("g");
	}

	/**
	 * Creates a JavaFX {@link Group} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes (id, class, style,
	 *                   transform)
	 * @return A new {@link Group} instance with properties set according to the SVG
	 *         attributes
	 */
	@Override
	protected Group create(Map<String, String> attributes) {
		Group group = new Group();

		return group;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Group}
	 */
	@Override
	public Class<Group> getType() {
		return Group.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Group} node.
	 * 
	 * @param original The original {@link Group} to be cloned
	 * @return A new {@link Group} instance with the same properties as the original
	 */
	@Override
	protected Group cloneNodeOriginal(Group original) {
		Group clone = new Group();
		return clone;
	}
}
