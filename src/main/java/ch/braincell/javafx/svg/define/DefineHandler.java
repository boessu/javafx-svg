package ch.braincell.javafx.svg.define;

import java.util.HashMap;
import java.util.Map;

import ch.braincell.javafx.svg.elem.SVGNode;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

public class DefineHandler {
	private Define activeContainer = null;
	private Define activeLeaf = null;
	private final Map<String, Define> defines;
	private boolean building = false;
	private final Map<String, SVGNode<?>> batchNodes;
	
	public DefineHandler(Map<String, SVGNode<?>> batchNodes) {
		this.batchNodes = batchNodes;
		defines = new HashMap<>();
	}
	
	public void clear() {
		activeContainer = null;
		activeLeaf = null;
		defines.clear();
	}

	public void startDefine() {
		building  = true;
	}
	
	public void start(Define define) {
		if (define.getId() != null)
			defines.put(define.getId(), define);
		if (activeContainer != null) {
			activeContainer.addChild(define);
		}
		if (define.isContainer()) {
			if (define.getId() != null) {
				activeContainer = define;
			}
		} else {
			activeLeaf = define;
		}
	}

	public void end(String text) {
	    if (activeLeaf != null) {
	        if (text != null) activeLeaf.setText(text);
	        activeLeaf = null;
	    } else if (activeContainer != null) {
	        // go back to parent if the container ends
	        activeContainer = activeContainer.getParent();
	    }
	}	
	public void endDefine() {
		building  = false;
	}

	public boolean inDefs() {
		return building;
	}
	
	public Define get(String id) {
		return defines.get(id);
	}
	
	public void debug() {
		System.out.println(defines);
	}

	public void applyClipAttribute(Node node, Map<String, String> attributes, EventHandler<? super MouseEvent> mouseEvent) {
		String clipValue = attributes.get("clip-path");
		if (clipValue != null && clipValue.startsWith("url(#")) {
			String id = clipValue.substring(5, clipValue.length() - 1);
			Define clipDef = get(id);
			if (clipDef != null) {
				Node clipNode = inflateDefine(clipDef, mouseEvent);
				node.setClip(clipNode);
			}
		}
	}
	
	/**
	 * Replicates a defined SVG element (from a {@code <defs>} block) into the
	 * active JavaFX scene graph.
	 * <p>
	 * This method resolves the {@code href} or {@code xlink:href} attribute,
	 * retrieves the {@link Define} template, and inflates it into a new
	 * {@link Node} tree. It also applies specific {@code <use>} transformations
	 * such as {@code x}, {@code y}, and {@code transform} attributes.
	 * </p>
	 * * @param attributes The attribute map of the {@code <use>} tag.
	 */
	public Node resolveUse(Map<String, String> attributes, EventHandler<? super MouseEvent> mouseEvent) {
		String referenceId = attributes.getOrDefault("href", attributes.get("xlink:href"));
		if (referenceId == null || !referenceId.startsWith("#"))
			return null;

		String idKey = referenceId.substring(1);
		Define def = get(idKey);
		if (def == null)
			return null;

		// 1. Inflate the template (this handles nested <use> inside the def!)
		Node replicatedNode = inflateDefine(def, mouseEvent);
		if (replicatedNode == null)
			return null;

		// 2. SVG Spec: x and y on <use> are an implicit TRANSLATE at the START of the
		// chain
		// Using Layout is fine, but if the node already has layout from the Def, we
		// must ADD to it
		if (attributes.containsKey("x")) {
			double posX = SVGNode.x.get(attributes, 0.0);
			replicatedNode.setLayoutX(replicatedNode.getLayoutX() + posX);
		}
		if (attributes.containsKey("y")) {
			double posY = SVGNode.y.get(attributes, 0.0);
			replicatedNode.setLayoutY(replicatedNode.getLayoutY() + posY);
		}

		// 3. Apply the 'transform' attribute of the <use> tag itself
		if (attributes.containsKey("transform"))
			replicatedNode.getTransforms().addAll(SVGNode.transform.get(attributes));

		// 4. Handle style and metadata
		String useStyle = SVGNode.style.get(attributes);
		if (useStyle != null && !useStyle.isBlank()) {
			String existingStyle = replicatedNode.getStyle();
			replicatedNode.setStyle((existingStyle == null ? "" : existingStyle) + useStyle);
		}

		return replicatedNode;
	}

	/**
	 * Recursively transforms a {@link Define} template into a JavaFX {@link Node}
	 * hierarchy.
	 * <p>
	 * This is the engine for the {@code <use>} tag. It identifies the correct
	 * {@link SVGNode} renderer for the element type, initializes the Node, and
	 * recursively processes children if the element is a container (like
	 * {@code <g>}).
	 * </p>
	 * * @param def The definition template to inflate.
	 * 
	 * @return A fully constructed JavaFX Node branch, or {@code null} if the
	 *         element type is unsupported.
	 */
	private Node inflateDefine(Define def, EventHandler<? super MouseEvent> mouseEvent) {
		if (def == null)
			return null;

		// IF the definition itself is a <use> tag (like in the European Flag)
		if ("use".equals(def.getElementName())) {
			return resolveUse(def.getAttributes(), mouseEvent);
		}

		// Handle <clipPath> as a container
		if ("clipPath".equals(def.getElementName())) {
			Group clipGroup = new Group();
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef, mouseEvent);
				if (childNode != null) {
					// IMPORTANT: JavaFX clips only work if the shape has a fill
					if (childNode instanceof Shape shape) {
						shape.setFill(Color.BLACK);
					}
					clipGroup.getChildren().add(childNode);
				}
			}
			return clipGroup;
		}

		// Standard rendering (Groups or Shapes)
		SVGNode<?> renderer = batchNodes.get(def.getElementName());

		if (renderer == null)
			return null;

		Node node = renderer.begin(def.getAttributes(), mouseEvent);

		// Handle Containers (Recursive step for children)
		if (def.isContainer() && node instanceof Group javafxGroup) {
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef, mouseEvent);
				if (childNode != null) {
					javafxGroup.getChildren().add(childNode);
				}
			}
		}

		// Handle Text content
		if (def.getText() != null && !def.getText().isBlank()) {
			renderer.end(node, def.getText());
		}

		return node;
	}
}
