package ch.braincell.javafx.svg.elem;

import java.util.Map;

import ch.braincell.javafx.svg.elem.attr.SVGDouble;
import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGString;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/**
 * TODO: Should be more of a sort of an SVGObject like SVGTransform?
 */
public class AttrFont extends SVGElement<Font> {
	protected final static SVGString fontFamily = new SVGString("font-family");
	protected final static SVGObject<FontWeight> fontWeight = new SVGObject<>("font-weight",
			fw -> FontWeight.findByName(fw));
	protected final static SVGObject<FontPosture> fontStyle = new SVGObject<>("font-style",
			fs -> FontPosture.findByName(fs));
	protected final static SVGDouble fontSize = new SVGDouble("font-size");

	protected AttrFont() {
		super("fontattributes");
	}

	@Override
	protected Font create(Map<String, String> attributes) {
		return Font.font(//
				fontFamily.get(attributes), //
				fontWeight.get(attributes, FontWeight.NORMAL), //
				fontStyle.get(attributes, FontPosture.REGULAR), //
				fontSize.get(attributes, 12.0));
	}

	@Override
	public void end(Font element, String text) {
		// do nothing.
	}

	@Override
	public Class<Font> getType() {
		return Font.class;
	}
}
