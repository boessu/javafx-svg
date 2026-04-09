package ch.braincell.javafx.svg;

import java.util.function.Predicate;

import ch.braincell.javafx.svg.define.DefineHandler;
import ch.braincell.javafx.svg.loader.MouseEventHandler;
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
 * * <b>Key Features:</b>
 * <ul>
 * <li><b>Paint Servers:</b> Supports linear and radial gradients.</li>
 * <li><b>Definitions:</b> Supports re-usable elements via
 * {@code <use href="#id">}.</li>
 * <li><b>Data Attributes:</b> Automatically maps {@code data-*} attributes to
 * {@link Node#getProperties()}.</li>
 * <li><b>Event Handling:</b> Allows attaching a global {@link EventHandler} to
 * all generated nodes during the parsing process.</li>
 * </ul>
 * 
 * @author boessu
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
	 * @param svg the SVG string to parse.
	 */
	public void parse(String svg) {
		loader.parseSVG(svg, new MouseEventHandler(null, null, null));
	}

	/**
	 * Parses an SVG String and creates a Node tree internally, which can be
	 * accessed with {@link SVGLoader#getRoot()}
	 * 
	 * @param svg     the SVG string to parse.
	 * @param onClick an event handler which can be used to handle mouse clicking
	 *                events on the resulting nodes.
	 */
	public void parse(String svg, EventHandler<? super MouseEvent> onClick) {
		loader.parseSVG(svg, new MouseEventHandler(onClick, null, null));
	}

	/**
	 * Parses an SVG String and creates a Node tree internally, which can be
	 * accessed with {@link SVGLoader#getRoot()}
	 * 
	 * @param svg       the SVG string to parse.
	 * @param onClick   an event handler which can be used to handle mouse clicking
	 *                  events on the resulting nodes.
	 * @param onEntered an event handler which can be used to handle mouse entering
	 *                  events on the resulting nodes.
	 * @param onExited  an event handler which can be used to handle mouse exiting
	 *                  events on the resulting nodes.
	 */
	public void parse(String svg, EventHandler<? super MouseEvent> onClick, EventHandler<? super MouseEvent> onEntered,
			EventHandler<? super MouseEvent> onExited) {
		loader.parseSVG(svg, new MouseEventHandler(onClick, onEntered, onExited));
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
		return climb(node, test -> test.getId() != null);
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
		return climb(node, test -> !test.getStyleClass().isEmpty());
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
		return climb(node, n -> !n.getProperties().isEmpty());
	}

	/**
	 * Traverses the node hierarchy upwards starting from the given node to find the
	 * first parent (or the node itself) that satisfies the specified predicate
	 * test.
	 * 
	 * <p>
	 * This method performs a top-down traversal of the node tree, examining each
	 * node in the hierarchy until it finds one that matches the provided condition
	 * or reaches the root node. If the starting node itself satisfies the
	 * predicate, it will be returned immediately.
	 * </p>
	 *
	 * @param node The starting node from which to begin the upward traversal
	 * @param test A predicate function that determines whether a node satisfies the
	 *             search criteria
	 * @return The first node in the hierarchy (starting from the given node and
	 *         going up to parents) that satisfies the predicate, or the root node
	 *         if no matching node is found in the hierarchy
	 * @throws NullPointerException if either {@code node} or {@code test} is null
	 */
	private static Node climb(Node node, Predicate<Node> test) {
		if (test.test(node) || node.getParent() == null)
			return node;
		return climb(node.getParent(), test);
	}
}
