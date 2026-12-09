package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.text.Text;

/**
 * SVG element converter for the {@code <tspan>} element, and for the anonymous
 * text runs that sit directly inside a {@code <text>} element.
 * <p>
 * A {@code <tspan>} becomes its own JavaFX {@link Text} node, because
 * {@code Text} is a leaf and cannot hold children. The nodes of one
 * {@code <text>} element are collected in a {@link javafx.scene.Group} and
 * positioned afterwards, once their widths are known.
 * </p>
 * <p>
 * Deliberately absent here: {@code x}, {@code y}, {@code dx} and {@code dy} are
 * NOT applied to the node. A run that omits them has to continue where the
 * previous one ended, which is only known during layout.
 * </p>
 *
 * @author boessu
 * @since 1.0
 */
public class SVGTspan extends SVGShape<Text> {

	/**
	 * Default constructor for creating an SVG tspan element converter.
	 */
	public SVGTspan() {
		super("tspan");
	}

	@Override
	protected Text create(Map<String, String> attributes) {
		Text text = new Text();
		text.setFont(font.begin(attributes));
		String decoration = textDecoration.get(attributes);
		if (decoration != null) {
			String d = decoration.toLowerCase(java.util.Locale.ROOT);
			if (d.contains("line-through"))
				text.setStrikethrough(true);
			if (d.contains("underline"))
				text.setUnderline(true);
		}
		return text;
	}

	/**
	 * Applies the character data collected for this run.
	 *
	 * @param node The JavaFX Text node created by {@link #create(Map)}
	 * @param text The text content to be displayed
	 */
	@Override
	public void end(javafx.scene.Node node, String text) {
		if (node instanceof Text fxtext) {
			fxtext.setText(text);
		}
	}

	@Override
	public Class<Text> getType() {
		return Text.class;
	}
}
