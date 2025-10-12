package ch.braincell.javafx.svg.elem;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.xml.sax.Attributes;

import ch.braincell.javafx.svg.elem.attr.SVGDouble;
import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGType;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public abstract class SVGShape<SHAPE extends Shape> extends SVGNode<SHAPE> {
	protected final static SVGObject<Paint> stroke = new SVGObject<>("stroke", SVGType.toPaint);
	protected final static SVGDouble strokeDashOffset = new SVGDouble("stroke-dashoffset", SVGType.toDouble);
	protected final static SVGDouble strokeMiterLimit = new SVGDouble("stroke-miterlimit", SVGType.toDouble);
	protected final static SVGDouble strokeWidth = new SVGDouble("stroke-width", SVGType.toDouble);
	protected final static SVGObject<StrokeLineCap> strokeLineCap = new SVGObject<>("stroke-linecap",
			t -> StrokeLineCap.valueOf(t.toUpperCase()));
	protected final static SVGObject<StrokeLineJoin> strokeLineJoin = new SVGObject<>("stroke-linejoin",
			t -> StrokeLineJoin.valueOf(t.toUpperCase()));
	protected final static SVGDouble cx = new SVGDouble("cx", SVGType.toDouble);
	protected final static SVGDouble cy = new SVGDouble("cy", SVGType.toDouble);
	protected final static SVGDouble rx = new SVGDouble("rx", SVGType.toDouble);
	protected final static SVGDouble ry = new SVGDouble("ry", SVGType.toDouble);
	protected final static SVGDouble r = new SVGDouble("r", SVGType.toDouble);
	protected final static SVGDouble x1 = new SVGDouble("x1", SVGType.toDouble);
	protected final static SVGDouble y1 = new SVGDouble("y1", SVGType.toDouble);
	protected final static SVGDouble x2 = new SVGDouble("x2", SVGType.toDouble);
	protected final static SVGDouble y2 = new SVGDouble("y2", SVGType.toDouble);
	protected final static SVGObject<Paint> fill = new SVGObject<>("fill", SVGType.toPaint);
	protected final static SVGDouble opacity = new SVGDouble("fill-opacity", SVGType.toDouble);
	protected final static SVGObject<Collection<Double>> points = new SVGObject<>("points", points -> {
		List<Double> pointz = new ArrayList<>();
		String[] pointarray = points.split(",");
		for (String point : pointarray) {
			pointz.add(Double.parseDouble(point));
		}
		return pointz;
	});
	protected final static SVGObject<String> textDecoration = new SVGObject<>("text-decoration", SVGType.toString);

	protected SVGShape(String qName) {
		super(qName);
	}

	@Override
	public SHAPE begin(Attributes attributes) {
		SHAPE shape = super.begin(attributes);

		Paint fillPaint = fill.get(attributes);
		Paint strokePaint = stroke.get(attributes);
		
		// TODO: default is black if fill and stroke are null and the fill value is not set to "none")
		if (fillPaint == null && strokePaint == null && !fill.isNone(attributes)) {
			fillPaint = Color.BLACK;
		}
		shape.setFill(fillPaint);
		shape.setStroke(strokePaint);

		opacity.set(shape.opacityProperty(), attributes);
		shape.setStrokeLineCap(strokeLineCap.get(attributes, StrokeLineCap.BUTT));
		shape.setStrokeLineJoin(strokeLineJoin.get(attributes));
		strokeMiterLimit.set(shape.strokeMiterLimitProperty(), attributes);
		strokeWidth.set(shape.strokeWidthProperty(), attributes);
		return shape;
	}

	protected final SHAPE cloneNodeOriginal(SHAPE original) {
		SHAPE clone = cloneShape(original);
		clone.setFill(original.getFill());
		clone.setOpacity(original.getOpacity());
		clone.setStroke(original.getStroke());
		clone.setStrokeLineCap(original.getStrokeLineCap());
		clone.setStrokeLineJoin(original.getStrokeLineJoin());
		clone.setStrokeMiterLimit(original.getStrokeMiterLimit());
		clone.setStrokeWidth(original.getStrokeWidth());

		return clone;
	}

	protected abstract SHAPE cloneShape(SHAPE original);
}
