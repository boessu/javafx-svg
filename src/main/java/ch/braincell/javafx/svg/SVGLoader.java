package ch.braincell.javafx.svg;

import java.io.IOException;
import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import ch.braincell.javafx.svg.define.Define;
import ch.braincell.javafx.svg.define.DefineManager;
import ch.braincell.javafx.svg.elem.SVGCircle;
import ch.braincell.javafx.svg.elem.SVGEllipse;
import ch.braincell.javafx.svg.elem.SVGGroup;
import ch.braincell.javafx.svg.elem.SVGImage;
import ch.braincell.javafx.svg.elem.SVGLine;
import ch.braincell.javafx.svg.elem.SVGNode;
import ch.braincell.javafx.svg.elem.SVGPolygon;
import ch.braincell.javafx.svg.elem.SVGPolyline;
import ch.braincell.javafx.svg.elem.SVGRectangle;
import ch.braincell.javafx.svg.elem.SVGText;
import ch.braincell.javafx.svg.elem.SVG_Path;
import ch.braincell.javafx.svg.paint.SVGGradient;
import ch.braincell.javafx.svg.paint.SVGLinearGradient;
import ch.braincell.javafx.svg.paint.SVGRadialGradient;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

/**
 * A SAX-based parser that converts SVG (Scalable Vector Graphics) content into
 * a JavaFX {@link Group} hierarchy.
 * <p>
 * This loader handles the conversion of standard SVG shapes (rect, circle,
 * path, etc.) into their JavaFX equivalents, supports basic CSS style
 * inheritance, and manages SVG {@code <defs>} and {@code <use>} elements via a
 * {@link DefineManager}.
 * </p>
 * *
 * <h3>Key Features:</h3>
 * <ul>
 * <li><b>Paint Servers:</b> Supports linear and radial gradients.</li>
 * <li><b>Definitions:</b> Supports re-usable elements via
 * {@code <use href="#id">}.</li>
 * <li><b>Data Attributes:</b> Automatically maps {@code data-*} attributes to
 * {@link Node#getProperties()}.</li>
 * <li><b>Event Handling:</b> Allows attaching a global {@link EventHandler} to
 * all generated nodes during the parsing process.</li>
 * </ul>
 * * @author boessu
 * 
 * @version 1.0
 */
public class SVGLoader extends DefaultHandler {
	private final SAXParser parser;
	private Locator locator;

	private Group root = new Group();
	private Group activeGroup;
	private StringBuffer buffer = null;

	private static final Map<String, String> paintServer = new HashMap<>();

	private final Map<String, SVGNode<?>> batchNodes = new HashMap<>();
	private final Map<String, SVGNode<?>> individualNodes = new HashMap<>();
	private final Stack<Node> stack = new Stack<>();

	// Building CSS for Gradients
	SVGGradient gradient = null;

	private EventHandler<? super MouseEvent> mouseEvent = null;

	private final DefineManager defineManager = new DefineManager();

	public SVGLoader() {
		SAXParserFactory factory = SAXParserFactory.newInstance();
		factory.setValidating(false);
		factory.setNamespaceAware(true);
		try {
			parser = factory.newSAXParser();
			// Prevent external DTD loading
			parser.getXMLReader().setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
		} catch (ParserConfigurationException | SAXException e) {
			throw new RuntimeException(e);
		}

		putSVGElements(batchNodes, //
				new SVGCircle(), //
				new SVGEllipse(), //
				new SVGImage(), //
				new SVGLine(), //
				new SVG_Path(), //
				new SVGPolygon(), //
				new SVGPolyline(), //
				new SVGRectangle(), //
				new SVGText());

		putSVGElements(individualNodes, //
				new SVGGroup() //
		);

		initialize();
	}

	private void initialize() {
		root.getChildren().clear();
		activeGroup = root;
		paintServer.clear();
		defineManager.clear();
	}

	private void putSVGElements(Map<String, SVGNode<?>> nodesMap, SVGNode<?>... elements) {
		for (SVGNode<?> element : elements) {
			nodesMap.put(element.getQName(), element);
		}
	}

	/**
	 * Parses an SVG String and creates a Node tree internally, which can be
	 * accessed with {@link SVGLoader#getRoot()}
	 * 
	 * @param svg   the SVG string to parse.
	 * @param event an event handler which can be used to handle mouse events on the
	 *              resulting nodes.
	 */
	public void parseSVG(String svg, EventHandler<? super MouseEvent> event) {
		try {
			mouseEvent = event;
			parser.parse(new InputSource(new StringReader(svg)), this);
		} catch (SAXException | IOException e) {
			throw new RuntimeException(e);
		} finally {
			mouseEvent = null;
		}
	}

	/**
	 * Gets the root node of the resulting node tree.
	 * 
	 * @return the root node
	 */
	public Group getRoot() {
		return root;
	}

	/**
	 * handle location in the document for debugging purposes.
	 */
	@Override
	public void setDocumentLocator(Locator locator) {
		this.locator = locator;
	}

