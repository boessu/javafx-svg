package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.shape.Circle;

public class SVGCircle extends SVGShape<Circle> {

	public SVGCircle() {
		super("circle");
	}

	@Override
	protected Circle create(Attributes attributes) {
		Circle circle = new Circle();
		cx.set(circle.centerXProperty(), attributes);
		cy.set(circle.centerYProperty(), attributes);
		r.set(circle.radiusProperty(), attributes);
		return circle;
	}
}
