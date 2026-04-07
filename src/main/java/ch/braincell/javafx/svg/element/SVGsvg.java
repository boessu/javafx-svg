package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.Group;

public class SVGsvg extends SVGNode<Group> {
	
	protected SVGsvg() {
		super("svg");
	}

	@Override
	protected Group cloneNodeOriginal(Group original) {
		Group clone = new Group();
		return clone;
	}

	@Override
	protected Group create(Map<String, String> attributes) {
		Group group = new Group();

		return group;
	}

	@Override
	public Class<Group> getType() {
		return Group.class;
	}

}
