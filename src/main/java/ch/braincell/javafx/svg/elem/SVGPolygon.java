package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.Node;
import javafx.scene.shape.Polygon;

public class SVGPolygon extends SVGShape<Polygon> {

	public SVGPolygon() {
		super("polygon");
	}

	@Override
	protected Polygon create(Attributes attributes) {
		Polygon polygon = new Polygon();
		polygon.getPoints().addAll(points.get(attributes));
		return polygon;
	}

	@Override
	public void end(Node element, String text) {
		// do nothing.
	}

}
