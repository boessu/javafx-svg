package ch.braincell.javafx.svg;

import java.awt.Color;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
import ch.braincell.javafx.svg.elem.attr.SVGType;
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

	private final SVGGroup group = new SVGGroup();
	private final Map<String, SVGNode<?>> nodes = new HashMap<>();
	private final Stack<Node> stack = new Stack<>();
	
	// Building CSS for Gradients
	private Map<String, List<String>> gradientStops = new HashMap<>();
	private Map<String, Attributes> gradientAttrs = new HashMap<>();
	private Map<String, String> gradientTypes = new HashMap<>();

	private List<String> currentStops;
	private StringBuilder currentCss;
	private String currentId;
	private boolean inLinear = false;
	private boolean inRadial = false;
	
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

	String theqName = null;

	@Override
	public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
		theqName = qName;
		SVGNode<?> element = nodes.get(qName);
		if (element != null) {
			Node node = element.begin(attributes, mouseEvent);
			buildDataStore(node, attributes);
			stack.push(node);
		} else {
			switch (qName) {
			case "defs" -> {
			}
			case "g" -> {
				Group beforeGroup = activeGroup;
//				activeGroup = group.begin(attributes, mouseEvent);
				activeGroup = new Group();
				getId(attributes, activeGroup);
				getClass(attributes, activeGroup);
				getStyle(attributes, activeGroup);
				getTransform(attributes, activeGroup);
				buildDataStore(activeGroup, attributes);
				beforeGroup.getChildren().add(activeGroup);
			}
			case "set" -> {
			}
			case "svg" -> {
			}
			case "use" -> {
			}
			case "title" -> {
			}
			case "linearGradient" -> {
				inLinear = true;
				currentId = attributes.getValue("id");
				gradientAttrs.put(currentId, attributes);
				gradientTypes.put(currentId, "linear");

				String x1 = attributes.getValue("x1");
				String y1 = attributes.getValue("y1");
				String x2 = attributes.getValue("x2");
				String y2 = attributes.getValue("y2");

				currentCss = new StringBuilder("linear-gradient(from ")
						.append(x1).append(" ").append(y1).append(" to ")
						.append(x2).append(" ").append(y2).append(", ");
				currentStops = new ArrayList<>();
			}
			case "radialGradient" -> {
				inRadial = true;
				currentId = attributes.getValue("id");
				gradientAttrs.put(currentId, attributes);
				gradientTypes.put(currentId, "radial");

				String cx = attributes.getValue("cx");
				String cy = attributes.getValue("cy");
				String r = attributes.getValue("r");
				String fx = attributes.getValue("fx");
				String fy = attributes.getValue("fy");

				currentCss = new StringBuilder("radial-gradient(");
				if (fx != null && fy != null && !fx.equals(cx) && !fy.equals(cy)) {
					double angle = Math.toDegrees(Math.atan2(Double.parseDouble(fy) - Double.parseDouble(cy),
							Double.parseDouble(fx) - Double.parseDouble(cx)));
					double dist = Math.hypot(Double.parseDouble(fx) - Double.parseDouble(cx),
							Double.parseDouble(fy) - Double.parseDouble(cy));
					currentCss.append(String.format("focus-angle %.1fdeg, focus-distance %.1f%%, ", angle, dist * 100));
				}
				String radius = r != null ? r + "px" : "100%"; // radius benötigt Einheit
				currentCss.append("center ").append(cx).append(" ").append(cy)
						.append(", radius ").append(radius).append(", ");
				currentStops = new ArrayList<>();
			}
			case "stop" -> {
				String offset = attributes.getValue("offset");
				String style = attributes.getValue("style");
				String stopColor = extractStyleValue(style, "stop-color");
				String stopOpacity = extractStyleValue(style, "stop-opacity");

				if (stopColor == null) stopColor = attributes.getValue("stop-color");
				if (stopOpacity == null) stopOpacity = attributes.getValue("stop-opacity");

				String color = toHex(stopColor, stopOpacity);
				currentStops.add(color + " " + offset);
			}
			}
		}
	}

	private void getClass(Attributes attributes, Group group) {
		if (attributes.getValue("class") != null) {
			group.getStyleClass().add(attributes.getValue("class"));
		}
	}

	private void getStyle(Attributes attributes, Group group) {
		if (attributes.getValue("style") != null) {
			group.setStyle(SVGType.toCSS.apply(attributes.getValue("style")));
		}
	}

	private void getTransform(Attributes attributes, Group group) {
		if (attributes.getValue("transform") != null) {
			group.getTransforms().addAll(SVGTransform.toTransform.get(attributes));
		}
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
		if ((inLinear && qName.equals("linearGradient")) || (inRadial && qName.equals("radialGradient"))) {
			Attributes attrs = gradientAttrs.get(currentId);
			String href = attrs != null ? attrs.getValue("xlink:href") : null;

			if (href != null && href.startsWith("#")) {
				String refId = href.substring(1);
				List<String> inheritedStops = gradientStops.get(refId);
				if (inheritedStops != null) {
					for (String stop : inheritedStops) {
						currentCss.append(stop).append(", ");
					}
				}
			}

			for (String stop : currentStops) {
				currentCss.append(stop).append(", ");
			}

			// letztes Komma entfernen
			int lastComma = currentCss.lastIndexOf(", ");
			if (lastComma != -1)
				currentCss.delete(lastComma, currentCss.length());

			currentCss.append(")");
			paintServer.put(currentId, currentCss.toString());

			gradientStops.put(currentId, new ArrayList<>(currentStops));

			inLinear = inRadial = false;
		}

		if (nodes.containsKey(qName)) {
			Node node = stack.pop();
			if (buffer != null) {
				SVGNode<?> svgNode = nodes.get(qName);
				svgNode.end(node, buffer.toString());
				buffer = null;
			}
			// add ID of group if node has not itself an ID.
			if (node.getId() == null) {
				node.setId(getParentId(activeGroup));
			}
			// add CSS from parent as it is not inherited in JavaFX from the parent
			if (node.getStyle().isBlank()) {
				node.setStyle(getParentStyle(activeGroup));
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

	private String extractStyleValue(String style, String key) {
		if (style == null) {
			return null;
		}
		Pattern pattern = Pattern.compile("(?i)\\b" + Pattern.quote(key) + "\\b\\s*:\\s*([^;]+)");
		Matcher matcher = pattern.matcher(style);
		return matcher.find() ? matcher.group(1).trim() : null;
	}

	private String toHex(String colorStr, String opacityStr) {
		if (colorStr == null) {
			return "#000000";
		}

		Color color;
		try {
			if (colorStr.startsWith("rgb(")) {
				String[] parts = colorStr.substring(4, colorStr.length() - 1).split(",");
				int r = Integer.parseInt(parts[0].trim());
				int g = Integer.parseInt(parts[1].trim());
				int b = Integer.parseInt(parts[2].trim());
				color = new Color(r, g, b);
			} else {
				color = Color.decode(colorStr);
			}
		} catch (Exception e) {
			color = Color.BLACK;
		}

		int alpha = 255;
		if (opacityStr != null) {
			try {
				alpha = (int) (Double.parseDouble(opacityStr) * 255);
			} catch (NumberFormatException ignored) {
			}
		}

		return String.format("#%02x%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}
}
