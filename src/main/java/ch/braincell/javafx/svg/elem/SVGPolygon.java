package ch.braincell.javafx.svg.elem;

import java.util.Map;

import javafx.scene.shape.Polygon;

public class SVGPolygon extends SVGShape<Polygon> {

	public SVGPolygon() {
		super("polygon");
	}

	@Override
	protected Polygon create(Map<String, String> attributes) {
		Polygon polygon = new Polygon();
		polygon.getPoints().addAll(points.get(attributes));
		return polygon;
	}

	@Override
	public Class<Polygon> getType() {
		return Polygon.class;
	}

	@Override
	protected Polygon cloneShape(Polygon original) {
		Polygon clone = new Polygon();
		clone.getPoints().addAll(original.getPoints());
		return clone;
	}

}
