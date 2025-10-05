package ch.braincell.javafx.svg.paint;

import org.xml.sax.Attributes;

public class SVGRadialGradient extends SVGGradient {

	public SVGRadialGradient(Attributes attributes) {
		super("radialGradient", attributes);
	}

	@Override
	public StringBuilder startGradient(Attributes attributes) {
		String cx = attributes.getValue("cx");
		String cy = attributes.getValue("cy");
		String r = attributes.getValue("r");
		String fx = attributes.getValue("fx");
		String fy = attributes.getValue("fy");
		String spreadMethod = attributes.getValue("spreadMethod");
		String gradientUnits = attributes.getValue("gradientUnits");
		String transform = attributes.getValue("gradientTransform");

		boolean proportional = !"userSpaceOnUse".equalsIgnoreCase(gradientUnits);

		double cxVal = parseCoord(cx, proportional);
		double cyVal = parseCoord(cy, proportional);
		double fxVal = fx != null ? parseCoord(fx, proportional) : cxVal;
		double fyVal = fy != null ? parseCoord(fy, proportional) : cyVal;

		// Apply transform if present
		if (transform != null) {
			double[] transformed = applyTransform(transform, fxVal, fyVal, cxVal, cyVal);
			fxVal = transformed[0];
			fyVal = transformed[1];
			cxVal = transformed[2];
			cyVal = transformed[3];
		}

		StringBuilder currentCss = new StringBuilder("radial-gradient(");

		if (fx != null && fy != null && (fxVal != cxVal || fyVal != cyVal)) {
			double angle = Math.toDegrees(Math.atan2(fyVal - cyVal, fxVal - cxVal));
			double dist = Math.hypot(fxVal - cxVal, fyVal - cyVal);
			currentCss.append(String.format("focus-angle %.1fdeg, focus-distance %.1f%%, ", angle, dist * 100));
		}

		String radius = formatRadius(r, proportional);
		currentCss.append("center ").append(formatPercent(cxVal)).append(" ").append(formatPercent(cyVal))
				.append(", radius ").append(radius).append(", ");

		if (spreadMethod != null) {
			currentCss.append("repeat".equalsIgnoreCase(spreadMethod) ? "repeat, "
					: "reflect".equalsIgnoreCase(spreadMethod) ? "reflect, " : "");
		}

		return currentCss;
	}

	private double parseCoord(String value, boolean proportional) {
		if (value == null || value.isEmpty())
			return 0.5;
		value = value.trim();
		try {
			if (value.endsWith("%")) {
				return Double.parseDouble(value.replace("%", "")) / 100.0;
			} else {
				double val = Double.parseDouble(value);
				return proportional ? val / 100.0 : val;
			}
		} catch (NumberFormatException e) {
			return 0.5;
		}
	}

	private String formatRadius(String r, boolean proportional) {
		if (r == null || r.isEmpty())
			return "100%";
		r = r.trim();
		if (r.endsWith("%") || r.endsWith("px"))
			return r;
		try {
			double val = Double.parseDouble(r);
			return proportional ? val + "%" : val + "px";
		} catch (NumberFormatException e) {
			return "100%";
		}
	}

	private String formatPercent(double value) {
		return String.format("%.1f%%", value * 100);
	}

	private double[] applyTransform(String transform, double fx, double fy, double cx, double cy) {
		double fxOut = fx, fyOut = fy;
		double cxOut = cx, cyOut = cy;

		String[] ops = transform.split("\\)");
		for (String op : ops) {
			op = op.trim();
			if (op.isEmpty())
				continue;

			if (op.startsWith("matrix(")) {
				String[] vals = op.substring(7).split("[,\\s]+");
				if (vals.length == 6) {
					try {
						double a = Double.parseDouble(vals[0]);
						double b = Double.parseDouble(vals[1]);
						double c = Double.parseDouble(vals[2]);
						double d = Double.parseDouble(vals[3]);
						double e = Double.parseDouble(vals[4]);
						double f = Double.parseDouble(vals[5]);

						fxOut = a * fxOut + c * fyOut + e;
						fyOut = b * fxOut + d * fyOut + f;
						cxOut = a * cxOut + c * cyOut + e;
						cyOut = b * cxOut + d * cyOut + f;
					} catch (NumberFormatException ignored) {
					}
				}
			} else if (op.startsWith("translate(")) {
				String[] vals = op.substring(10).split("[,\\s]+");
				try {
					double tx = Double.parseDouble(vals[0]);
					double ty = vals.length > 1 ? Double.parseDouble(vals[1]) : 0;
					fxOut += tx;
					fyOut += ty;
					cxOut += tx;
					cyOut += ty;
				} catch (NumberFormatException ignored) {
				}
			} else if (op.startsWith("scale(")) {
				String[] vals = op.substring(6).split("[,\\s]+");
				try {
					double sx = Double.parseDouble(vals[0]);
					double sy = vals.length > 1 ? Double.parseDouble(vals[1]) : sx;
					fxOut *= sx;
					fyOut *= sy;
					cxOut *= sx;
					cyOut *= sy;
				} catch (NumberFormatException ignored) {
				}
			} else if (op.startsWith("rotate(")) {
				String[] vals = op.substring(7).split("[,\\s]+");
				try {
					double angle = Math.toRadians(Double.parseDouble(vals[0]));
					double sin = Math.sin(angle);
					double cos = Math.cos(angle);

					fxOut = fxOut * cos - fyOut * sin;
					fyOut = fxOut * sin + fyOut * cos;
					cxOut = cxOut * cos - cyOut * sin;
					cyOut = cxOut * sin + cyOut * cos;
				} catch (NumberFormatException ignored) {
				}
			}
		}

		return new double[] { fxOut, fyOut, cxOut, cyOut };
	}
}