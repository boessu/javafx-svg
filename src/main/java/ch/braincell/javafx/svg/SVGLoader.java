package ch.braincell.javafx.svg;

import java.io.IOException;
import java.io.StringReader;
import java.util.Collection;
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
			boolean isContainer = qName.equals("g") || qName.equals("symbol") || qName.equals("svg");
			defineManager.start(new Define(qName, attributes, isContainer));
			return;
		}

		//////////////////////////////////////////////////////////////////////
		// handle all other tags outside defines and paint servers
		SVGNode<?> element = batchNodes.get(qName);
		if (element != null) {
			Node node = element.begin(attributes, mouseEvent);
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
			case "clipPath" -> {
				// do the clipPath parsing with SVG_Path.
			}
			case "use" -> handleUseTag(attributes);
			case "animate", "set", "animateTransform", "mpath", "title", "desc" -> {
				// ignored / not supported SVG Leafs.
			}
			case "svg", "symbol", "marker", "pattern", "mask", "filter" -> {
				// ignored / not supported containers
			}
			}
		}
	}

	/**
	 * TODO: Gemini Review
	 * 
	 * @param attributes
	 */
	private void handleUseTag(Map<String, String> attributes) {
		String referenceId = attributes.getOrDefault("href", attributes.get("xlink:href"));
		if (referenceId != null && referenceId.startsWith("#")) {
			String idKey = referenceId.substring(1);
			Define def = defineManager.get(idKey);

			Node replicatedNode = inflateDefine(def);
			if (replicatedNode != null) {
				// Nutze deine SVGNode-Konstanten für konsistentes Parsing
				double posX = SVGNode.x.get(attributes, 0.0);
				double posY = SVGNode.y.get(attributes, 0.0);

				// Layout setzen (Verschiebung durch x/y am <use>)
				replicatedNode.setLayoutX(replicatedNode.getLayoutX() + posX);
				replicatedNode.setLayoutY(replicatedNode.getLayoutY() + posY);

				// Transformationen vom <use>-Tag anwenden
				replicatedNode.getTransforms().addAll(SVGNode.transform.get(attributes));

				// Falls das <use>-Tag einen Style hat, hängen wir ihn an
				String useStyle = SVGNode.style.get(attributes);
				if (useStyle != null && !useStyle.isBlank()) {
					String existingStyle = replicatedNode.getStyle();
					replicatedNode.setStyle((existingStyle == null ? "" : existingStyle) + useStyle);
				}

				// Metadaten (data-)
				buildDataStore(replicatedNode, attributes);

				activeGroup.getChildren().add(replicatedNode);
			}
		}
	}

	/**
	 * TODO: Gemini Rekursives Aufpumpen eines Define-Objekts in JavaFX Nodes.
	 */
	private Node inflateDefine(Define def) {
		if (def == null)
			return null;

		SVGNode<?> renderer = batchNodes.get(def.getElementName());
		if (renderer == null && "g".equals(def.getElementName())) {
			renderer = individualNodes.get("g");
		}

		if (renderer == null)
			return null;

		// renderer.begin() erledigt id, style, class und transforms automatisch!
		Node node = renderer.begin(def.getAttributes(), mouseEvent);

		if (def.isContainer() && node instanceof Group javafxGroup) {
			for (Define childDef : def.getChilds()) {
				Node childNode = inflateDefine(childDef);
				if (childNode != null) {
					javafxGroup.getChildren().add(childNode);
				}
			}
		}

		// Textinhalt für <text> Elemente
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
	 * styles of parents to childs, JavaFX doesn not.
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
	 * Helper method to get the node with an ID in the tree upwards. If the node
	 * itself doesn't have an ID, the parents will be searched. This is used to
	 * figure out the ID in the SVG in the Nodes if you'll handle Mouse Events.
	 * 
	 * @param node The node where we try to figure out the ID.
	 * @return the node with an ID or null if there is no node with an ID.
	 */
	public Node getSvgId(Node node) {
		if (node.getId() != null) {
			return node;
		} else if (node.getParent() != null) {
			return getSvgId(node.getParent());
		}
		return null;
	}

	/**
	 * Helper method to get the node with style classes in the tree upwards. If the node
	 * itself doesn't have any StyleClasses, the parents will be searched. This is used to
	 * figure out the ID in the SVG in the Nodes if you'll handle Mouse Events.
	 * 
	 * @param node The node where we try to figure out the Style Class.
	 * @return the node with an ID or null if there is no node with a Style Class.
	 */
	public Node getSvgStyleClass(Node node) {
		if (!node.getStyleClass().isEmpty()) {
			return node;
		} else if (node.getParent() != null) {
			return getSvgStyleClass(node.getParent());
		}
		return null;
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
	 * Get the paint server which will be referenced in the fill attributes
	 * 
	 * @param substring Substring which references the paint server.
	 * @return
	 */
	public static String getPaintServer(String substring) {
		return paintServer.get(substring);
	}
}