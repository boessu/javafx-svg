package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

/**
 * SVG element converter for the {@code <text>} element. This class handles the
 * conversion of SVG text attributes into a JavaFX
 * {@link javafx.scene.text.Text} node.
 * 
 * The {@code <text>} element defines text content that can be positioned using
 * {@code x} and {@code y} attributes. It also supports text decoration styles
 * like underline and strikethrough through the {@code text-decoration}
 * attribute. Font properties are handled through the shared {@link AttrFont}
 * converter, which processes font-related attributes to create a JavaFX
 * {@link javafx.scene.text.Font} object.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;text x="10" y="20" font-family="Arial" font-size="12" fill="black"&gt;Hello World&lt;/text&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGText extends SVGShape<Text> {

	/**
	 * Default constructor for creating an SVG text element converter. Initializes
	 * the converter with the tag name "text".
	 */
	public SVGText() {
		super("text");
	}

	/**
	 * Creates a JavaFX {@link Text} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code x} - x-coordinate of text position</li>
	 *                   <li>{@code y} - y-coordinate of text position</li>
	 *                   <li>Font-related attributes (font-family, font-size,
	 *                   font-weight, etc.)</li>
	 *                   <li>Text decoration attributes (text-decoration)</li>
	 *                   </ul>
	 * @return A new {@link Text} instance with properties set according to the SVG
	 *         attributes
	 */
	@Override
	protected Text create(Map<String, String> attributes) {
		Text text = new Text();
		x.set(text.xProperty(), attributes);
		y.set(text.yProperty(), attributes);
		text.setFont(font.begin(attributes));
		String decoration = textDecoration.get(attributes);
		if (decoration != null)
			switch (decoration) {
			case "line-through":
				text.setStrikethrough(true);
				break;
			case "underline":
			case "wavy underline":
				text.setUnderline(true);
				break;
			}

		return text;
	}

	/**
	 * Processes the completed JavaFX Text node and applies any associated text
	 * content. This method sets the actual text content and ensures a default black
	 * fill color if no fill was specified.
	 * 
	 * @param node The JavaFX Text node that was created by the {@link #create(Map)}
	 *             method
	 * @param text The text content to be displayed in the Text node
	 */
	@Override
	public void end(Node node, String text) {
		if (node instanceof Text fxtext) {
			fxtext.setText(text);
			if (fxtext.getFill() == null)
				fxtext.setFill(Color.BLACK);
		}
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Text}
	 */
	@Override
	public Class<Text> getType() {
		return Text.class;
	}

	/**
	 * Creates a deep copy of an existing {@link Text} node.
	 * 
	 * @param original The original {@link Text} to be cloned
	 * @return A new {@link Text} instance with the same position, font, decoration,
	 *         and text content as the original
	 */
	@Override
	protected Text cloneShape(Text original) {
		Text clone = new Text();
		clone.setX(original.getX());
		clone.setY(original.getY());
		clone.setFont(original.getFont());
		clone.setStrikethrough(original.isStrikethrough());
		clone.setUnderline(original.isUnderline());
		clone.setText(original.getText());
		return clone;
	}
}
