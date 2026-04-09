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

/**
 * A SAX-based parser for converting SVG (Scalable Vector Graphics) content into
 * JavaFX Node hierarchies. This class implements the SAX Handler interface to
 * process XML elements and attributes, creating corresponding JavaFX nodes that
 * can be rendered in a JavaFX application.
 * 
 * The parser handles:
 * <ul>
 * <li>Basic SVG shapes (circle, rectangle, line, polygon, polyline, path)</li>
 * <li>SVG text elements</li>
 * <li>Grouping elements ({@code <g>} tags)</li>
 * <li>Image elements</li>
 * <li>Style inheritance and attribute processing</li>
 * <li>Mouse event handling for interactive SVG elements</li>
 * <li>SVG definitions ({@code <defs>} sections) and use references
 * ({@code <use>} tags)</li>
 * <li>Clipping paths and filter effects</li>
 * </ul>
 * 
 * The parser follows SVG specifications for rendering and styling, including:
 * <ul>
 * <li>Style inheritance from parent elements</li>
 * <li>Attribute processing with proper precedence rules</li>
 * <li>Transformations and coordinate system handling</li>
 * <li>Gradient and pattern support</li>
 * </ul>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGLoader extends DefaultHandler {
	/**
	 * The SAX parser used for parsing the SVG XML content.
	 */
	private final SAXParser parser;

	/**
	 * The root Group node of the resulting JavaFX scene graph.
	 */
	private final Group root = new Group();

	/**
	 * The currently active Group in the hierarchy during parsing.
	 */
	private Group activeGroup;

	/**
	 * A buffer for accumulating character data within elements.
	 */
	private StringBuffer buffer = null;

	/**
	 * A map of SVG element names to their corresponding SVGNode factory instances.
	 */
	private final Map<String, SVGNode<?>> nodeFactories = new HashMap<>();

	/**
	 * A stack for managing Node objects during parsing, particularly for text
	 * content handling.
	 */
	private final Deque<Node> nodeStack = new ArrayDeque<>();

	/**
	 * Mouse event handlers that will be applied to the resulting JavaFX nodes.
	 */
	private MouseEventHandler mouseEvents = null;

	/**
	 * Handler for processing SVG definitions ({@code <defs>} sections) and use
	 * references ({@code <use>} tags).
	 */
	private final DefineHandler defineHandler;

	/**
	 * Stack for managing SVG style inheritance during parsing.
	 */
	private final SVGStyleStack styleStack = new SVGStyleStack();

	/**
	 * Handler for processing SVG filter effects.
	 */
	private final EffectHandler effectHandler = new EffectHandler();

	/**
	 * Handler for managing paint servers (gradients, patterns) defined in the SVG.
	 */
	private static final PaintServerHandler paintServerHandler = new PaintServerHandler();

	/**
	 * Constructs a new SVGLoader instance with all required element factories and
	 * handlers initialized. This constructor sets up the SAX parser configuration
	 * and initializes the factory map with all supported SVG elements.
	 * 
	 * @throws RuntimeException if there are issues configuring the SAX parser
	 */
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

	/**
	 * Initializes the parser state by clearing all temporary data structures and
	 * resetting the root group to its initial state.
	 */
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

	/**
	 * Handles the start of the document. This method is called at the beginning of
	 * the XML parsing process to initialize the parser state and clear any previous
	 * data.
	 * 
	 * @throws SAXException if there are issues during initialization
	 */
	@Override
	public void startDocument() throws SAXException {
		initialize();
	}

	///////////////////////////////////////////////////////////////////////////
	// begin element processing
	///////////////////////////////////////////////////////////////////////////

	/**
	 * Handles the start of an SVG element. This method processes different types of
	 * SVG elements:
	 * <ul>
	 * <li>Container elements ({@code <g>}, {@code <defs>}) - create new groups and
	 * manage hierarchy</li>
	 * <li>SVG shapes (circle, rect, line, etc.) - create corresponding JavaFX
	 * nodes</li>
	 * <li>Text elements - handle text content</li>
	 * <li>Special handling for {@code <use>} elements - resolve definitions and
	 * apply transformations</li>
	 * </ul>
	 * 
	 * @param uri       The namespace URI of the element
	 * @param localName The local name of the element
	 * @param qName     The qualified name of the element (including prefix)
	 * @param attr      The attributes of the element
	 * @throws SAXException if there are issues processing the element
	 */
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

	/**
	 * Handles character data within SVG elements. This method accumulates text
	 * content for elements that support it (like text nodes).
	 * 
	 * @param ch     The character array containing the text
	 * @param start  The starting position of the text
	 * @param length The number of characters to process
	 * @throws SAXException if there are issues processing the character data
	 */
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

	/**
	 * Handles the end of an SVG element. This method processes the completion of
	 * elements and applies accumulated text content.
	 * 
	 * @param uri       The namespace URI of the element
	 * @param localName The local name of the element
	 * @param qName     The qualified name of the element (including prefix)
	 * @throws SAXException if there are issues processing the end of the element
	 */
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
	 * Handles the end of the document. This method performs cleanup operations at
	 * the end of parsing including:
	 * <ul>
	 * <li>Clearing SVG gradients</li>
	 * <li>Resetting the define handler</li>
	 * <li>Clearing style stack</li>
	 * <li>Clearing paint server handlers</li>
	 * </ul>
	 * 
	 * @throws SAXException if there are issues during cleanup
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