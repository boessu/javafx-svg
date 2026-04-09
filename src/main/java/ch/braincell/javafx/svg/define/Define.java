package ch.braincell.javafx.svg.define;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Represents a parsed SVG element definition used for handling SVG elements within
 * the {@code <defs>} section and {@code <use>} references. This class serves as a
 * lightweight intermediate representation that captures the essential properties
 * of an SVG element for later conversion into JavaFX nodes.
 * 
 * The {@code Define} class stores:
 * <ul>
 *   <li>Element name (tag name) such as "circle", "rect", "path"</li>
 *   <li>Attributes map containing all SVG attributes</li>
 *   <li>Text content for text elements</li>
 *   <li>Parent-child relationships for hierarchical structure</li>
 *   <li>Identification information via the {@code id} attribute</li>
 * </ul>
 * 
 * This class is primarily used by {@link DefineHandler} to build and manage
 * the internal representation of SVG definitions before converting them into
 * JavaFX nodes.
 * 
 * @author boessu
 * @since 1.0
 */
public class Define {
    /**
     * The name of the SVG element (e.g., "circle", "rect", "path").
     */
    private final String elementName;
    
    /**
     * The unique identifier for this element, extracted from the {@code id} attribute.
     * May be null if no ID is specified.
     */
    private final String id;
    
    /**
     * The text content associated with this element, typically used for text elements.
     * May be null or empty if no text content exists.
     */
    private String text;
    
    /**
     * Indicates whether this element can contain child elements (i.e., is a container).
     * Elements like "g", "defs", "clipPath" are containers, while "circle", "rect", "text"
     * are typically not.
     */
    private final boolean container;
    
    /**
     * A map of all SVG attributes associated with this element.
     */
    private final Map<String, String> attributes;
    
    /**
     * A list of child elements if this is a container element.
     */
    private final List<Define> childs;
    
    /**
     * The parent element in the hierarchical structure.
     */
    private Define parent;
    
    /**
     * Constructs a new Define instance for an SVG element.
     * 
     * @param elementName The name of the SVG element (e.g., "circle", "rect")
     * @param attributes Map containing all SVG attributes for this element
     * @param container Indicates whether this element can contain child elements
     */
    public Define(final String elementName, final Map<String, String> attributes, final boolean container) {
        this.id = attributes.get("id");
        this.elementName = elementName;
        this.attributes = attributes;
        this.childs = new ArrayList<>();
        this.container = container;
    }

    /**
     * Gets the unique identifier of this SVG element.
     * 
     * @return The ID string if specified, or null if no ID was provided
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the name of the SVG element (tag name).
     * 
     * @return The element name as a String (e.g., "circle", "rect", "path")
     */
    public String getElementName() {
        return elementName;
    }

    /**
     * Gets the parent element in the hierarchical structure.
     * 
     * @return The parent Define instance, or null if this is a root element
     */
    public Define getParent() {
        return parent;
    }

    /**
     * Sets the parent element in the hierarchical structure.
     * This method is package-private and intended for internal use by DefineHandler.
     * 
     * @param parent The parent Define instance to set
     */
    private void setParent(Define parent) {
        this.parent = parent;
    }

    /**
     * Gets the text content associated with this element.
     * 
     * @return The text content as a String, or null if no text is present
     */
    public String getText() {
        return text;
    }
    
    /**
     * Sets the text content for this element.
     * 
     * @param text The text content to set
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * Gets all SVG attributes associated with this element.
     * 
     * @return A Map containing attribute names as keys and their values as strings
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * Adds a child element to this Define instance.
     * This method also sets the parent reference on the child element.
     * 
     * @param child The child Define instance to add
     */
    public void addChild(Define child) {
        childs.add(child);
        child.setParent(this);
    }
    
    /**
     * Gets all child elements of this Define instance.
     * 
     * @return A Collection of child Define instances
     */
    public Collection<Define> getChilds() {
        return childs;
    }

    /**
     * Checks whether this element can contain child elements (i.e., is a container).
     * 
     * @return true if this element is a container, false otherwise
     */
    public boolean isContainer() {
        return container;
    }

    /**
     * Returns a string representation of this Define instance for debugging purposes.
     * 
     * @return A formatted string showing all properties of this Define
     */
    @Override
    public String toString() {
        return "Define [elementName=" + elementName + ", id=" + id + ", text=" + text + ", container=" + container
                + ", attributes=" + attributes + ", childs=" + childs + ", parent=" + parent + "]";
    }
}
