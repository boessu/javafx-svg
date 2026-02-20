package ch.braincell.javafx.svg.elem;

import java.util.Map;

import javafx.scene.Group;

public class SVGGroup extends SVGNode<Group> {

	public SVGGroup() {
		super("g");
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

	@Override
	protected Group cloneNodeOriginal(Group original) {
		Group clone = new Group();
		return clone;
	}

}
