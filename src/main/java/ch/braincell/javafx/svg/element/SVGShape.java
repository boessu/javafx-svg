package ch.braincell.javafx.svg.element;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import ch.braincell.javafx.svg.attribute.SVGDouble;
import ch.braincell.javafx.svg.attribute.SVGDoubleList;
import ch.braincell.javafx.svg.attribute.SVGLength;
import ch.braincell.javafx.svg.attribute.SVGLengthList;
import ch.braincell.javafx.svg.attribute.SVGObject;
import ch.braincell.javafx.svg.attribute.SVGPaint;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Abstract base class for converting SVG elements that represent graphical
 * shapes into JavaFX Shape objects. This class extends {@link SVGNode} and
 * provides additional functionality specific to shape elements, including
 * stroke and fill properties, line styling attributes, and common
 * shape-specific attribute handling.
 * 
 * The key features of this class include:
 * <ul>
 * <li>Handling fill and stroke properties with {@code fill} and {@code stroke}
 * attributes</li>
 * <li>Support for stroke styling attributes like line cap, line join, and dash
 * patterns</li>
 * <li>Shape-specific geometric attribute handlers (center coordinates, radii,
 * etc.)</li>
 * <li>Default color handling when no fill or stroke is specified</li>
 * </ul>
 * 
 * @param <SHAPE> The type of JavaFX Shape that this converter creates
 * 
 * @author boessu
 * @since 1.0
 */
public abstract class SVGShape<SHAPE extends Shape> extends SVGNode<SHAPE> {
	/**
	 * SVG attribute handler for the {@code stroke} attribute which defines the
	 * color or pattern of the shape's outline.
	 */
	protected final static SVGPaint stroke = new SVGPaint("stroke");

	/**
	 * SVG attribute handler for the {@code stroke-dashoffset} attribute which
	 * specifies the offset into the stroke dash array.
	 */
	protected final static SVGLength strokeDashOffset = new SVGLength("stroke-dashoffset");

	/**
	 * SVG attribute handler for the {@code stroke-miterlimit} attribute which
	 * controls the maximum length of miter joins.
	 */
	protected final static SVGDouble strokeMiterLimit = new SVGDouble("stroke-miterlimit");

	/**
	 * SVG attribute handler for the {@code stroke-width} attribute which defines
	 * the thickness of the shape's outline.
	 */
	protected final static SVGLength strokeWidth = new SVGLength("stroke-width");

	/**
	 * SVG attribute handler for the {@code stroke-dasharray} attribute which
	 * defines the pattern of dashes and gaps used to draw the shape's outline.
	 */
	protected final static SVGLengthList strokeDashArray = new SVGLengthList("stroke-dasharray");

	/**
	 * SVG attribute handler for the {@code stroke-linecap} attribute which
	 * specifies the shape to be used at the end of open subpaths.
	 */
	protected final static SVGObject<StrokeLineCap> strokeLineCap = new SVGObject<>("stroke-linecap",
			t -> StrokeLineCap.valueOf(t.toUpperCase(Locale.ROOT)));

	/**
	 * SVG attribute handler for the {@code stroke-linejoin} attribute which
	 * specifies how corners are rendered in stroked shapes.
	 */
	protected final static SVGObject<StrokeLineJoin> strokeLineJoin = new SVGObject<>("stroke-linejoin",
			t -> StrokeLineJoin.valueOf(t.toUpperCase(Locale.ROOT)));

	/**
	 * SVG attribute handler for the {@code cx} attribute which defines the
	 * x-coordinate of the center point.
	 */
	protected final static SVGLength cx = new SVGLength("cx");

	/**
	 * SVG attribute handler for the {@code cy} attribute which defines the
	 * y-coordinate of the center point.
	 */
	protected final static SVGLength cy = new SVGLength("cy");

	/**
	 * SVG attribute handler for the {@code rx} attribute which defines the
	 * horizontal radius.
	 */
	protected final static SVGLength rx = new SVGLength("rx");

	/**
	 * SVG attribute handler for the {@code ry} attribute which defines the vertical
	 * radius.
	 */
	protected final static SVGLength ry = new SVGLength("ry");

	/**
	 * SVG attribute handler for the {@code r} attribute which defines the radius.
	 */
	protected final static SVGLength r = new SVGLength("r");

