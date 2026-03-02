package ch.braincell.javafx.svg.elem;

import java.util.Map;

import ch.braincell.javafx.svg.elem.attr.SVGString;
import javafx.scene.shape.SVGPath;

public class SVG_Path extends SVGShape<SVGPath> {
	protected final static SVGString d = new SVGString("d");

	public SVG_Path() {
		super("path");
	}

	@Override
	protected SVGPath create(Map<String, String> attributes) {
		SVGPath path = new SVGPath();
		path.setContent(d.get(attributes));
		return path;
	}

	@Override
	public Class<SVGPath> getType() {
		return SVGPath.class;
	}

	@Override
	protected SVGPath cloneShape(SVGPath original) {
		SVGPath clone = new SVGPath();
		clone.setContent(original.getContent());
		return clone;
	}

}
