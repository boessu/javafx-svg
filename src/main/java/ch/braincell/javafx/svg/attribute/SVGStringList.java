package ch.braincell.javafx.svg.attribute;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * SVG string list attribute handler that converts space-separated string lists into collections of strings.
 * 
 * This class handles SVG attributes that contain multiple values separated by whitespace,
 * converting them into immutable collections of individual string values. It's particularly
 * useful for attributes like "class" in HTML/SVG contexts, where multiple values are
 * represented as a single space-separated string.
 * 
 * The conversion process splits the input string by whitespace characters and returns
 * an immutable list of the resulting string components. Empty or blank inputs result
 * in empty collections.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGStringList extends SVGObject<Collection<String>> {

    /**
     * Constructs a new SVGStringList handler with the specified attribute name.
     * 
     * @param qName The name of the SVG string list attribute (e.g., "class", "requiredFeatures")
     */
    public SVGStringList(String qName) {
        super(qName, toStringList);
    }

    /**
     * Conversion function that splits space-separated string values into a collection of strings.
     * 
     * This function processes the input string by:
     * <ol>
     *   <li>Splitting on whitespace characters (spaces, tabs, newlines)</li>
     *   <li>Filtering out empty strings</li>
     *   <li>Returning an immutable list of the resulting string components</li>
     * </ol>
     * 
     * For example:
     * <ul>
     *   <li>"class1 class2 class3" → ["class1", "class2", "class3"]</li>
     *   <li>"  multiple   spaces  " → ["multiple", "spaces"]</li>
     *   <li>"" or null → []</li>
     * </ul>
     * 
     * @param stringList The space-separated string containing multiple values
     * @return An immutable collection of individual string values, or an empty collection for null/empty input
     */
    public static final Function<String, Collection<String>> toStringList = stringList -> {
        if (stringList != null && !stringList.isBlank()) {
            return List.of(stringList.split("\\s+"));
        }
        return List.of();
    };
}
