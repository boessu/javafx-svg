package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.shape.Line;

/**
 * SVG element converter for the {@code <line>} element. This class handles the
 * conversion of SVG line attributes into a JavaFX
 * {@link javafx.scene.shape.Line} node.
 * 
 * The {@code <line>} element defines a straight line segment between two
 * points. This implementation extracts the start and end coordinates from the
 * {@code x1}, {@code y1}, {@code x2}, and {@code y2} attributes and sets them
 * on the created {@link Line} instance.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;line x1="10" y1="10" x2="50" y2="50" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGLine extends SVGShape<Line> {

	/**
	 * Default constructor for creating an SVG line element converter. Initializes
	 * the converter with the tag name "line".
	 */
	public SVGLine() {
		super("line");
	}

	/**
	 * Creates a JavaFX {@link Line} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code x1} - start point x-coordinate</li>
	 *                   <li>{@code y1} - start point y-coordinate</li>
	 *                   <li>{@code x2} - end point x-coordinate</li>
	 *                   <li>{@code y2} - end point y-coordinate</li>
	 *                   </ul>
	 * @return A new {@link Line} instance with properties set according to the SVG
	 *         attributes
	 */
	@Override
	protected Line create(Map<String, String> attributes) {
		Line line = new Line();
		x1.set(line.startXProperty(), attributes);
		y1.set(line.startYProperty(), attributes);
		x2.set(line.endXProperty(), attributes);
		y2.set(line.endYProperty(), attributes);
		return line;
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Line}
	 */
	@Override
	public Class<Line> getType() {
		return Line.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Line} node.
	 * 
	 * @param original The original {@link Line} to be cloned
	 * @return A new {@link Line} instance with the same start and end coordinates
	 *         as the original
	 */
	@Override
	protected Line cloneShape(Line original) {
		Line clone = new Line();
		clone.setStartX(original.getStartX());
		clone.setStartY(original.getStartY());
		clone.setEndX(original.getEndX());
		clone.setEndY(original.getEndY());
		return clone;
	}
}
