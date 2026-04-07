package ch.braincell.javafx.svg.loader;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import ch.braincell.javafx.svg.define.Define;
import ch.braincell.javafx.svg.define.DefineHandler;
import ch.braincell.javafx.svg.element.SVGCircle;
import ch.braincell.javafx.svg.element.SVGEllipse;
import ch.braincell.javafx.svg.element.SVGGroup;
import ch.braincell.javafx.svg.element.SVGImage;
import ch.braincell.javafx.svg.element.SVGLine;
import ch.braincell.javafx.svg.element.SVGNode;
import ch.braincell.javafx.svg.element.SVGPolygon;
import ch.braincell.javafx.svg.element.SVGPolyline;
import ch.braincell.javafx.svg.element.SVGRectangle;
import ch.braincell.javafx.svg.element.SVGText;
import ch.braincell.javafx.svg.element.SVG_Path;
import ch.braincell.javafx.svg.filter.EffectHandler;
import ch.braincell.javafx.svg.paint.PaintServerHandler;
import ch.braincell.javafx.svg.paint.SVGGradient;
import javafx.scene.Group;
import javafx.scene.Node;

public class SVGLoader extends DefaultHandler {
	private final SAXParser parser;

	private final Group root = new Group();
	private Group activeGroup;
	private StringBuffer buffer = null;

	private final Map<String, SVGNode<?>> nodeFactories = new HashMap<>();
	private final Deque<Node> nodeStack = new ArrayDeque<>();

	private MouseEventHandler mouseEvents = null;

	private final DefineHandler defineHandler;
	private final SVGStyleStack styleStack = new SVGStyleStack();
	private final EffectHandler effectHandler = new EffectHandler();
	private static final PaintServerHandler paintServerHandler = new PaintServerHandler();
	
	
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

		Stream.of(new SVGGroup(), //
				new SVGCircle(), //
				new SVGEllipse(), //
				new SVGImage(), //
				new SVGLine(), //
				new SVG_Path(), //
				new SVGPolygon(), //
				new SVGPolyline(), //
				new SVGRectangle(), //
				new SVGText()).forEach(node -> nodeFactories.put(node.getQName(), node));

		defineHandler = new DefineHandler(nodeFactories);

		initialize();
	}

	private void initialize() {
		root.getChildren().clear();
		activeGroup = root;
		paintServerHandler.clear();
		defineHandler.clear();
		styleStack.clear();
		effectHandler.clear();
	}

	/**
	 * Parses an SVG String and creates a Node tree internally, which can be
	 * accessed with {@link SVGLoader#getRoot()}
	 * 
	 * @param svg           the SVG string to parse.
	 * @param onmouseEvents an event handler which can be used to handle mouse
	 *                      events on the resulting nodes.
	 */
	public void parseSVG(String svg, MouseEventHandler mouseEvents) {
		try {
			this.mouseEvents = mouseEvents;
			parser.parse(new InputSource(new StringReader(svg)), this);
		} catch (SAXException | IOException e) {
			throw new RuntimeException(e);
		} finally {
			this.mouseEvents = null;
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
		Map<String, String> attributes = IntStream.range(0, attr.getLength()).boxed()
				.collect(Collectors.toMap(attr::getQName, attr::getValue));

		//////////////////////////////////////////////////////////////////////
		// initialize effects (filters)
		if (effectHandler.start(qName, attributes))
	        return;

		//////////////////////////////////////////////////////////////////////
		// initialize paint servers
		if (paintServerHandler.start(qName, attributes))
			return;

		//////////////////////////////////////////////////////////////////////
		// manage defines
		if (defineHandler.inDefs()) {
			boolean isContainer = qName.equals("g") || qName.equals("symbol") || qName.equals("svg")
					|| qName.equals("clipPath");
			defineHandler.start(new Define(qName, attributes, isContainer));
			return;
		}

		//////////////////////////////////////////////////////////////////////
		// handle all other tags outside defines and paint servers
		switch (qName) {
		case "style" -> {
			// no/op
		}
		case "defs" -> defineHandler.startDefine();
		case "use" -> {
			styleStack.mergeAttributes(attributes);
			Node node = defineHandler.resolveUse(attributes, mouseEvents);
			if (node != null) {
				activeGroup.getChildren().add(node);
			}
		}

		//////////////////////////////////////////////////////////////////////
		// not supported tags
		case "animate", "set", "animateTransform", "mpath", "title", "desc" -> {
			// ignored / not supported SVG Leafs.
		}
		case "svg", "symbol", "marker", "pattern", "mask" -> {
			// ignored / not supported containers
		}

		//////////////////////////////////////////////////////////////////////
		// handle standard tags in factory classes
		default -> {
			SVGNode<?> svgNode = nodeFactories.get(qName);
			if (svgNode != null) {
				if (svgNode.getType() == Group.class) {
					styleStack.pushAttributes(attributes);
					Group beforeGroup = activeGroup;
					activeGroup = (Group) svgNode.begin(attributes, mouseEvents);
					beforeGroup.getChildren().add(activeGroup);
				} else {
					styleStack.mergeAttributes(attributes);
					Node node = svgNode.begin(attributes, mouseEvents);
					String filterAttr = attributes.get("filter");
					if (filterAttr != null) {
						node.setEffect(effectHandler.getEffect(filterAttr, node));
					}
					defineHandler.applyClipAttribute(node, attributes, mouseEvents);
					nodeStack.push(node);
				}
			}
		}
		}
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
		// create effects
		if (effectHandler.end(qName))
	        return;
		
		//////////////////////////////////////////////////////////////////////
		// create paint servers
		if (paintServerHandler.end(qName))
			return;

		//////////////////////////////////////////////////////////////////////
		// manage defines
		if (defineHandler.inDefs()) {
			if (qName.equals("defs")) {
				defineHandler.endDefine();
			} else {
				defineHandler.end(buffer == null ? null : buffer.toString());
				buffer = null;
			}
			return;
		}

		switch (qName) {
		case "style" -> {
			// Ignored / not supported yet. TODO: maybe there is some sort of style in
			// JavaFX?
			if (!buffer.isEmpty()) {
				buffer = null;
			}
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
		case "use" -> {
			// No action here. (Animations not supported)
		}
		default -> {
			SVGNode<?> svgNode = nodeFactories.get(qName);
			if (svgNode != null) {
				if (svgNode.getType() == Group.class) {
					styleStack.popAttributes();
					activeGroup = (Group) activeGroup.getParent();
				} else {
					Node node = nodeStack.pop();
					if (buffer != null) {
						svgNode.end(node, buffer.toString());
						buffer = null;
					}
					activeGroup.getChildren().add(node);
				}
			}
		}
		}
	}

	/**
	 * handle the end of the document. cleanup all temporary buffers.
	 */
	@Override
	public void endDocument() throws SAXException {
		SVGGradient.clear(); // clear the stored SVG Gradients.
		defineHandler.clear();
		styleStack.clear();
		paintServerHandler.clear();
		super.endDocument();
	}

	/**
	 * Returns the CSS string representation of a paint server (gradient) registered
	 * during the parsing phase.
	 * 
	 * @param id The ID of the gradient (without the '#' prefix).
	 * 
	 * @return The CSS gradient string, or {@code null} if not found.
	 */
	public static String getPaintServer(String substring) {
		return paintServerHandler.getPaintServer(substring);
	}
}