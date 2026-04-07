package ch.braincell.javafx.svg.element;

import java.util.Map;

import ch.braincell.javafx.svg.attribute.SVGObject;
import ch.braincell.javafx.svg.attribute.SVGString;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

/**
 * SVG element converter for the {@code <path>} element. This class handles the
 * conversion of SVG path data into a JavaFX {@link javafx.scene.shape.SVGPath}
 * node.
 * 
 * The {@code d} attribute contains the path data that defines the shape's
 * geometry. This implementation extracts the path data using the static
 * {@link #d} attribute handler and sets it on the created {@link SVGPath}
 * instance.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;path d="M 10 10 L 20 20" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVG_Path extends SVGShape<SVGPath> {
	/**
	 * SVG attribute handler for the {@code d} attribute which contains the path
	 * data. This is the primary attribute used to define the shape of a path
	 * element.
	 */
	protected final static SVGString d = new SVGString("d");

	/**
	 * SVG attribute handler for the {@code fill-rule} attribute which defines how
	 * the interior of a shape is determined. This attribute controls whether a
	 * point is considered inside or outside a shape when filling, particularly
	 * important for complex shapes with overlapping paths.
	 */
	protected final static SVGObject<FillRule> fillRule = new SVGObject<>("fill-rule", filler -> {
		return switch (filler) {
		case "evenodd" -> FillRule.EVEN_ODD;
		default -> FillRule.NON_ZERO;
		};
	});

	/**
	 * Default constructor for creating an SVG path element converter. Initializes
	 * the converter with the tag name "path".
	 */
	public SVG_Path() {
		super("path");
	}

	/**
	 * Creates a JavaFX {@link SVGPath} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes, including the "d"
	 *                   attribute which contains the path data
	 * @return A new {@link SVGPath} instance with its content set to the path data
	 */
	@Override
	protected SVGPath create(Map<String, String> attributes) {
		SVGPath path = new SVGPath();
		fillRule.set(path.fillRuleProperty(), attributes);
		path.setContent(d.get(attributes));
		return path;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link SVGPath}
	 */
	@Override
	public Class<SVGPath> getType() {
		return SVGPath.class;
	}

	/**
	 * Creates a deep copy of an existing {@link SVGPath} node.
	 * 
	 * @param original The original {@link SVGPath} to be cloned
	 * @return A new {@link SVGPath} instance with the same content as the original
	 */
	@Override
	protected SVGPath cloneShape(SVGPath original) {
		SVGPath clone = new SVGPath();
		clone.setContent(original.getContent());
		return clone;
	}
}
