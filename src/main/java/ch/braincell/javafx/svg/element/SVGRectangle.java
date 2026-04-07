package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.shape.Rectangle;

/**
 * SVG element converter for the {@code <rect>} element. This class handles the
 * conversion of SVG rectangle attributes into a JavaFX
 * {@link javafx.scene.shape.Rectangle} node.
 * 
 * The {@code <rect>} element defines a rectangle with position and size
 * specified by the {@code x}, {@code y}, {@code width}, and {@code height}
 * attributes. Additionally, optional rounded corners can be specified using the
 * {@code rx} and {@code ry} attributes. This implementation extracts these
 * attributes using the static attribute handlers and sets them on the created
 * {@link Rectangle} instance.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;rect x="10" y="10" width="100" height="50" rx="5" ry="5" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGRectangle extends SVGShape<Rectangle> {

	/**
	 * Default constructor for creating an SVG rectangle element converter.
	 * Initializes the converter with the tag name "rect".
	 */
	public SVGRectangle() {
		super("rect");
	}

	/**
	 * Creates a JavaFX {@link Rectangle} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code x} - x-coordinate of top-left corner</li>
	 *                   <li>{@code y} - y-coordinate of top-left corner</li>
	 *                   <li>{@code width} - rectangle width</li>
	 *                   <li>{@code height} - rectangle height</li>
	 *                   <li>{@code rx} - horizontal radius for rounded corners</li>
	 *                   <li>{@code ry} - vertical radius for rounded corners</li>
	 *                   </ul>
	 * @return A new {@link Rectangle} instance with properties set according to the
	 *         SVG attributes
	 */
	@Override
	protected Rectangle create(Map<String, String> attributes) {
		Rectangle rect = new Rectangle();
		x.set(rect.xProperty(), attributes);
		y.set(rect.yProperty(), attributes);
		width.set(rect.widthProperty(), attributes);
		height.set(rect.heightProperty(), attributes);
		rx.set(rect.arcWidthProperty(), attributes);
		ry.set(rect.arcHeightProperty(), attributes);

		return rect;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Rectangle}
	 */
	@Override
	public Class<Rectangle> getType() {
		return Rectangle.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Rectangle} node.
	 * 
	 * @param original The original {@link Rectangle} to be cloned
	 * @return A new {@link Rectangle} instance with the same position, size, and
	 *         corner radii as the original
	 */
	@Override
	protected Rectangle cloneShape(Rectangle original) {
		Rectangle clone = new Rectangle();
		clone.setX(original.getX());
		clone.setY(original.getY());
		clone.setWidth(original.getWidth());
		clone.setHeight(original.getHeight());
		clone.setArcWidth(original.getArcWidth());
		clone.setArcHeight(original.getArcHeight());
		return clone;
	}
}
