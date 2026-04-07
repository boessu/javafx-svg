package ch.braincell.javafx.svg.attribute;

import java.util.function.Function;
import java.util.regex.Pattern;

import ch.braincell.javafx.svg.loader.SVGLoader;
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
    /** Pattern to match URL references for paint servers */
    private final static Pattern urlPattern = Pattern.compile("url\\(#([_a-zA-Z0-9\\-\\.]+)\\)");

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
        if (urlPattern.matcher(paintString).matches()) {
            // cut out "id" in url(#id)
            return Paint.valueOf(SVGLoader.getPaintServer(paintString.substring(5, paintString.length() - 1)));
        }
        return Paint.valueOf(paintString);
    };
}
