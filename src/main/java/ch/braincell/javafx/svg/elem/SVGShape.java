package ch.braincell.javafx.svg.elem;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import ch.braincell.javafx.svg.elem.attr.SVGDouble;
import ch.braincell.javafx.svg.elem.attr.SVGLength;
import ch.braincell.javafx.svg.elem.attr.SVGObject;
import ch.braincell.javafx.svg.elem.attr.SVGPaint;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public abstract class SVGShape<SHAPE extends Shape> extends SVGNode<SHAPE> {
	protected final static SVGPaint stroke = new SVGPaint("stroke");
	protected final static SVGLength strokeDashOffset = new SVGLength("stroke-dashoffset");
	protected final static SVGDouble strokeMiterLimit = new SVGDouble("stroke-miterlimit");
	protected final static SVGLength strokeWidth = new SVGLength("stroke-width");
	protected final static SVGObject<StrokeLineCap> strokeLineCap = new SVGObject<>("stroke-linecap",
			t -> StrokeLineCap.valueOf(t.toUpperCase()));
	protected final static SVGObject<StrokeLineJoin> strokeLineJoin = new SVGObject<>("stroke-linejoin",
			t -> StrokeLineJoin.valueOf(t.toUpperCase()));
	protected final static SVGLength cx = new SVGLength("cx");
	protected final static SVGLength cy = new SVGLength("cy");
	protected final static SVGLength rx = new SVGLength("rx");
	protected final static SVGLength ry = new SVGLength("ry");
	protected final static SVGLength r = new SVGLength("r");
	protected final static SVGLength x1 = new SVGLength("x1");
	protected final static SVGLength y1 = new SVGLength("y1");
	protected final static SVGLength x2 = new SVGLength("x2");
	protected final static SVGLength y2 = new SVGLength("y2");
	protected final static SVGPaint fill = new SVGPaint("fill");
	protected final static SVGDouble opacity = new SVGDouble("fill-opacity");
	protected final static SVGObject<Collection<Double>> points = new SVGObject<>("points", points -> {
		List<Double> pointz = new ArrayList<>();
		String[] pointarray = points.split(",");
		for (String point : pointarray) {
			pointz.add(Double.parseDouble(point));
		}
		return pointz;
	});

	protected SVGShape(String qName) {
		super(qName);
	}

	@Override
	public SHAPE begin(Map<String, String> attributes) {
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