	@Override
	public void startDocument() throws SAXException {
		initialize();
	}

	///////////////////////////////////////////////////////////////////////////
	// begin element processing
	///////////////////////////////////////////////////////////////////////////
	@Override
	public void startElement(String uri, String localName, String qName, Attributes attr) throws SAXException {
		//////////////////////////////////////////////////////////////////////
		// convert attributes to a Map
		Map<String, String> attributes = new HashMap<>(attr.getLength());
		for (int i = 0; i < attr.getLength(); i++) {
			attributes.put(attr.getQName(i), attr.getValue(i));
		}

		//////////////////////////////////////////////////////////////////////
		// create paint servers
		switch (qName) {
		case "linearGradient" -> {
			if (gradient != null)
				throw new SAXException("Gradients can't be intertwined: " + attributes);
			gradient = new SVGLinearGradient(attributes);
			return;
		}
		case "radialGradient" -> {
			if (gradient != null)
				throw new SAXException("Gradients can't be intertwined: " + attributes);
			gradient = new SVGRadialGradient(attributes);
			return;
		}
		case "stop" -> {
			if (gradient == null)
				throw new SAXException("Gradient not open but stops defined: " + attributes);
			gradient.stop(attributes);
			return;
		}
		}

		//////////////////////////////////////////////////////////////////////
		// manage defines
		if (defineManager.inDefs()) {
			boolean isContainer = qName.equals("g") || qName.equals("symbol") || qName.equals("svg")
					|| qName.equals("clipPath");
			defineManager.start(new Define(qName, attributes, isContainer));
			return;
		}

		//////////////////////////////////////////////////////////////////////
		// handle all other tags outside defines and paint servers
		SVGNode<?> element = batchNodes.get(qName);
		if (element != null) {
			Node node = element.begin(attributes, mouseEvent);
			applyClipAttribute(node, attributes);
			buildDataStore(node, attributes);
			stack.push(node);
		} else {
			switch (qName) {
			case "style" -> {
			}
			case "defs" -> defineManager.startDefine();
			case "g" -> {
				Group beforeGroup = activeGroup;
				activeGroup = (Group) individualNodes.get(qName).begin(attributes, mouseEvent);
				buildDataStore(activeGroup, attributes);
				beforeGroup.getChildren().add(activeGroup);
			}
			case "use" -> {
				Node node = resolveUse(attributes);
				if (node != null) {
					activeGroup.getChildren().add(node);
				}
			}
			case "animate", "set", "animateTransform", "mpath", "title", "desc" -> {
				// ignored / not supported SVG Leafs.
			}
			case "svg", "symbol", "marker", "pattern", "mask", "filter" -> {
				// ignored / not supported containers
			}
			}
		}
	}

