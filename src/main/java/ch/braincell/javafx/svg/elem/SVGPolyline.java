package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.shape.Polyline;

public class SVGPolyline extends SVGShape<Polyline> {

	public SVGPolyline() {
		super("polyline");
	}

	@Override
	protected Polyline create(Attributes attributes) {
		Polyline polyline = new Polyline();
		polyline.getPoints().addAll(points.get(attributes));
		return polyline;
	}

}