	/**
	 * SVG attribute handler for the {@code x1} attribute which defines the
	 * x-coordinate of the start point.
	 */
	protected final static SVGLength x1 = new SVGLength("x1");

	/**
	 * SVG attribute handler for the {@code y1} attribute which defines the
	 * y-coordinate of the start point.
	 */
	protected final static SVGLength y1 = new SVGLength("y1");

	/**
	 * SVG attribute handler for the {@code x2} attribute which defines the
	 * x-coordinate of the end point.
	 */
	protected final static SVGLength x2 = new SVGLength("x2");

	/**
	 * SVG attribute handler for the {@code y2} attribute which defines the
	 * y-coordinate of the end point.
	 */
	protected final static SVGLength y2 = new SVGLength("y2");

	/**
	 * SVG attribute handler for the {@code fill} attribute which defines the color
	 * or pattern used to fill the shape.
	 */
	protected final static SVGPaint fill = new SVGPaint("fill");

	/**
	 * SVG attribute handler for the {@code fill-opacity} attribute which specifies
	 * the opacity of the fill.
	 */
	protected final static SVGDouble fillOpacity = new SVGDouble("fill-opacity");

	/**
	 * SVG attribute handler for the {@code stroke-opacity} attribute which specifies
	 * the opacity of the stroke.
	 */
	protected final static SVGDouble strokeOpacity = new SVGDouble("stroke-opacity");

	/**
	 * SVG attribute handler for the {@code points} attribute which defines a list
	 * of coordinate pairs for shapes like polygon and polyline.
	 */
	protected final static SVGDoubleList points = new SVGDoubleList("points");

	/**
	 * Constructs an SVG shape converter with the specified qualified name.
	 * 
	 * @param qName The tag name of the SVG element (e.g., "circle", "rect", "path")
	 */
	protected SVGShape(String qName) {
		super(qName);
	}

	/**
	 * Creates a JavaFX Shape from the provided SVG attributes and applies
	 * shape-specific properties. This method handles fill, stroke, and other shape
	 * styling attributes, setting them on the created shape. It also handles
	 * default color assignment when no fill or stroke is explicitly specified.
	 * 
	 * @param attributes Map containing SVG element attributes
	 * @return A new JavaFX Shape instance with properties set according to the SVG
	 *         attributes
	 */
	@Override
	public SHAPE begin(Map<String, String> attributes) {
		SHAPE shape = super.begin(attributes);

		Paint fillPaint = fill.get(attributes);
		Paint strokePaint = stroke.get(attributes);

		if (fillPaint == null && !fill.isNone(attributes)) {
			fillPaint = Color.BLACK;
		}
		shape.setFill(withOpacity(fillPaint, fillOpacity.get(attributes)));
		shape.setStroke(withOpacity(strokePaint, strokeOpacity.get(attributes)));

		// A <defs> block may legally follow the shapes that reference it.
		fill.resolveWhenComplete(attributes, paint -> shape.setFill(withOpacity(paint, fillOpacity.get(attributes))));
		stroke.resolveWhenComplete(attributes,
				paint -> shape.setStroke(withOpacity(paint, strokeOpacity.get(attributes))));

		shape.setStrokeLineCap(strokeLineCap.get(attributes, StrokeLineCap.BUTT));
		shape.setStrokeLineJoin(strokeLineJoin.get(attributes));
		strokeMiterLimit.set(shape.strokeMiterLimitProperty(), attributes);
		strokeWidth.set(shape.strokeWidthProperty(), attributes);
		strokeDashOffset.set(shape.strokeDashOffsetProperty(), attributes);
		shape.getStrokeDashArray().addAll(strokeDashArray.get(attributes, List.of()));

		return shape;
	}

	/**
	 * Scales the alpha of a paint by an SVG opacity property. SVG multiplies, so a
	 * half-transparent colour at {@code fill-opacity="0.5"} ends up at a quarter.
	 *
	 * @param paint   the paint to fade, may be {@code null}
	 * @param opacity the opacity property, or {@code null} when it is not set
	 * @return the faded paint, or the original one for a gradient, whose stops would
	 *         each have to be rewritten
	 */
	private static Paint withOpacity(Paint paint, Double opacity) {
		if (opacity == null || !(paint instanceof Color color)) {
			return paint;
		}
		return color.deriveColor(0, 1, 1, Math.clamp(opacity, 0.0, 1.0));
	}
}
