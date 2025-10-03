package ch.braincell.javafx.svg.elem;

import org.xml.sax.Attributes;

import javafx.scene.Group;

public class SVGGroup extends SVGNode<Group> {

	public SVGGroup() {
		super("g");
	}

	@Override
	protected Group create(Attributes attributes) {
		Group group = new Group();
		
		return group;
	}

}
