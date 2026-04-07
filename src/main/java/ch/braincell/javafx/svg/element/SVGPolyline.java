package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.shape.Polyline;

/**
 * SVG element converter for the {@code <polyline>} element. This class handles
 * the conversion of SVG polyline attributes into a JavaFX
 * {@link javafx.scene.shape.Polyline} node.
 * 
 * The {@code <polyline>} element defines a shape with straight sides, where the
 * vertices are specified using the {@code points} attribute. Unlike
 * {@code <polygon>}, a polyline is an open shape that does not automatically
 * close to form a complete polygon. This implementation extracts the coordinate
 * pairs from the points attribute and sets them on the created {@link Polyline}
 * instance.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;polyline points="10,10 20,10 20,20 10,20" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGPolyline extends SVGShape<Polyline> {

	/**
	 * Default constructor for creating an SVG polyline element converter.
	 * Initializes the converter with the tag name "polyline".
	 */
	public SVGPolyline() {
		super("polyline");
	}

	/**
	 * Creates a JavaFX {@link Polyline} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code points} - comma-separated list of x,y coordinate
	 *                   pairs</li>
	 *                   </ul>
	 * @return A new {@link Polyline} instance with vertices set according to the
	 *         SVG points attribute
	 */
	@Override
	protected Polyline create(Map<String, String> attributes) {
		Polyline polyline = new Polyline();
		polyline.getPoints().addAll(points.get(attributes));
		return polyline;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Polyline}
	 */
	@Override
	public Class<Polyline> getType() {
		return Polyline.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Polyline} node.
	 * 
	 * @param original The original {@link Polyline} to be cloned
	 * @return A new {@link Polyline} instance with the same vertices as the
	 *         original
	 */
	@Override
	protected Polyline cloneShape(Polyline original) {
		Polyline clone = new Polyline();
		clone.getPoints().addAll(original.getPoints());
		return clone;
	}
}
