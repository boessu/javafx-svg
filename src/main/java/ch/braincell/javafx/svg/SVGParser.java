package ch.braincell.javafx.svg;

import ch.braincell.javafx.svg.define.DefineHandler;
import ch.braincell.javafx.svg.loader.SVGLoader;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;

/**
 * A SAX-based parser that converts SVG (Scalable Vector Graphics) content into
 * a JavaFX {@link Group} hierarchy.
 * <p>
 * This loader handles the conversion of standard SVG shapes (rect, circle,
 * path, etc.) into their JavaFX equivalents, supports basic CSS style
 * inheritance, and manages SVG {@code <defs>} and {@code <use>} elements via a
 * {@link DefineHandler}.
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
public class SVGParser {
	private final SVGLoader loader;

	public SVGParser() {
		loader = new SVGLoader();
	}

	/**
	 * Parses an SVG String and creates a Node tree internally, which can be
	 * accessed with {@link SVGLoader#getRoot()}
	 * 
	 * @param svg   the SVG string to parse.
	 * @param event an event handler which can be used to handle mouse events on the
	 *              resulting nodes.
	 */
	public void parse(String svg, EventHandler<? super MouseEvent> event) {
		loader.parseSVG(svg, event);
	}

	/**
	 * Gets the root node of the resulting node tree.
	 * 
	 * @return the root node
	 */
	public Group getRoot() {
		return loader.getRoot();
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
	public static Node getSvgId(Node node) {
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
	public static Node getSvgStyleClass(Node node) {
		if (!node.getStyleClass().isEmpty()) {
			return node;
		} else if (node.getParent() != null) {
			return getSvgStyleClass(node.getParent());
		}
		return node;
	}

	
	/**
	 * Traverses the node hierarchy upwards to find the first parent (or the node
	 * itself) that has Properties (includes the "data-" from SVG.
	 * 
	 * @param node The starting node for the upward search.
	 * @return The first {@link Node} with a Style Class, or the root node if none
	 *         is found.
	 */
	public static Node getSvgProperties(Node node) {
		if (!node.getProperties().isEmpty()) {
			return node;
		} else if (node.getParent() != null) {
			return getSvgProperties(node.getParent());
		}
		return node;
	}
}
