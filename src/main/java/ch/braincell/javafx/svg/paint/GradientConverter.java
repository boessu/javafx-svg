package ch.braincell.javafx.svg.paint;

import javafx.scene.paint.*;
import java.util.*;
import java.util.stream.*;

import org.xml.sax.Attributes;

public class GradientConverter {

    public static Paint toJavaFxPaint(SVGGradient gradient) {
        String css = gradient.end();
        return Paint.valueOf(css);
    }

    public static LinearGradient toLinearGradient(SVGGradient gradient) {
        Attributes attr = gradient.getAttributes();
        double x1 = parseCoord(attr.getValue("x1"));
        double y1 = parseCoord(attr.getValue("y1"));
        double x2 = parseCoord(attr.getValue("x2"));
        double y2 = parseCoord(attr.getValue("y2"));

        List<Stop> stops = parseStops(gradient.getCurrentStops());

        return new LinearGradient(x1, y1, x2, y2, true, CycleMethod.NO_CYCLE, stops);
    }

    public static javafx.scene.paint.RadialGradient toRadialGradient(SVGGradient gradient) {
        Attributes attr = gradient.getAttributes();
        double cx = parseCoord(attr.getValue("cx"));
        double cy = parseCoord(attr.getValue("cy"));
        double r = parseCoord(attr.getValue("r"));

        double fx = parseCoord(attr.getValue("fx"));
        double fy = parseCoord(attr.getValue("fy"));

        double angle = 0;
        double distance = 0;
        if (!Double.isNaN(fx) && !Double.isNaN(fy) && fx != cx && fy != cy) {
            angle = Math.toDegrees(Math.atan2(fy - cy, fx - cx));
            distance = Math.hypot(fx - cx, fy - cy);
        }

        List<Stop> stops = parseStops(gradient.getCurrentStops());

        return new javafx.scene.paint.RadialGradient(angle, distance, cx, cy, r, true, CycleMethod.NO_CYCLE, stops);
    }

    private static double parseCoord(String value) {
        if (value == null) return 0.5;
        value = value.trim().replace("%", "");
        try {
            return Double.parseDouble(value) / 100.0;
        } catch (NumberFormatException e) {
            return 0.5;
        }
    }

    private static List<Stop> parseStops(List<String> stopStrings) {
        return stopStrings.stream()
            .map(s -> {
                String[] parts = s.split(" ");
                Color color = Color.web(parts[0]);
                double offset = parseOffset(parts[1]);
                return new Stop(offset, color);
            })
            .collect(Collectors.toList());
    }

    private static double parseOffset(String offsetStr) {
        offsetStr = offsetStr.trim().replace("%", "");
        try {
            return Double.parseDouble(offsetStr) / 100.0;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}