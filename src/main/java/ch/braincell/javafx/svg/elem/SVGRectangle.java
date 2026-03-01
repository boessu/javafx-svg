package ch.braincell.javafx.svg.elem;

import java.util.Map;

import javafx.scene.shape.Rectangle;

public class SVGRectangle extends SVGShape<Rectangle> {

	public SVGRectangle() {
		super("rect");
	}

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

	@Override
	public Class<Rectangle> getType() {
		return Rectangle.class;
	}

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
