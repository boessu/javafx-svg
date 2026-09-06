package ch.braincell.javafx.svg.element;

import java.util.Map;
import java.util.logging.Logger;

import ch.braincell.javafx.svg.attribute.SVGLength;
import javafx.scene.Group;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

/**
 * Represents the root SVG element, handling viewBox coordinate transformation,
 * width/height attributes, and viewport establishment.
 * 
 * The SVG element establishes the viewport and coordinate system for all child elements.
 * It parses viewBox to define the logical coordinate space and applies scaling
 * and translation transformations to map viewBox coordinates to viewport coordinates.
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGsvg extends SVGNode<Group> {
	
	private static final Logger LOGGER = Logger.getLogger(SVGsvg.class.getName());
	
	public SVGsvg() {
		super("svg");
	}

	@Override
	protected Group create(Map<String, String> attributes) {
		Group group = new Group();

		// Parse viewBox attribute: "x y width height"
		String viewBoxStr = attributes.get("viewBox");
		// A percentage sizes the viewport against a containing block this parser does
		// not know, so it counts as unspecified rather than as an absolute length.
		String widthAttr = attributes.get("width");
		String heightAttr = attributes.get("height");
		Double width = SVGLength.isPercentage(widthAttr) ? null : SVGLength.toDouble.apply(widthAttr);
		Double height = SVGLength.isPercentage(heightAttr) ? null : SVGLength.toDouble.apply(heightAttr);
		double viewportX = x.get(attributes, 0.0);
		double viewportY = y.get(attributes, 0.0);

		if (viewBoxStr != null && !viewBoxStr.isBlank()) {
			try {
				String[] parts = viewBoxStr.trim().split("[\\s,]+");
				if (parts.length >= 4) {
					double viewBoxX = Double.parseDouble(parts[0]);
					double viewBoxY = Double.parseDouble(parts[1]);
					double viewBoxWidth = Double.parseDouble(parts[2]);
					double viewBoxHeight = Double.parseDouble(parts[3]);

					// If width/height not specified, use viewBox dimensions
					if (width == null) width = viewBoxWidth;
					if (height == null) height = viewBoxHeight;

					// Calculate scale factors
					double scaleX = width / viewBoxWidth;
					double scaleY = height / viewBoxHeight;

					String aspect = attributes.getOrDefault("preserveAspectRatio", "xMidYMid meet").trim();
					// "defer" is only meaningful on <image> and is ignored here.
					if (aspect.startsWith("defer ")) aspect = aspect.substring(6).trim();
					boolean uniform = !aspect.startsWith("none");
					if (uniform) {
						double scale = aspect.endsWith("slice") ? Math.max(scaleX, scaleY)
								: Math.min(scaleX, scaleY);
						scaleX = scale;
						scaleY = scale;
					}

					// Apply translation to move viewBox origin to viewport origin
					double translateX = -viewBoxX * scaleX;
					double translateY = -viewBoxY * scaleY;

					if (uniform) {
						// Distribute the slack left by uniform scaling according to the alignment.
						translateX += align(aspect, "xMin", "xMax", width - viewBoxWidth * scaleX);
						translateY += align(aspect, "YMin", "YMax", height - viewBoxHeight * scaleY);
					}

					// Apply transforms to root group
					// Order: translate first, then scale
					group.getTransforms().add(new Translate(translateX, translateY));
					group.getTransforms().add(new Scale(scaleX, scaleY));

					LOGGER.fine("Applied viewBox transformation: viewBox=" + viewBoxStr 
						+ ", scale=(" + scaleX + "," + scaleY + "), translate=(" + translateX + "," + translateY + ")");

					if (viewBoxWidth > 0 && viewBoxHeight > 0) {
						// In user space, because JavaFX applies a clip before the node's own transforms.
						group.setClip(new Rectangle(-translateX / scaleX, -translateY / scaleY,
								width / scaleX, height / scaleY));
					}
				}
			} catch (NumberFormatException e) {
				LOGGER.warning("Invalid viewBox attribute: " + viewBoxStr);
			}
		} else if (width != null || height != null) {
			// Without a viewBox there is no scaling, so the viewport bounds are the clip.
			group.setClip(new Rectangle(width == null ? 0 : width, height == null ? 0 : height));
			LOGGER.fine("SVG element has width=" + width + " height=" + height + " but no viewBox");
		}

		if (viewportX != 0.0 || viewportY != 0.0) {
			// Index 0, so the offset is applied last: it positions the viewport in the
			// parent's coordinate system, outside the viewBox mapping.
			group.getTransforms().add(0, new Translate(viewportX, viewportY));
		}

		return group;
	}

	/**
	 * Distributes the space an axis has left over after uniform scaling. Unknown alignments
	 * fall back to the {@code Mid} default demanded by the specification.
	 * 
	 * @param aspect The preserveAspectRatio value
	 * @param min The token aligning this axis to the low edge, {@code xMin} or {@code YMin}
	 * @param max The token aligning this axis to the high edge, {@code xMax} or {@code YMax}
	 * @param slack The unused viewport extent along this axis, may be negative for {@code slice}
	 * @return The offset to add to the translation of this axis
	 */
	private static double align(String aspect, String min, String max, double slack) {
		if (aspect.contains(min)) return 0.0;
		if (aspect.contains(max)) return slack;
		return slack / 2.0;
	}

	@Override
	public Class<Group> getType() {
		return Group.class;
	}

}
