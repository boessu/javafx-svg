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
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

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
import ch.braincell.javafx.svg.elem.attr.SVGTransform;
import ch.braincell.javafx.svg.paint.SVGGradient;
import ch.braincell.javafx.svg.paint.SVGLinearGradient;
import ch.braincell.javafx.svg.paint.SVGRadialGradient;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.effect.Effect;
import javafx.scene.input.MouseEvent;
import javafx.scene.transform.Transform;

public class SVGLoader extends DefaultHandler {
	private final SAXParser parser;

	private Group root = new Group();
	private Group activeGroup;
	private StringBuffer buffer = null;

	private final static Map<String, String> paintServer = new HashMap<>();
	private final static Map<String, Effect> effects = new HashMap<>();
	private final static Map<String, Node> defs = new HashMap<>();

	private final SVGGroup group = new SVGGroup();
	private final Map<String, SVGNode<?>> nodes = new HashMap<>();
	private final Stack<Node> stack = new Stack<>();

	// Building CSS for Gradients
	SVGGradient gradient = null;

	private EventHandler<? super MouseEvent> mouseEvent = null;

	private boolean inDefs = false;

	public SVGLoader() {
		SAXParserFactory factory = SAXParserFactory.newInstance();
		try {
			parser = factory.newSAXParser();
		} catch (ParserConfigurationException | SAXException e) {
			throw new RuntimeException(e);
		}

		putVisibleElement(//
				new SVGCircle(), //
				new SVGEllipse(), //
				new SVGImage(), //
				new SVGLine(), //
				new SVG_Path(), //
				new SVGPolygon(), //
				new SVGPolyline(), //
				new SVGRectangle(), //
				new SVGText());

		initialize();
	}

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

	private void initialize() {
		root.getChildren().clear();
		activeGroup = root;
		paintServer.clear();
		effects.clear();
		defs.clear();
	}

	private void putVisibleElement(SVGNode<?>... elements) {
		for (SVGNode<?> element : elements) {
			this.nodes.put(element.getQName(), element);
		}
	}

	public Group getRoot() {
		return root;
	}

	@Override
	public void startDocument() throws SAXException {
		initialize();
	}

	String theqName = null;

