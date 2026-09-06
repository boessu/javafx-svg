package ch.braincell.javafx.svg.attribute;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ch.braincell.javafx.svg.loader.SVGLoader;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

/**
 * SVG paint attribute handler that converts SVG paint specifications to JavaFX Paint objects.
 * 
 * This class handles the conversion of SVG paint attributes, which can represent various types
 * of paint definitions including:
 * <ul>
 *   <li>Named colors (e.g., "red", "blue")</li>
 *   <li>Hexadecimal color codes (e.g., "#FF0000", "#ff0000")</li>
 *   <li>RGB color specifications (e.g., "rgb(255, 0, 0)")</li>
 *   <li>URL references to gradient or pattern definitions (e.g., "url(#gradient1)")</li>
 * </ul>
 * 
 * The class supports both direct paint specifications and reference-based paint definitions
 * through URL parsing. When a URL reference is encountered, it resolves the reference using
 * the SVGLoader to retrieve the actual paint definition.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGPaint extends SVGFunctionAttribute<Paint> {
    /** {@code url(#id)}, optionally followed by a fallback paint as in {@code url(#grad) red}. */
    private final static Pattern urlPattern = Pattern.compile("url\\(#([_a-zA-Z0-9\\-\\.]+)\\)\\s*(\\S.*)?");

    /** The keyword standing in for the value of the inherited {@code color} property. */
    private final static Pattern currentColorPattern = Pattern.compile("(?i)\\bcurrentColor\\b");

    /**
     * Finds paint references anywhere in a value. Unlike {@link #urlPattern} this does not consume
     * the fallback, so it can scan a style declaration holding several references.
     */
    private final static Pattern referencePattern = Pattern.compile("url\\(#([_a-zA-Z0-9\\-\\.]+)\\)");

    /**
     * Constructs a new SVGPaint handler with the specified attribute name.
     * 
     * @param qName The name of the SVG paint attribute (e.g., "fill", "stroke")
     */
    public SVGPaint(String qName) {
        super(qName, toPaint);
    }

    /**
     * Conversion function that transforms SVG paint specifications to JavaFX Paint objects.
     * 
     * This function handles different paint specification types:
     * <ul>
     *   <li>URL references to paint servers (e.g., "url(#gradient1)") - resolves using SVGLoader</li>
     *   <li>Direct color specifications - converts using Paint.valueOf()</li>
     * </ul>
     * 
     * For URL references, the function:
     * <ol>
     *   <li>Extracts the ID from the URL pattern (e.g., "gradient1" from "url(#gradient1)")</li>
     *   <li>Uses SVGLoader to retrieve the actual paint definition</li>
     *   <li>Converts the resolved paint to a string representation</li>
     * </ol>
     * 
     * For direct color specifications, it uses the standard JavaFX Paint.valueOf() method.
     * 
     * @param paintString The SVG paint specification string
     * @return A JavaFX Paint object representing the converted paint specification
     */
    public static final Function<String, Paint> toPaint = paintString -> {
        Matcher reference = urlPattern.matcher(paintString.trim());
        if (reference.matches()) {
            String painter = SVGLoader.getPaintServer(reference.group(1));
            return painter != null ? Paint.valueOf(painter) : fallback(reference.group(2));
        }
        return Paint.valueOf(paintString);
    };

    /**
     * Determines the paint to use when a reference cannot be resolved. SVG 1.1 uses the paint
     * following the reference, and paints nothing when there is none.
     * 
     * @param paint The fallback paint value, may be {@code null}
     * @return The fallback paint, or a transparent paint if absent or "none"
     */
    private static Paint fallback(String paint) {
        if (paint == null || "none".equalsIgnoreCase(paint)) {
            // TRANSPARENT rather than null, so SVGShape does not substitute the default black.
            return Color.TRANSPARENT;
        }
        return Paint.valueOf(paint);
    }

    /**
     * Re-applies a paint reference at the end of the document if it cannot be resolved yet.
     * 
     * SVG does not require a paint server to be declared before the elements that reference it,
     * but this parser resolves paint while streaming, so a {@code <defs>} block appearing after
     * its referencing shapes would otherwise be missed. Values that are not references, or that
     * already resolve, are left untouched.
     * 
     * @param attributes The attributes of the element being converted
     * @param setter Receives the resolved paint once the whole document has been read
     */
    public void resolveWhenComplete(Map<String, String> attributes, Consumer<Paint> setter) {
        String value = attributes.get(attributeName());
        if (value == null) {
            return;
        }
        Matcher reference = urlPattern.matcher(value.trim());
        if (!reference.matches() || SVGLoader.getPaintServer(reference.group(1)) != null) {
            return;
        }
        // Resolved now, because the attribute map is not retained until the document ends.
        String resolved = resolveCurrentColor(value, attributes);
        SVGLoader.deferPaintResolution(() -> setter.accept(toPaint.apply(resolved)));
    }

    @Override
    public Paint get(Map<String, String> attributes, Paint defaultValue) {
        String value = attributes.get(attributeName());
        if (isNone(attributes)) {
            return null;
        } else if (value != null && "inherit".equalsIgnoreCase(value)) {
            return defaultValue;
        } else if (value != null) {
            return toPaint.apply(resolveCurrentColor(value, attributes));
        }
        return defaultValue;
    }

    /**
     * Substitutes the {@code currentColor} keyword with the value of the {@code color} property
     * in scope, which the style stack has already resolved through the element's ancestors.
     * 
     * @param value The raw SVG paint value
     * @param attributes The attributes of the element being converted
     * @return The paint value with any {@code currentColor} keyword replaced
     */
    private static String resolveCurrentColor(String value, Map<String, String> attributes) {
        return resolveCurrentColor(value, attributes.get("color"));
    }

    /**
     * Substitutes the {@code currentColor} keyword with the {@code color} property in scope.
     * 
     * @param value The raw SVG paint value
     * @param color The value of the {@code color} property in scope, may be {@code null}
     * @return The paint value with any {@code currentColor} keyword replaced
     */
    public static String resolveCurrentColor(String value, String color) {        if (!currentColorPattern.matcher(value).find()) {
            return value;
        }
        // The initial value of the 'color' property is black, and so is a self-reference.
        if (color == null || currentColorPattern.matcher(color).find()) {
            color = "black";
        }
        return currentColorPattern.matcher(value).replaceAll(Matcher.quoteReplacement(color.trim()));
    }

    /**
     * Resolves a paint reference to a CSS paint value, applying the same fallback rules as
     * {@link #toPaint}. Values that are not references are returned unchanged.
     * 
     * @param value The raw SVG paint value
     * @return The resolved CSS paint value
     */
    public static String toCssPaint(String value) {        Matcher reference = urlPattern.matcher(value.trim());
        if (!reference.matches()) {
            return value;
        }
        String painter = SVGLoader.getPaintServer(reference.group(1));
        if (painter != null) {
            return painter;
        }
        return reference.group(2) == null ? "none" : reference.group(2);
    }

    /**
     * @param value A paint value or a whole style declaration
     * @return {@code true} if it references a paint server that is not registered yet
     */
    static boolean hasUnresolvedReference(String value) {
        Matcher references = referencePattern.matcher(value);
        while (references.find()) {
            if (SVGLoader.getPaintServer(references.group(1)) == null) {
                return true;
            }
        }
        return false;
    }
}
