package ch.braincell.javafx.svg.elem;

import java.util.Map;

import javafx.scene.shape.Circle;

public class SVGCircle extends SVGShape<Circle> {

	public SVGCircle() {
		super("circle");
	}

	@Override
	protected Circle create(Map<String, String> attributes) {
		Circle circle = new Circle();
		cx.set(circle.centerXProperty(), attributes);
		cy.set(circle.centerYProperty(), attributes);
		r.set(circle.radiusProperty(), attributes);
		return circle;
	}

	@Override
	public Class<Circle> getType() {
		return Circle.class;
	}

	@Override
	protected Circle cloneShape(Circle original) {
		Circle clone = new Circle();
		clone.setCenterX(original.getCenterX());
		clone.setCenterY(original.getCenterY());
		clone.setRadius(original.getRadius());
		return clone;
	}
}
