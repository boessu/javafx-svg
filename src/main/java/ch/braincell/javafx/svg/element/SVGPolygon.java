package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.shape.Polygon;

/**
 * SVG element converter for the {@code <polygon>} element. This class handles
 * the conversion of SVG polygon attributes into a JavaFX
 * {@link javafx.scene.shape.Polygon} node.
 * 
 * The {@code <polygon>} element defines a closed shape with straight sides,
 * where the vertices are specified using the {@code points} attribute. This
 * implementation extracts the coordinate pairs from the points attribute and
 * sets them on the created {@link Polygon} instance.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;polygon points="10,10 20,10 20,20 10,20" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGPolygon extends SVGShape<Polygon> {

	/**
	 * Default constructor for creating an SVG polygon element converter.
	 * Initializes the converter with the tag name "polygon".
	 */
	public SVGPolygon() {
		super("polygon");
	}

	/**
	 * Creates a JavaFX {@link Polygon} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code points} - comma-separated list of x,y coordinate
	 *                   pairs</li>
	 *                   </ul>
	 * @return A new {@link Polygon} instance with vertices set according to the SVG
	 *         points attribute
	 */
	@Override
	protected Polygon create(Map<String, String> attributes) {
		Polygon polygon = new Polygon();
		polygon.getPoints().addAll(points.get(attributes));
		return polygon;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Polygon}
	 */
	@Override
	public Class<Polygon> getType() {
		return Polygon.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Polygon} node.
	 * 
	 * @param original The original {@link Polygon} to be cloned
	 * @return A new {@link Polygon} instance with the same vertices as the original
	 */
	@Override
	protected Polygon cloneShape(Polygon original) {
		Polygon clone = new Polygon();
		clone.getPoints().addAll(original.getPoints());
		return clone;
	}
}
