package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGType;
import javafx.scene.shape.SVGPath;

public class SVG_Path extends SVGShape<SVGPath> {
	protected final static SVGObject<String> d = new SVGObject<>("d", SVGType.toString);

	public SVG_Path() {
		super("path");
	}

	@Override
	protected SVGPath create(Attributes attributes) {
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