	@Override
	public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
		theqName = qName;
		SVGNode<?> element = nodes.get(qName);
		if (element != null) {
			Node node = element.begin(attributes, mouseEvent);
			buildDataStore(node, attributes);

			// Store node in defs if inside <defs> and has an ID
			if (inDefs && node != null) {
				String id = attributes.getValue("id");
				if (id != null) {
					defs.put(id, node);
				}
			}

			stack.push(node);
		} else {
			switch (qName) {
			case "defs" -> {
				inDefs = true;
			}
			case "g" -> {
				Group beforeGroup = activeGroup;
				activeGroup = group.begin(attributes, mouseEvent);
				buildDataStore(activeGroup, attributes);
				beforeGroup.getChildren().add(activeGroup);
			}
			case "set" -> {
			}
			case "svg" -> {
			}
			case "use" -> {
//				String href = attributes.getValue("xlink:href");
//				if (href == null)
//					href = attributes.getValue("href"); // SVG 2 fallback
//				if (href != null && href.startsWith("#")) {
//					String refId = href.substring(1);
//					Node defNode = defs.get(refId);
//					if (defNode != null) {
//						Node clone = cloneNode(defNode); // You'll need a deep clone method
//						applyAttributes(clone, attributes); // Positioning, transforms, etc.
//						activeGroup.getChildren().add(clone);
//					}
//				}
			}
			case "title" -> {
			}
			case "linearGradient" -> {
				if (gradient != null)
					throw new SAXException("Gradients can't be intertwined: " + attributes);
				gradient = new SVGLinearGradient(attributes);
			}
			case "radialGradient" -> {
				if (gradient != null)
					throw new SAXException("Gradients can't be intertwined: " + attributes);
				gradient = new SVGRadialGradient(attributes);
			}
			case "stop" -> {
				if (gradient == null)
					throw new SAXException("Gradient not open but stops defined: " + attributes);
				gradient.stop(attributes);
			}
			}
		}
	}

	private Node cloneNode(Node original) {
		for (SVGNode<?> svgNode : nodes.values()) {
			if (svgNode.getType().isInstance(original)) {
				return svgNode.cloneNode(original);
			}
		}
		return null;
	}

	private void applyAttributes(Node node, Attributes attrs) {
		String x = attrs.getValue("x");
		String y = attrs.getValue("y");
		String style = attrs.getValue("style");

		// Apply x/y translation
		if (x != null || y != null) {
			double dx = x != null ? Double.parseDouble(x) : 0;
			double dy = y != null ? Double.parseDouble(y) : 0;
			node.setTranslateX(node.getTranslateX() + dx);
			node.setTranslateY(node.getTranslateY() + dy);
		}

		// Apply transform using your parser
		Collection<Transform> transforms = SVGTransform.transform.get(attrs);
		if (!transforms.isEmpty()) {
			node.getTransforms().addAll(transforms);
		}

		// Apply style
		if (style != null) {
			node.setStyle(style);
		}

		// Preserve data-* attributes
		buildDataStore(node, attrs);
	}

	private String getParentStyle(Parent parent) {
		if (parent != null && parent.getStyle().isBlank() && parent.getParent() != null)
			return getParentStyle(parent.getParent());
		if (parent != null && !parent.getStyle().isBlank())
			return parent.getStyle();
		return null;
	}

	private String getParentId(Parent parent) {
		if (parent != null && (parent.getId() == null && parent.getParent() != null))
			return getParentId(parent.getParent());
		if (parent != null && parent.getId() != null)
			return parent.getId();
		return null;
	}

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

	@Override
	public void endElement(String uri, String localName, String qName) throws SAXException {
		if (nodes.containsKey(qName)) {
			Node node = stack.pop();
			if (buffer != null) {
				SVGNode<?> svgNode = nodes.get(qName);
				svgNode.end(node, buffer.toString());
				buffer = null;
			}

			// check if the node is in the "defs" area.
			if (!inDefs) {
				// add ID of group if node has not itself an ID.
				if (node.getId() == null) {
					node.setId(getParentId(activeGroup));
				}
				// add CSS from parent as it is not inherited in JavaFX from the parent
				if (node.getStyle().isBlank()) {
					node.setStyle(getParentStyle(activeGroup));
				}
				activeGroup.getChildren().add(node);
			}
		} else {
			switch (qName) {
			case "defs" -> {
				inDefs = false;
			}
			case "g" -> {
				if (!inDefs) {
					Parent parent = activeGroup.getParent();
					activeGroup = (Group) parent;
				}
			}
			case "set" -> {

			}
			case "svg" -> {

			}
			case "use" -> {

			}
			case "title" -> {
				if (!buffer.isEmpty()) {
					root.getProperties().put("data-title", buffer.toString());
					buffer = null;
				}
			}
			case "linearGradient" -> {
				paintServer.put(gradient.getId(), gradient.end());
				gradient = null;
			}
			case "radialGradient" -> {
				paintServer.put(gradient.getId(), gradient.end());
				gradient = null;
			}
			}
		}
	}

	@Override
	public void endDocument() throws SAXException {
		SVGGradient.clear(); // clear the stored SVG Gradients.
		super.endDocument();
	}

	/**
	 * build data store of "data-"-attributes in the svg graphics
	 * 
	 * @param attributes attributes of the elements
	 */
	private void buildDataStore(Node node, Attributes attributes) {
		if (attributes.getLength() > 0) {
			for (int i = 0; i < attributes.getLength(); i++) {
				if (attributes.getQName(i).startsWith("data-")) {
					node.getProperties().put(attributes.getQName(i), attributes.getValue(i));
				}
			}
		}
	}

	public static String getPaintServer(String substring) {
		return paintServer.get(substring);
	}
}
