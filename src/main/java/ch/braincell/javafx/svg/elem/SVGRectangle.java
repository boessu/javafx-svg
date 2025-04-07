package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.Node;
import javafx.scene.shape.Rectangle;

public class SVGRectangle extends SVGShape<Rectangle>{

	public SVGRectangle() {
		super("rect");
	}

	@Override
	protected Rectangle create(Attributes attributes) {
		Rectangle rect = new Rectangle();
		x.set(rect.xProperty(), attributes);
		y.set(rect.yProperty(), attributes);
		width.set(rect.widthProperty(), attributes);
		height.set(rect.heightProperty(), attributes);
		rx.set(rect.arcWidthProperty(), attributes);
		ry.set(rect.arcHeightProperty(), attributes);
		
		return rect;
	}

	@Override
	public void end(Node element, String text) {
		// do nothing.
	}

}
