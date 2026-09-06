package ch.braincell.javafx.svg.attribute;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.scene.transform.Affine;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Shear;
import javafx.scene.transform.Transform;
import javafx.scene.transform.Translate;

/**
 * SVG transform attribute handler that converts SVG transform strings into JavaFX Transform objects.
 * 
 * This class handles the parsing and conversion of SVG transform attribute values into JavaFX
 * Transform objects. It supports all major SVG transform functions:
 * <ul>
 *   <li>translate(x [y]) - moves elements by x and y coordinates</li>
 *   <li>scale(x [y]) - scales elements by x and y factors</li>
 *   <li>rotate(a [x y]) - rotates elements by angle about a point</li>
 *   <li>skewX(a) - skews elements along the x-axis</li>
 *   <li>skewY(a) - skews elements along the y-axis</li>
 *   <li>matrix(a b c d e f) - applies a 2D transformation matrix</li>
 * </ul>
 * 
 * The class provides methods to parse transform strings and convert them into collections
 * of JavaFX Transform objects that can be applied to JavaFX nodes.
 * 
 * The translate(x [y]) transform function moves the object by x and y. If y is
 * not provided, it is assumed to be 0.
 * 
 * <pre>
 * translate{2}(x{+1}[, y{+2}])
 * </pre>
 * 
 * The scale(x [y]) transform function specifies a scale operation by x and y.
 * If y is not provided, it is assumed to be equal to x.
 * 
 * <pre>
 * scale{6}(x{+1}[, y{+2}])
 * </pre>
 * 
 * The rotate(a [x y]) transform function specifies a rotation by a degrees
 * about a given point. If optional parameters x and y are not supplied, the
 * rotation is about the origin of the current user coordinate system. If
 * optional parameters x and y are supplied, the rotation is about the point (x,
 * y).
 * 
 * <pre>
 * rotate{10}(angle{+1}[, x{+3}, y{+4}])
 * </pre>
 * 
 * The skewX(a) transform function specifies a skew transformation along the x
 * axis by a degrees.<br/>
 * 
 * <pre>
 * skewX{16}(angle{+1})
 * </pre>
 * 
 * The skewY(a) transform function specifies a skew transformation along the y
 * axis by a degrees.
 * 
 * <pre>
 * skewY{19}(angle{+1})
 * </pre>
 * 
 * The matrix(a b c d e f) transform function specifies a transformation in the
 * form of a transformation matrix of six values. matrix(a,b,c,d,e,f) is
 * equivalent to applying the transformation.
 * 
 * <pre>
 * matrix{22}(a{+1} b{+2} c{+3} d{+4} e{+5} f{+6})
 * </pre>
 * <table>
 * <caption>SVG Transformationmatrix</caption>
 * <tr>
 * <td>a</td>
 * <td>c</td>
 * <td>e</td>
 * </tr>
 * <tr>
 * <td>b</td>
 * <td>d</td>
 * <td>f</td>
 * </tr>
 * <tr>
 * <td>0</td>
 * <td>0</td>
 * <td>1</td>
 * </tr>
 * </table>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGTransform extends SVGFunctionAttribute<Collection<Transform>> {
    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = Logger.getLogger(SVGTransform.class.getName());

    /** Predefined instance for handling the "transform" attribute */
	public static final SVGTransform transform = new SVGTransform("transform");

    /** Predefined instance for handling the "gradientTransform" attribute */
	public static final SVGTransform gradientTransform = new SVGTransform("gradientTransform");
	
    /** Pattern to match transform command syntax: command(parameters) */
	private static final Pattern commandPattern = Pattern.compile("(\\w+)\\s*\\(([^)]+)\\)");

    /**
     * Constructs a new SVGTransform handler with the specified attribute name.
     * 
     * @param attributeName The name of the SVG transform attribute (e.g., "transform", "gradientTransform")
     */
	public SVGTransform(String attributeName) {
        super(attributeName, SVGTransform::parseTransform);
	}

    /**
     * Parses an SVG transform string into a collection of JavaFX Transform objects.
     * 
     * This method processes a complete transform string containing one or more transform commands
     * and converts them into the corresponding JavaFX Transform objects. Each command is parsed
     * according to its specific syntax and parameters.
     * 
     * The supported transform types and their parameter formats:
     * <ul>
     *   <li>translate(x [y]) - accepts 1-2 numeric parameters</li>
     *   <li>scale(x [y]) - accepts 1-2 numeric parameters</li>
     *   <li>rotate(a [x y]) - accepts 1-3 numeric parameters</li>
     *   <li>skewX(a) - accepts 1 numeric parameter</li>
     *   <li>skewY(a) - accepts 1 numeric parameter</li>
     *   <li>matrix(a b c d e f) - accepts 6 numeric parameters</li>
     * </ul>
     * 
     * @param input The SVG transform string to parse (e.g., "translate(10, 20) scale(2) rotate(45)")
     * @return A collection of JavaFX Transform objects representing the parsed transforms
     */
    private static Collection<Transform> parseTransform(String input) {
        List<Transform> transforms = new ArrayList<>();
        Matcher matcher = commandPattern.matcher(input);

        while (matcher.find()) {
            String command = matcher.group(1).toLowerCase(Locale.ROOT);
            String parameters = matcher.group(2).trim();
            String[] values = parameters.isEmpty() ? new String[0] : parameters.split("[,\\s]+");

            try {
                switch (command) {
                    case "translate" -> {
                        double x = Double.parseDouble(values[0]);
                        double y = (values.length > 1) ? Double.parseDouble(values[1]) : 0;
                        transforms.add(new Translate(x, y));
                    }
                    case "scale" -> {
                        double x = Double.parseDouble(values[0]);
                        double y = (values.length > 1) ? Double.parseDouble(values[1]) : x;
                        transforms.add(new Scale(x, y));
                    }
                    case "rotate" -> {
                        double angle = Double.parseDouble(values[0]);
                        if (values.length > 2) {
                            double cx = Double.parseDouble(values[1]);
                            double cy = Double.parseDouble(values[2]);
                            transforms.add(new Rotate(angle, cx, cy));
                        } else {
                            transforms.add(new Rotate(angle));
                        }
                    }
                    case "skewx" -> {
                        double angle = Math.tan(Math.toRadians(Double.parseDouble(values[0])));
                        transforms.add(new Shear(angle, 0));
                    }
                    case "skewy" -> {
                        double angle = Math.tan(Math.toRadians(Double.parseDouble(values[0])));
                        transforms.add(new Shear(0, angle));
                    }
                    case "matrix" -> {
                        if (values.length == 6) {
                            double a = Double.parseDouble(values[0]);
                            double b = Double.parseDouble(values[1]);
                            double c = Double.parseDouble(values[2]);
                            double d = Double.parseDouble(values[3]);
                            double e = Double.parseDouble(values[4]);
                            double f = Double.parseDouble(values[5]);
                            transforms.add(new Affine(a, c, e, b, d, f));
                        }
                    }
                    default -> {
                        LOGGER.warning("Unknown Transform-Command: " + command);
                    }
                }
            } catch (NumberFormatException | IndexOutOfBoundsException ex) {
                LOGGER.warning("Invalid " + command + " transform parameters: " + Arrays.toString(values) + " - " + ex.getMessage());
            }
        }

        return transforms;
    }

    /**
     * Retrieves the parsed transform collection from the provided map.
     * 
     * @param attributes The map containing SVG attributes
     * @return A collection of JavaFX Transform objects, or an empty collection if no transform is found
     */
    public Collection<Transform> get(Map<String, String> attributes) {
        return get(attributes, List.of());
    }
}
