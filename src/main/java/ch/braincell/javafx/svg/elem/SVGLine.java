package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.Node;
import javafx.scene.shape.Line;

public class SVGLine extends SVGShape<Line>{

	public SVGLine() {
		super("line");
	}

	@Override
	protected Line create(Attributes attributes) {
		Line line = new Line();
		x1.set(line.startXProperty(), attributes);
		y1.set(line.startYProperty(), attributes);
		x2.set(line.endXProperty(), attributes);
		y2.set(line.endYProperty(), attributes);
		return line;
	}

	@Override
	public void end(Node element, String text) {
		// do nothing.
	}

}
