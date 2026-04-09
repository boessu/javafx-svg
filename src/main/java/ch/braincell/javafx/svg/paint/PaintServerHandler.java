package ch.braincell.javafx.svg.paint;

import java.util.HashMap;
import java.util.Map;

import org.xml.sax.SAXException;

/**
 * Handler class for managing SVG paint servers, specifically gradients (linear
 * and radial) during the SVG parsing process. This class processes gradient
 * definitions and stores them for later retrieval when applying paints to SVG
 * elements.
 * 
 * The PaintServerHandler is responsible for:
 * <ul>
 * <li>Creating gradient objects when encountering {@code <linearGradient>} or
 * {@code <radialGradient>} tags</li>
 * <li>Processing stop points within gradients using the {@code <stop>}
 * element</li>
 * <li>Storing gradient definitions with their IDs for later reference</li>
 * <li>Converting SVG gradient definitions into CSS-compatible gradient
 * strings</li>
 * </ul>
 * 
 * This handler works in conjunction with the SVG parsing process to ensure that
 * gradient definitions are properly captured and can be referenced by other SVG
 * elements.
 * 
 * @author boessu
 * @since 1.0
 */
public class PaintServerHandler {
	private final Map<String, String> paintServer;
	private SVGGradient gradient;

	/**
	 * Constructs a new PaintServerHandler with an empty paint server map.
	 * Initializes the internal state for processing gradient definitions.
	 */

	public PaintServerHandler() {
		paintServer = new HashMap<>();
		gradient = null;
	}

	/**
	 * Processes the start of an SVG element to handle gradient definitions. This
	 * method is called when encountering opening tags during SAX parsing.
	 * 
	 * @param qName      The qualified name of the element
	 * @param attributes A map of attribute key-value pairs for the element
	 * @return true if the element was a gradient-related tag that was processed,
	 *         false otherwise
	 * @throws SAXException if there are issues with nested gradients or invalid
	 *                      gradient structure
	 */
	public boolean start(String qName, Map<String, String> attributes) throws SAXException {
		switch (qName) {
		case "linearGradient", "radialGradient" -> {
			if (gradient != null)
				throw new SAXException("Gradients intertwined");
			gradient = qName.equals("linearGradient") ? new SVGLinearGradient(attributes)
					: new SVGRadialGradient(attributes);
			return true;
		}
		case "stop" -> {
			if (gradient == null)
				throw new SAXException("Stop outside gradient");
			gradient.stop(attributes);
			return true;
		}
		}
		return false;
	}

	/**
	 * Processes the end of an SVG element to finalize gradient definitions. This
	 * method is called when encountering closing tags during SAX parsing.
	 * 
	 * @param qName The qualified name of the element
	 * @return true if the element was a gradient-related tag that was processed,
	 *         false otherwise
	 */
	public boolean end(String qName) {
		switch (qName) {
		case "linearGradient", "radialGradient" -> {
			paintServer.put(gradient.getId(), gradient.end());
			gradient = null;
			return true;
		}
		case "stop" -> {
			return true;
		}
		}
		return false;
	}

	/**
	 * Returns the CSS string representation of a paint server (gradient) registered
	 * during the parsing phase.
	 * 
	 * @param id The ID of the gradient (without the '#'prefix).
	 * 
	 * @return The CSS gradient string, or {@code null} if not found.
	 */
	public String getPaintServer(String substring) {
		return paintServer.get(substring);
	}

	/**
	 * Clears all stored paint server definitions and resets the handler state. This
	 * method should be called at the beginning of parsing or when cleaning up to
	 * ensure a clean state for processing new SVG content.
	 */
	public void clear() {
		paintServer.clear();
		gradient = null;
	}
}
