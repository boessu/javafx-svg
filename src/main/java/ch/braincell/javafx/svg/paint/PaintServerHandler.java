package ch.braincell.javafx.svg.paint;

import java.util.HashMap;
import java.util.Map;

import org.xml.sax.SAXException;

public class PaintServerHandler {
	private final Map<String, String> paintServer;
	private SVGGradient gradient;

	public PaintServerHandler() {
		paintServer = new HashMap<>();
		gradient = null;
	}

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
	
	public void clear() {
		paintServer.clear();
		gradient = null;
	}
}
