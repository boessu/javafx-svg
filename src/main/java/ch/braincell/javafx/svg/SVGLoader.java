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
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import ch.braincell.javafx.svg.elem.SVGCircle;
import ch.braincell.javafx.svg.elem.SVGEllipse;
import ch.braincell.javafx.svg.elem.SVGImage;
import ch.braincell.javafx.svg.elem.SVGLine;
import ch.braincell.javafx.svg.elem.SVGNode;
import ch.braincell.javafx.svg.elem.SVGPolygon;
import ch.braincell.javafx.svg.elem.SVGPolyline;
import ch.braincell.javafx.svg.elem.SVGRectangle;
import ch.braincell.javafx.svg.elem.SVGText;
import ch.braincell.javafx.svg.elem.SVG_Path;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.effect.Effect;
import javafx.scene.input.MouseEvent;

public class SVGLoader extends DefaultHandler {
	private final SAXParser parser;

	private Group root = new Group();
	private Group activeGroup;
	private StringBuffer buffer = null;

	private final static Map<String, String> paintServer = new HashMap<>();
	private final static Map<String, Effect> effects = new HashMap<>();
	private final static Map<String, Node> defs = new HashMap<>();

	private final Map<String, SVGNode<?>> nodes = new HashMap<>();
	private final Stack<Node> stack = new Stack<>();

	private EventHandler<? super MouseEvent> mouseEvent = null;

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

	@Override
	public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
		SVGNode<?> element = nodes.get(qName);
		if (element != null) {
			Node node = element.begin(attributes, mouseEvent);
			buildDataStore(node, attributes);
			stack.push(node);
		} else {
			switch (qName) {
			case "defs":
				break;
			case "g":
				Group beforeGroup = activeGroup;
				activeGroup = new Group();
				getId(attributes, activeGroup);
				getClass(attributes, activeGroup);
				buildDataStore(activeGroup, attributes);
				beforeGroup.getChildren().add(activeGroup);
				break;
			case "set":
				break;
			case "svg":
				break;
			case "use":
				break;
			default:
				break;
			case "title":
				break;
			}
		}
	}

	private void getClass(Attributes attributes, Group group) {
		if (attributes.getValue("class") != null) {
			group.getStyleClass().add(attributes.getValue("class"));
		}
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
			// add ID of group if node has not itself an ID.
			if (node.getId() == null) {
				node.setId(activeGroup.getId());
			}
			activeGroup.getChildren().add(node);
		} else {
			switch (qName) {
			case "defs":
				break;
			case "g":
				Parent parent = activeGroup.getParent();
				activeGroup = (Group) parent;
				break;
			case "set":
				break;
			case "svg":
				break;
			case "use":
				break;
			case "title":
				if (!buffer.isEmpty()) {
					root.getProperties().put("data-title", buffer.toString());
					buffer = null;
				}
				break;
			}
		}
	}

	@Override
	public void endDocument() throws SAXException {
		super.endDocument();
	}

	private void getId(Attributes attributes, Node node) {
		if (attributes.getValue("id") != null) {
			node.setId(attributes.getValue("id"));
		} else {
			node.setId(activeGroup.getId());
		}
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
