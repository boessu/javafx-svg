package ch.braincell.javafx.svg.elem.attr;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.scene.transform.Affine;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Shear;
import javafx.scene.transform.Transform;
import javafx.scene.transform.Translate;

/**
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
 */
public class SVGTransform extends SVGFunctionAttribute<Collection<Transform>> {

	public static final SVGTransform transform = new SVGTransform("transform");
	public static final SVGTransform gradientTransform = new SVGTransform("gradientTransform");
	
	private static final Pattern commandPattern = Pattern.compile("(\\w+)\\s*\\(([^)]+)\\)");

	public SVGTransform(String attributeName) {
        super(attributeName, SVGTransform::parseTransform);
	}

    private static Collection<Transform> parseTransform(String input) {
        List<Transform> transforms = new ArrayList<>();
        Matcher matcher = commandPattern.matcher(input);

        while (matcher.find()) {
            String command = matcher.group(1).toLowerCase(Locale.ROOT);
            String[] values = matcher.group(2).split("[,\\s]+");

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
                        System.err.println("Unknown Transform-Command: " + command);
                    }
                }
            } catch (NumberFormatException | IndexOutOfBoundsException ex) {
                System.err.println("Error in parsing at '" + command + "': " + Arrays.toString(values));
            }
        }

        return transforms;
    }

    public Collection<Transform> get(Map<String, String> attributes) {
        return get(attributes, List.of());
    }
}
