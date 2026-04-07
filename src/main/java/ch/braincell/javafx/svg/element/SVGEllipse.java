package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.shape.Ellipse;

/**
 * SVG element converter for the {@code <ellipse>} element. This class handles
 * the conversion of SVG ellipse attributes into a JavaFX
 * {@link javafx.scene.shape.Ellipse} node.
 * 
 * The {@code cx}, {@code cy}, {@code rx}, and {@code ry} attributes define the
 * ellipse's center position and radii along the x and y axes. This
 * implementation extracts these attributes using the static attribute handlers
 * and sets them on the created {@link Ellipse} instance.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;ellipse cx="50" cy="50" rx="25" ry="15" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGEllipse extends SVGShape<Ellipse> {

	/**
	 * Default constructor for creating an SVG ellipse element converter.
	 * Initializes the converter with the tag name "ellipse".
	 */
	public SVGEllipse() {
		super("ellipse");
	}

	/**
	 * Creates a JavaFX {@link Ellipse} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code cx} - ellipse center x-coordinate</li>
	 *                   <li>{@code cy} - ellipse center y-coordinate</li>
	 *                   <li>{@code rx} - horizontal radius</li>
	 *                   <li>{@code ry} - vertical radius</li>
	 *                   </ul>
	 * @return A new {@link Ellipse} instance with properties set according to the
	 *         SVG attributes
	 */
	@Override
	protected Ellipse create(Map<String, String> attributes) {
		Ellipse ellipse = new Ellipse();
		cx.set(ellipse.centerXProperty(), attributes);
		cy.set(ellipse.centerYProperty(), attributes);
		rx.set(ellipse.radiusXProperty(), attributes);
		ry.set(ellipse.radiusYProperty(), attributes);
		return ellipse;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Ellipse}
	 */
	@Override
	public Class<Ellipse> getType() {
		return Ellipse.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Ellipse} node.
	 * 
	 * @param original The original {@link Ellipse} to be cloned
	 * @return A new {@link Ellipse} instance with the same center coordinates and
	 *         radii as the original
	 */
	@Override
	protected Ellipse cloneShape(Ellipse original) {
		Ellipse clone = new Ellipse();
		clone.setCenterX(original.getCenterX());
		clone.setCenterY(original.getCenterY());
		clone.setRadiusX(original.getRadiusX());
		clone.setRadiusY(original.getRadiusY());
		return clone;
	}
}
