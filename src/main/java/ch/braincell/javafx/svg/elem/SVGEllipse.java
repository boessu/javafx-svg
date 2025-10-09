package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.shape.Ellipse;

public class SVGEllipse extends SVGShape<Ellipse> {

	public SVGEllipse() {
		super("ellipse");
	}

	@Override
	protected Ellipse create(Attributes attributes) {
		Ellipse ellipse = new Ellipse();
		cx.set(ellipse.centerXProperty(), attributes);
		cy.set(ellipse.centerYProperty(), attributes);
		rx.set(ellipse.radiusXProperty(), attributes);
		ry.set(ellipse.radiusYProperty(), attributes);
		return ellipse;
	}

	@Override
	public Class<Ellipse> getType() {
		return Ellipse.class;
	}

	@Override
	protected Ellipse cloneShape(Ellipse original) {
		Ellipse clone = new Ellipse();
		clone.setCenterX(original.getCenterX());
		clone.setCenterY(original.getCenterY());
		clone.setRadiusX(original.getRadiusX());
		clone.setRadiusY(original.getRadiusY());
		return clone;
	}

}
