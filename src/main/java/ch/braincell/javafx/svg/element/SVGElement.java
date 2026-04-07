package ch.braincell.javafx.svg.element;

import java.util.Map;

/**
 * Abstract base class for converting SVG elements into JavaFX graphical nodes.
 * This class provides the fundamental structure for SVG element conversion,
 * defining the contract for creating JavaFX nodes from SVG attributes and
 * handling element lifecycle.
 * 
 * The conversion process follows a two-phase approach:
 * <ol>
 * <li><b>Begin phase:</b> The {@link #begin(Map)} method is called with SVG
 * attributes, which creates and initializes a JavaFX node based on those
 * attributes.</li>
 * <li><b>End phase:</b> The {@link #end(Object, String)} method is called with
 * the created node and any text content, allowing for final processing (e.g.,
 * setting text).</li>
 * </ol>
 * 
 * Subclasses must implement:
 * <ul>
 * <li>{@link #create(Map)} - to create the JavaFX node from SVG attributes</li>
 * <li>{@link #end(Object, String)} - to process final content (text) or perform
 * cleanup</li>
 * <li>{@link #getType()} - to specify the type of JavaFX node being
 * created</li>
 * </ul>
 * 
 * @param <TYPE> The type of JavaFX node that this converter creates
 * 
 * @author boessu
 * @since 1.0
 */
public abstract class SVGElement<TYPE> {

	/**
	 * The qualified name (tag name) of the SVG element this converter handles.
	 */
	private String qName;

	/**
	 * Constructs an SVG element converter with the specified qualified name.
	 * 
	 * @param qName The tag name of the SVG element (e.g., "circle", "rect", "path")
	 */
	protected SVGElement(String qName) {
		this.qName = qName;
	}

	/**
	 * Gets the qualified name (tag name) of the SVG element this converter handles.
	 * 
	 * @return The tag name as a String
	 */
	public String getQName() {
		return qName;
	}

	/**
	 * Creates a JavaFX node from the provided SVG attributes. This method is called
	 * during the "begin" phase of element processing.
	 * 
	 * @param attributes Map containing SVG element attributes as key-value pairs
	 * @return A new JavaFX node instance initialized with the specified attributes
	 */
	public TYPE begin(Map<String, String> attributes) {
		TYPE result = create(attributes);
		return result;
	}

	/**
	 * Abstract method that must be implemented to create a JavaFX node from SVG
	 * attributes. This is the core conversion logic for creating the appropriate
	 * JavaFX node type.
	 * 
	 * @param attributes Map containing SVG element attributes as key-value pairs
	 * @return A new JavaFX node instance initialized with the specified attributes
	 */
	protected abstract TYPE create(Map<String, String> attributes);

	/**
	 * Processes the completed JavaFX node and any associated text content. This
	 * method is called during the "end" phase of element processing, typically
	 * after all child elements have been processed and before the node is added to
	 * its parent.
	 * 
	 * @param element The JavaFX node that was created by the {@link #create(Map)}
	 *                method
	 * @param text    The text content associated with this element (may be null or
	 *                empty)
	 */
	public abstract void end(TYPE element, String text);

	/**
	 * Returns the class type of the JavaFX node created by this converter. This
	 * information is useful for type checking and reflection purposes.
	 * 
	 * @return The {@link Class} object representing the type of JavaFX node created
	 */
	public abstract Class<TYPE> getType();
}
