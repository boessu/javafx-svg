package ch.braincell.javafx.svg.define;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import ch.braincell.javafx.svg.element.SVGNode;
import ch.braincell.javafx.svg.loader.MouseEventHandler;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.scene.transform.Translate;

/**
 * Handles the parsing and management of SVG definitions within {@code <defs>}
 * sections and processes {@code <use>} references to replicate defined elements
 * in the JavaFX scene graph.
 * 
 * This class maintains a registry of SVG element definitions and provides
 * functionality for:
 * <ul>
 * <li>Building the internal representation of SVG elements within
 * {@code <defs>}</li>
 * <li>Resolving {@code <use>} references to instantiate defined elements</li>
 * <li>Applying transformations and attributes from {@code <use>} tags</li>
 * <li>Handling clipping paths and other special element types</li>
 * </ul>
 * 
 * The DefineHandler works with a batch of SVGNode renderers that map SVG
 * element names to their corresponding JavaFX node creation logic.
 * 
 * @author boessu
 * @since 1.0
 */
public class DefineHandler {
	private static final Set<String> INHERITABLE_PRESENTATION_ATTRIBUTES = Set.of(//
			"color", "fill", "fill-opacity", "fill-rule", "stroke", "stroke-opacity", "stroke-width",
			"stroke-linecap", "stroke-linejoin", "stroke-dasharray", "stroke-dashoffset", "visibility");
	/**
	 * The currently active container element during parsing, used for building the
	 * hierarchy.
	 */
	private Define activeContainer = null;

	/**
	 * The currently active leaf element during parsing, used for text content
	 * handling.
	 */
	private Define activeLeaf = null;

	/**
	 * A map of all defined SVG elements, indexed by their ID attribute.
	 */
	private final Map<String, Define> defines;

	/**
	 * Flag indicating whether we are currently processing definitions (inside a
	 * {@code <defs>} block).
	 */
	private boolean building = false;

	/**
	 * A map of SVGNode renderers that handle the conversion of specific SVG element
	 * types to JavaFX nodes.
	 */
	private final Map<String, SVGNode<?>> batchNodes;

	/**
	 * Constructs a new DefineHandler with the specified batch of SVG node
	 * renderers.
	 * 
	 * @param batchNodes A map of SVG element names to their corresponding SVGNode
	 *                   renderers
	 */
	public DefineHandler(Map<String, SVGNode<?>> batchNodes) {
		this.batchNodes = batchNodes;
		defines = new HashMap<>();
	}

	/**
	 * Clears all stored definitions and resets the parsing state. This should be
	 * called when starting a fresh SVG parsing session.
	 */
	public void clear() {
		activeContainer = null;
		activeLeaf = null;
		defines.clear();
	}

	/**
	 * Starts the definition building process, indicating that we are now inside a
	 * {@code <defs>} block. All subsequent elements will be stored as definitions
	 * until {@link #endDefine()} is called.
	 */
	public void startDefine() {
		building = true;
	}

	/**
	 * Processes the start of an SVG element definition. This method stores the
	 * definition and manages the active container/leaf state for hierarchy
	 * building.
	 * 
	 * @param define The parsed Define instance representing the SVG element
	 */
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

	/**
	 * Processes the end of an SVG element, typically handling text content for leaf
	 * elements. For container elements, this moves the active container back to its
	 * parent.
	 * 
	 * @param text The text content associated with this element (may be null)
	 */
	public void end(String text) {
		if (activeLeaf != null) {
			if (text != null)
				activeLeaf.setText(text);
			activeLeaf = null;
		} else if (activeContainer != null) {
			// go back to parent if the container ends
			activeContainer = activeContainer.getParent();
		}
	}

	/**
	 * Ends the definition building process, indicating that we are no longer inside
	 * a {@code <defs>} block.
	 */
	public void endDefine() {
		building = false;
	}

	/**
	 * Checks whether we are currently inside a {@code <defs>} block and building
	 * definitions.
	 * 
	 * @return true if we are currently processing definitions, false otherwise
	 */
	public boolean inDefs() {
		return building;
	}

	/**
	 * Retrieves a stored definition by its ID.
	 * 
	 * @param id The ID of the definition to retrieve
	 * @return The Define instance with the specified ID, or null if not found
	 */
	public Define get(String id) {
		return defines.get(id);
	}

	/**
	 * Prints all stored definitions for debugging purposes. This method outputs the
	 * entire definition map to standard output.
	 */
	public void debug() {
		System.out.println(defines);
	}

	/**
	 * Applies a clip path attribute from an element's attributes to a JavaFX node.
	 * This handles the {@code clip-path} attribute by looking up the referenced
	 * definition and applying it as a clipping mask to the target node.
	 * 
	 * @param node        The JavaFX Node to which the clip will be applied
	 * @param attributes  The SVG element attributes that may contain the clip-path
	 *                    reference
	 * @param mouseEvents Mouse event handlers for the node (used during inflation)
	 */
	public void applyClipAttribute(Node node, Map<String, String> attributes, MouseEventHandler mouseEvents) {
		String clipValue = attributes.get("clip-path");
		if (clipValue != null && clipValue.startsWith("url(#")) {
			String id = clipValue.substring(5, clipValue.length() - 1);
			Define clipDef = get(id);
			if (clipDef != null) {
				Node clipNode = inflateDefine(clipDef, mouseEvents);
				node.setClip(clipNode);
			}
		}
	}

