package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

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
	public Class<Line> getType() {
		return Line.class;
	}

	@Override
	protected Line cloneShape(Line original) {
		Line clone = new Line();
		clone.setStartX(original.getStartX());
		clone.setStartY(original.getStartY());
		clone.setEndX(original.getEndX());
		clone.setEndY(original.getEndY());
		return clone;
	}

}