	private void applyClipAttribute(Node node, Map<String, String> attributes) {
		String clipValue = attributes.get("clip-path");
		if (clipValue != null && clipValue.startsWith("url(#")) {
			String id = clipValue.substring(5, clipValue.length() - 1);
			Define clipDef = defineManager.get(id);
			if (clipDef != null) {
				Node clipNode = inflateDefine(clipDef);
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
	private Node resolveUse(Map<String, String> attributes) {
		String referenceId = attributes.getOrDefault("href", attributes.get("xlink:href"));
		if (referenceId == null || !referenceId.startsWith("#"))
			return null;

		String idKey = referenceId.substring(1);
		Define def = defineManager.get(idKey);
		if (def == null)
			return null;

		// 1. Inflate the template (this handles nested <use> inside the def!)
		Node replicatedNode = inflateDefine(def);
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
		buildDataStore(replicatedNode, attributes);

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
	private Node inflateDefine(Define def) {
		if (def == null)
			return null;

		// IF the definition itself is a <use> tag (like in the European Flag)
		if ("use".equals(def.getElementName())) {
			return resolveUse(def.getAttributes());
		}

		// Handle <clipPath> as a container
		if ("clipPath".equals(def.getElementName())) {
			Group clipGroup = new Group();
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef);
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
		if (renderer == null && "g".equals(def.getElementName())) {
			renderer = individualNodes.get("g");
		}

		if (renderer == null)
			return null;

		Node node = renderer.begin(def.getAttributes(), mouseEvent);

		// Handle Containers (Recursive step for children)
		if (def.isContainer() && node instanceof Group javafxGroup) {
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef);
				if (childNode != null) {
					javafxGroup.getChildren().add(childNode);
				}
			}
		}

		// Handle Text content
		if (def.getText() != null && !def.getText().isBlank()) {
			renderer.end(node, def.getText());
		}

		buildDataStore(node, def.getAttributes());
		return node;
	}

	///////////////////////////////////////////////////////////////////////////
	// handle characters in elements
	///////////////////////////////////////////////////////////////////////////
	@Override
	public void characters(char[] ch, int start, int length) throws SAXException {
		String part = String.copyValueOf(ch, start, length);
		if (part.isBlank()) {
			// SAX provides blank strings too. This must be removed.
			part = "";
		}
		if (buffer == null) {
			buffer = new StringBuffer(part);
		} else {
			buffer.append(part);
		}
	}

	///////////////////////////////////////////////////////////////////////////
	// end element processing
	///////////////////////////////////////////////////////////////////////////
	@Override
	public void endElement(String uri, String localName, String qName) throws SAXException {
		//////////////////////////////////////////////////////////////////////
		// create paint servers
		switch (qName) {
		case "linearGradient", "radialGradient" -> {
			paintServer.put(gradient.getId(), gradient.end());
			gradient = null;
			return;
		}
		case "stop" -> {
			return;
		}
		}

		//////////////////////////////////////////////////////////////////////
		// manage defines
		if (defineManager.inDefs()) {
			if (qName.equals("defs")) {
				defineManager.endDefine();
			} else {
				defineManager.end(buffer == null ? null : buffer.toString());
				buffer = null;
			}
			return;
		}

		//////////////////////////////////////////////////////////////////////
		// handle all other tags outside defines and paint servers
		if (batchNodes.containsKey(qName)) {
			Node node = stack.pop();
			if (buffer != null) {
				SVGNode<?> svgNode = batchNodes.get(qName);
				svgNode.end(node, buffer.toString());
				buffer = null;
			}

			// add CSS from parent as it is not inherited in JavaFX from the parent
			if (node.getStyle().isBlank()) {
				node.setStyle(getParentStyle(activeGroup));
			}
			activeGroup.getChildren().add(node);
		} else {
			switch (qName) {
			case "style" -> {
				// Ignored / not supported yet. TODO: maybe there is some sort of style in
				// JavaFX?
				if (!buffer.isEmpty()) {
					buffer = null;
				}
			}
			case "g" -> {
				Parent parent = activeGroup.getParent();
				activeGroup = (Group) parent;
			}
			case "use" -> {
				// Nothing to add here. (Animations not supported)
			}
			case "animate", "set", "animateTransform", "mpath", "title", "desc" -> {
				// ignored / not supported SVG Leafs.
				if (!buffer.isEmpty()) {
					buffer = null;
				}
			}
			case "svg", "symbol", "marker", "pattern", "mask", "filter" -> {
				// ignored / not supported containers
				if (buffer != null && !buffer.isEmpty()) {
					buffer = null;
				}
			}
			}
		}
	}

	/**
	 * Helper method to copy parent styles into child nodes. SVG does inherit the
	 * styles of parents to childs, JavaFX does not.
	 * 
	 * @param parent the style of the parent node.
	 * @return
	 */
	private String getParentStyle(Parent parent) {
		if (parent == null)
			return null;
		if (parent.getStyle().isBlank() && parent.getParent() != null)
			return getParentStyle(parent.getParent());
		if (!parent.getStyle().isBlank())
			return parent.getStyle();
		return null;
	}

	/**
	 * Traverses the node hierarchy upwards to find the first parent (or the node
	 * itself) that possesses a non-null ID.
	 * <p>
	 * Useful in {@link MouseEvent} handling to identify which logical SVG component
	 * was clicked, even if a nested shape was the direct target.
	 * </p>
	 * 
	 * @param node The starting node for the upward search.
	 * @return The first {@link Node} with an ID, or the root node if none is found.
	 */
	public Node getSvgId(Node node) {
		if (node.getId() != null) {
			return node;
		} else if (node.getParent() != null) {
			return getSvgId(node.getParent());
		}
		return node;
	}

	/**
	 * Traverses the node hierarchy upwards to find the first parent (or the node
	 * itself) that possesses at least one Style Class.
	 * 
	 * @param node The starting node for the upward search.
	 * @return The first {@link Node} with a Style Class, or the root node if none
	 *         is found.
	 */
	public Node getSvgStyleClass(Node node) {
		if (!node.getStyleClass().isEmpty()) {
			return node;
		} else if (node.getParent() != null) {
			return getSvgStyleClass(node.getParent());
		}
		return node;
	}

	/**
	 * handle the end of the document. cleanup all temporary buffers.
	 */
	@Override
	public void endDocument() throws SAXException {
		SVGGradient.clear(); // clear the stored SVG Gradients.
		defineManager.clear();
		super.endDocument();
	}

	/**
	 * Build data store of "data-"-attributes defined in the SVG graphics. We put
	 * them into the {@link Node#getProperties()}.
	 * 
	 * @param attributes attributes of the elements
	 */
	private void buildDataStore(Node node, Map<String, String> attributes) {
		attributes.forEach((k, v) -> {
			if (k.startsWith("data-"))
				node.getProperties().put(k, v);
		});
	}

	/**
	 * Returns the CSS string representation of a paint server (gradient) registered
	 * during the parsing phase. * @param id The ID of the gradient (without the '#'
	 * prefix).
	 * 
	 * @return The CSS gradient string, or {@code null} if not found.
	 */
	public static String getPaintServer(String substring) {
		return paintServer.get(substring);
	}
}