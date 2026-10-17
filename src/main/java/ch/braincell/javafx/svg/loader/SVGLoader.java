package ch.braincell.javafx.svg.loader;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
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
import ch.braincell.javafx.svg.element.SVGsvg;
import ch.braincell.javafx.svg.element.SVGText;
import ch.braincell.javafx.svg.element.SVGTspan;
import ch.braincell.javafx.svg.element.SVG_Path;
import ch.braincell.javafx.svg.filter.EffectHandler;
import ch.braincell.javafx.svg.paint.PaintServerHandler;
import ch.braincell.javafx.svg.paint.SVGGradient;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.Shape;
import javafx.scene.transform.Translate;
import javafx.scene.text.Text;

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
	 * Logger for this class.
	 */
	private static final Logger LOGGER = Logger.getLogger(SVGLoader.class.getName());

	/**
	 * Thread-local storage for the current loader instance during parsing.
	 * This allows the static getPaintServer() method to access the current loader's
	 * paint server registry without breaking the public API.
	 */
	private static final ThreadLocal<SVGLoader> currentLoader = new ThreadLocal<>();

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
	 * The rules collected from the {@code <style>} elements of the document.
	 */
	private final SVGStyleSheet styleSheet = new SVGStyleSheet();

	/**
	 * Collects and positions the runs of the {@code <text>} element being parsed.
	 */
	private final SVGTextBuilder textBuilder = new SVGTextBuilder();

	/**
	 * Builds the runs of a {@code <text>} element, both {@code <tspan>} children and
	 * the anonymous runs between them.
	 */
	private final SVGTspan tspanFactory = new SVGTspan();

	/**
	 * Handler for processing SVG filter effects.
	 */
	private final EffectHandler effectHandler = new EffectHandler();

	/**
	 * Handler for managing paint servers (gradients, patterns) defined in the SVG.
	 * Made instance-scoped (non-static) to ensure each parser instance has its own
	 * isolated gradient registry and avoids cross-document contamination.
	 */
	private final PaintServerHandler paintServerHandler = new PaintServerHandler();

	/**
	 * Work that can only be carried out once the whole document has been read,
	 * because it depends on paint servers that may be defined after the elements
	 * referencing them.
	 */
	private final List<Runnable> deferredPaintResolutions = new ArrayList<>();

	/**
	 * Marker placement, deferred for the same reason: a shape may reference a
	 * {@code <marker>} that the document only defines further down.
	 */
	private final List<Runnable> deferredMarkerResolutions = new ArrayList<>();

	/**
	 * The attributes of the leaf elements currently open, so that the marker
	 * properties are still available when the element ends.
	 */
	private final Deque<Map<String, String>> leafAttributes = new ArrayDeque<>();

	/**
	 * The attributes of the container elements currently open. A filter is sized
	 * against the bounding box of what it applies to, so it can only be attached
	 * once the container has all of its children.
	 */
	private final Deque<Map<String, String>> groupAttributes = new ArrayDeque<>();

	/** Resolves the {@code marker-*} properties of a shape. */
	private final MarkerHandler markerHandler;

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
			// XXE (XML External Entity) Protection - Comprehensive hardening
			factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
			factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			factory.setXIncludeAware(false);

			// Features set on the factory propagate to parsers it creates; disallow-doctype-decl
			// alone blocks every DTD/entity attack path, so no per-reader configuration is needed.
			parser = factory.newSAXParser();
		} catch (ParserConfigurationException | SAXException e) {
			LOGGER.severe("Failed to configure secure XML parser: " + e.getMessage());
			throw new RuntimeException("Failed to configure secure XML parser: " + e.getMessage(), e);
		}

		Stream.of(new SVGsvg(), //
				new SVGGroup(), //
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
		markerHandler = new MarkerHandler(defineHandler);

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
		styleSheet.clear();
		textBuilder.clear();
		effectHandler.clear();
		deferredPaintResolutions.clear(); // a previous parse may have aborted before endDocument
		deferredMarkerResolutions.clear();
		leafAttributes.clear();
		groupAttributes.clear();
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
		currentLoader.set(this);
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
		// collect style sheets before the define handler can claim them
		if (qName.equals("style")) {
			buffer = null;
			return;
		}

		//////////////////////////////////////////////////////////////////////
		// manage defines
		if (defineHandler.inDefs()) {
			if (qName.equals("tspan")) {
				// A definition stores one string per element, so a tspan cannot become a run
				// of its own here. Skipping it keeps its characters with the enclosing <text>
				// instead of letting it hijack the active leaf and lose them.
				return;
			}
			boolean isContainer = qName.equals("g") || qName.equals("symbol") || qName.equals("svg")
					|| qName.equals("clipPath") || qName.equals("marker");
			// Definitions keep their raw attributes until they are inflated, so the rules
			// have to be baked in here rather than at inflate time.
			styleSheet.apply(qName, attributes);
			defineHandler.start(new Define(qName, attributes, isContainer));
			return;
		}

		//////////////////////////////////////////////////////////////////////
		// handle all other tags outside defines and paint servers
		switch (qName) {
		case "defs" -> defineHandler.startDefine();
		case "tspan" -> {
			if (textBuilder.inText()) {
				// Whatever stands before this tspan is a run of its own.
				flushAnonymousRun();
				styleSheet.apply(qName, attributes);
				styleStack.mergeAttributes(attributes);
				Text run = tspanFactory.begin(attributes, mouseEvents);
				// Pushed so that a nested tspan inherits from this one.
				styleStack.pushAttributes(attributes);
				textBuilder.addRun(run, attributes, attributes);
				activeGroup.getChildren().add(run);
				nodeStack.push(run);
			}
		}
		case "use" -> {
			styleSheet.apply(qName, attributes);
			styleStack.mergeAttributes(attributes);
			Node node = defineHandler.resolveUse(attributes, mouseEvents);
			if (node != null) {
				String filterAttr = attributes.get("filter");
				if (filterAttr != null) {
					node.setEffect(effectHandler.getEffect(filterAttr, node));
					var offset = effectHandler.getOffset(filterAttr);
					if (offset != null)
						node.getTransforms().add(new Translate(offset.x(), offset.y()));
				}
				defineHandler.applyClipAttribute(node, attributes, mouseEvents);
				activeGroup.getChildren().add(node);
			}
		}

		//////////////////////////////////////////////////////////////////////
		// not supported tags
		case "animate", "set", "animateTransform", "mpath", "title", "desc" -> {
			// ignored / not supported SVG Leafs.
		}
		case "symbol", "marker", "pattern", "mask" -> {
			// ignored / not supported containers
		}

		//////////////////////////////////////////////////////////////////////
		// handle standard tags in factory classes
		default -> {
			SVGNode<?> svgNode = nodeFactories.get(qName);
			if (svgNode != null) {
				styleSheet.apply(qName, attributes);
				if (svgNode.getType() == Group.class) {
					boolean outermostSvg = qName.equals("svg") && activeGroup == root;
					if (outermostSvg) {
						// SVG 1.1: x and y have no effect on the outermost svg element.
						attributes.remove("x");
						attributes.remove("y");
					}
					styleStack.pushAttributes(attributes);
					Group beforeGroup = activeGroup;
					activeGroup = (Group) svgNode.begin(attributes, mouseEvents);
					beforeGroup.getChildren().add(activeGroup);
					groupAttributes.push(attributes);
					if (qName.equals("text")) {
						textBuilder.beginText(attributes);
					}
				} else {
					styleStack.mergeAttributes(attributes);
					Node node = svgNode.begin(attributes, mouseEvents);
					String filterAttr = attributes.get("filter");
					if (filterAttr != null) {
						node.setEffect(effectHandler.getEffect(filterAttr, node));
					}
					defineHandler.applyClipAttribute(node, attributes, mouseEvents);
					nodeStack.push(node);
					leafAttributes.push(attributes);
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
		if (textBuilder.inText()) {
			// Inside <text> the whitespace between two runs is significant, so it is
			// collapsed rather than dropped. SVGTextBuilder trims the outer edges.
			part = part.replaceAll("\\s+", " ");
		} else if (part.isBlank()) {
			// SAX provides blank strings too. This must be removed.
			part = "";
		}
		if (buffer == null) {
			buffer = new StringBuffer(part);
		} else {
			buffer.append(part);
		}
	}

	/**
	 * Turns the character data collected so far into a text run of its own. This is
	 * what keeps the content around a {@code <tspan>} alive, e.g. the two literals
	 * in {@code <text>a<tspan>b</tspan>c</text>}.
	 * <p>
	 * The run has no attributes of its own, so it inherits everything from the
	 * enclosing element and always continues where the previous run ended.
	 * </p>
	 */
	private void flushAnonymousRun() {
		if (buffer == null)
			return;
		String content = buffer.toString();
		buffer = null;
		if (content.isEmpty())
			return;
		Map<String, String> attributes = new HashMap<>();
		styleStack.mergeAttributes(attributes);
		Text run = tspanFactory.begin(attributes, mouseEvents);
		run.setText(content);
		textBuilder.addRun(run, Map.of(), attributes);
		activeGroup.getChildren().add(run);
	}

	/**
	 * Applies the {@code filter} and {@code clip-path} of a container element. Leaf
	 * elements are decorated as they open, but a container has to wait until its
	 * children are in place, because both properties are measured against the
	 * bounding box of the content they act on.
	 *
	 * @param group      the container that has just been completed
	 * @param attributes the attributes of that container
	 */
	private void decorateGroup(Group group, Map<String, String> attributes) {
		String filterAttr = attributes.get("filter");
		if (filterAttr != null) {
			group.setEffect(effectHandler.getEffect(filterAttr, group));
		}
		if (group.getClip() == null) {
			defineHandler.applyClipAttribute(group, attributes, mouseEvents);
		} else if (attributes.get("clip-path") != null) {
			// A nested <svg> already clips to its viewport, and a JavaFX node has room
			// for one clip only. The viewport wins, because dropping it would let the
			// content escape the frame the document draws it in.
			LOGGER.warning("clip-path on a viewport element is ignored: " + attributes.get("clip-path"));
		}
	}

	/**
	 * Reserves the place a shape's markers will occupy and fills it once the whole
	 * document is known. The holder is added right after the shape, so the markers
	 * stay directly above the outline they decorate even though they are built
	 * later.
	 *
	 * @param node       the shape that has just been added
	 * @param attributes the attributes of that shape
	 */
	private void placeMarkers(Node node, Map<String, String> attributes) {
		if (!(node instanceof Shape shape) || !MarkerHandler.referencesMarkers(attributes))
			return;
		Group holder = new Group();
		activeGroup.getChildren().add(holder);
		deferredMarkerResolutions
				.add(() -> holder.getChildren().addAll(markerHandler.build(shape, attributes, mouseEvents)));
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
		// collect style sheets before the define handler can claim them
		if (qName.equals("style")) {
			styleSheet.parse(buffer == null ? null : buffer.toString());
			buffer = null;
			return;
		}

		//////////////////////////////////////////////////////////////////////
		// manage defines
		if (defineHandler.inDefs()) {
			if (qName.equals("tspan")) {
				return;
			}
			if (qName.equals("defs")) {
				defineHandler.endDefine();
			} else {
				defineHandler.end(buffer == null ? null : buffer.toString());
				buffer = null;
			}
			return;
		}

		switch (qName) {
		case "animate", "set", "animateTransform", "mpath", "title", "desc" -> {
			// ignored / not supported SVG Leafs.
			if (buffer != null && !buffer.isEmpty()) {
				buffer = null;
			}
		}
		case "symbol", "marker", "pattern", "mask", "filter" -> {
			// ignored / not supported containers
			if (buffer != null && !buffer.isEmpty()) {
				buffer = null;
			}
		}
		case "use" -> {
			// No action here. (Animations not supported)
		}
		case "tspan" -> {
			if (textBuilder.inText()) {
				styleStack.popAttributes();
				Node node = nodeStack.pop();
				if (buffer != null) {
					tspanFactory.end(node, buffer.toString());
					buffer = null;
				}
				if (node instanceof Text run && (run.getText() == null || run.getText().isEmpty())) {
					// A tspan that only wraps other tspans contributes no glyphs itself.
					activeGroup.getChildren().remove(run);
					textBuilder.removeRun(run);
				}
			}
		}
		default -> {
			SVGNode<?> svgNode = nodeFactories.get(qName);
			if (svgNode != null) {
				if (svgNode.getType() == Group.class) {
					if (qName.equals("text")) {
						// Still inside the text scope, so the run inherits its styling.
						flushAnonymousRun();
						textBuilder.endText();
					}
					decorateGroup(activeGroup, groupAttributes.pop());
					styleStack.popAttributes();
					activeGroup = (Group) activeGroup.getParent();
				} else {
					Node node = nodeStack.pop();
					Map<String, String> shapeAttributes = leafAttributes.pop();
					if (buffer != null) {
						svgNode.end(node, buffer.toString());
						buffer = null;
					}
					activeGroup.getChildren().add(node);
					placeMarkers(node, shapeAttributes);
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
		// Must run before the registries below are cleared, and before the
		// thread-local is removed, because resolution reads the paint servers.
		deferredPaintResolutions.forEach(Runnable::run);
		deferredPaintResolutions.clear();

		// Needs the definitions below, so it has to run before they are dropped.
		deferredMarkerResolutions.forEach(Runnable::run);
		deferredMarkerResolutions.clear();
		leafAttributes.clear();
		groupAttributes.clear();

		SVGGradient.clear(); // clear the stored SVG Gradients.
		defineHandler.clear();
		styleStack.clear();
		styleSheet.clear();
		textBuilder.clear();
		paintServerHandler.clear();
		currentLoader.remove(); // Clear thread-local reference
		super.endDocument();
	}

	/**
	 * Registers work to be carried out at the end of the document, once every paint
	 * server is known. Does nothing when called outside an active parse.
	 * 
	 * @param resolution The deferred work to run before the parse state is cleared.
	 */
	public static void deferPaintResolution(Runnable resolution) {
		SVGLoader loader = currentLoader.get();
		if (loader != null) {
			loader.deferredPaintResolutions.add(resolution);
		}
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
		SVGLoader loader = currentLoader.get();
		if (loader == null) {
			return null;
		}
		return loader.paintServerHandler.getPaintServer(substring);
	}
}