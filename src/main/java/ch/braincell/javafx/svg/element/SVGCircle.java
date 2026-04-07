package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.shape.Circle;

/**
 * SVG element converter for the {@code <circle>} element. This class handles
 * the conversion of SVG circle attributes into a JavaFX
 * {@link javafx.scene.shape.Circle} node.
 * 
 * The {@code cx}, {@code cy}, and {@code r} attributes define the circle's
 * center position and radius. This implementation extracts these attributes
 * using the static attribute handlers and sets them on the created
 * {@link Circle} instance.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;circle cx="50" cy="50" r="25" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGCircle extends SVGShape<Circle> {

	/**
	 * Default constructor for creating an SVG circle element converter. Initializes
	 * the converter with the tag name "circle".
	 */
	public SVGCircle() {
		super("circle");
	}

	/**
	 * Creates a JavaFX {@link Circle} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code cx} - circle center x-coordinate</li>
	 *                   <li>{@code cy} - circle center y-coordinate</li>
	 *                   <li>{@code r} - circle radius</li>
	 *                   </ul>
	 * @return A new {@link Circle} instance with properties set according to the
	 *         SVG attributes
	 */
	@Override
	protected Circle create(Map<String, String> attributes) {
		Circle circle = new Circle();
		cx.set(circle.centerXProperty(), attributes);
		cy.set(circle.centerYProperty(), attributes);
		r.set(circle.radiusProperty(), attributes);
		return circle;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Circle}
	 */
	@Override
	public Class<Circle> getType() {
		return Circle.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Circle} node.
	 * 
	 * @param original The original {@link Circle} to be cloned
	 * @return A new {@link Circle} instance with the same center coordinates and
	 *         radius as the original
	 */
	@Override
	protected Circle cloneShape(Circle original) {
		Circle clone = new Circle();
		clone.setCenterX(original.getCenterX());
		clone.setCenterY(original.getCenterY());
		clone.setRadius(original.getRadius());
		return clone;
	}
}
