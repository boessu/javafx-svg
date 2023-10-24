package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.Node;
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
	public void end(Node element, String text) {
		// do nothing.
	}

}
