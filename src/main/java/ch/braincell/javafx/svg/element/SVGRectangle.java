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

		Double radiusX = rx.get(attributes);
		Double radiusY = ry.get(attributes);
		if (radiusX == null && radiusY != null) {
			radiusX = radiusY;
		} else if (radiusY == null && radiusX != null) {
			radiusY = radiusX;
		}
		if (radiusX != null && radiusY != null) {
			double rectWidth = width.get(attributes, 0.0);
			double rectHeight = height.get(attributes, 0.0);
			rect.setArcWidth(2 * Math.clamp(radiusX, 0.0, Math.max(0.0, rectWidth / 2)));
			rect.setArcHeight(2 * Math.clamp(radiusY, 0.0, Math.max(0.0, rectHeight / 2)));
		}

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
}
