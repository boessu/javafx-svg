package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGType;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class SVGText extends SVGShape<Text> {

	AttrFont font = new AttrFont();
	
	public SVGText() {
		super("text");
	}

	@Override
	protected Text create(Attributes attributes) {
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

	@Override
	public void end(Node node, String text) {
		if (node instanceof Text fxtext) {
			fxtext.setText(text);
			if (fxtext.getFill() == null)
				fxtext.setFill(Color.BLACK);
		}
	}

	@Override
	public Class<Text> getType() {
		return Text.class;
	}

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