	/**
	 * Resolves a {@code <use>} reference by replicating a defined SVG element into
	 * the active JavaFX scene graph. This method:
	 * <ol>
	 * <li>Identifies the referenced definition using the href or xlink:href
	 * attribute</li>
	 * <li>Inflates the template into a new Node hierarchy</li>
	 * <li>Applies transformations specified in the {@code <use>} element</li>
	 * <li>Handles positioning (x, y) and style attributes from the {@code <use>}
	 * element</li>
	 * </ol>
	 * 
	 * @param attributes  The attribute map of the {@code <use>} tag containing
	 *                    reference and transformation info
	 * @param mouseEvents Mouse event handlers for the replicated elements
	 * @return A fully constructed JavaFX Node representing the replicated element,
	 *         or null if resolution fails
	 */
	public Node resolveUse(Map<String, String> attributes, MouseEventHandler mouseEvents) {
		String referenceId = attributes.getOrDefault("href", attributes.get("xlink:href"));
		if (referenceId == null || !referenceId.startsWith("#"))
			return null;

		String idKey = referenceId.substring(1);
		Define def = get(idKey);
		if (def == null)
			return null;

		// 1. Inflate the template (this handles nested <use> inside the def!)
		Node replicatedNode = inflateDefine(def, mouseEvents, presentationAttributes(attributes), true);
		if (replicatedNode == null)
			return null;
		String display = attributes.get("display");
		if (display != null && display.trim().equalsIgnoreCase("none"))
			replicatedNode.setVisible(false);

		// 2. SVG Spec: x and y on <use> are an implicit TRANSLATE at the START of the
		// chain
		// Using Layout is fine, but if the node already has layout from the Def, we
		// must ADD to it
		double posX = SVGNode.x.get(attributes, 0.0);
		double posY = SVGNode.y.get(attributes, 0.0);
		if (posX != 0.0 || posY != 0.0)
			replicatedNode.getTransforms().add(0, new Translate(posX, posY));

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
	 * hierarchy. This is the core engine for the {@code <use>} tag functionality,
	 * handling:
	 * <ul>
	 * <li>Special handling for {@code <use>} elements (recursive resolution)</li>
	 * <li>Special handling for {@code <clipPath>} elements</li>
	 * <li>Standard element rendering using the batch node renderers</li>
	 * <li>Container element processing with recursive child handling</li>
	 * <li>Text content application</li>
	 * </ul>
	 * 
	 * @param def         The definition template to inflate
	 * @param mouseEvents Mouse event handlers for the elements being inflated
	 * @return A fully constructed JavaFX Node branch, or {@code null} if the
	 *         element type is unsupported
	 */
	/**
	 * Builds a fresh node tree from a definition. Every call returns an independent
	 * copy, so one definition can be placed many times.
	 *
	 * @param def         The definition template to inflate
	 * @param mouseEvents Mouse event handlers for the elements being inflated
	 * @return A fully constructed JavaFX Node branch, or {@code null} if the element
	 *         type is unsupported
	 */
	public Node inflate(Define def, MouseEventHandler mouseEvents) {
		return inflateDefine(def, mouseEvents);
	}

	private Node inflateDefine(Define def, MouseEventHandler mouseEvents) {
		return inflateDefine(def, mouseEvents, Map.of(), false);
	}

	private Node inflateDefine(Define def, MouseEventHandler mouseEvents, Map<String, String> inheritedAttributes) {
		return inflateDefine(def, mouseEvents, inheritedAttributes, false);
	}

	private Node inflateDefine(Define def, MouseEventHandler mouseEvents, Map<String, String> inheritedAttributes,
			boolean overrideRootAttributes) {
		if (def == null)
			return null;

		// IF the definition itself is a <use> tag (like in the European Flag)
		if ("use".equals(def.getElementName())) {
			return resolveUse(def.getAttributes(), mouseEvents);
		}

		Map<String, String> effectiveAttributes = new HashMap<>(inheritedAttributes);
		effectiveAttributes.putAll(def.getAttributes());
		if (overrideRootAttributes)
			effectiveAttributes.putAll(inheritedAttributes);

		// Handle <clipPath> as a container
		if ("clipPath".equals(def.getElementName())) {
			Group clipGroup = new Group();
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef, mouseEvents, effectiveAttributes);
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

		// A <marker> is never drawn where it stands; it is a template like <clipPath>.
		if ("marker".equals(def.getElementName())) {
			Group markerGroup = new Group();
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef, mouseEvents, effectiveAttributes);
				if (childNode != null) {
					markerGroup.getChildren().add(childNode);
				}
			}
			return markerGroup;
		}

		// Standard rendering (Groups or Shapes)
		SVGNode<?> renderer = batchNodes.get(def.getElementName());

		if (renderer == null)
			return null;

		Node node = renderer.begin(effectiveAttributes, mouseEvents);

		// Handle Containers (Recursive step for children)
		if (def.isContainer() && node instanceof Group javafxGroup) {
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef, mouseEvents, effectiveAttributes);
				if (childNode != null) {
					javafxGroup.getChildren().add(childNode);
				}
			}
		}

		// Handle Text content
		if (def.getText() != null && !def.getText().isBlank()) {
			renderer.end(node, def.getText(), effectiveAttributes);
		}

		return node;
	}

	private Map<String, String> presentationAttributes(Map<String, String> attributes) {
		Map<String, String> presentation = new HashMap<>();
		for (String key : INHERITABLE_PRESENTATION_ATTRIBUTES) {
			String value = attributes.get(key);
			if (value != null)
				presentation.put(key, value);
		}
		String style = attributes.get("style");
		if (style != null) {
			for (String declaration : style.split(";")) {
				String[] parts = declaration.split(":", 2);
				if (parts.length == 2 && INHERITABLE_PRESENTATION_ATTRIBUTES.contains(parts[0].trim()))
					presentation.put(parts[0].trim(), parts[1].trim());
			}
		}
		return presentation;
	}
}
