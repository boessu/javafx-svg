package ch.braincell.javafx.svg.filter;

import java.util.Locale;

import javafx.scene.effect.BlendMode;

/**
 * A utility class responsible for parsing SVG filter attributes and mapping
 * them to JavaFX-compatible values and enumerations. This class handles the
 * conversion of blend modes, composite operators, and color matrix values.
 * 
 * @author boessu
 * @since 1.0
 */
class SVGAttributeParser {

	/**
	 * Maps an SVG 'mode' attribute (from feBlend) to a JavaFX BlendMode.
	 * 
	 * @param mode The SVG blend mode string (e.g., "multiply", "screen").
	 * @return The corresponding JavaFX BlendMode, defaulting to SRC_OVER (normal).
	 */
	static BlendMode mapBlendMode(String mode) {
		if (mode == null)
			return BlendMode.SRC_OVER; // SVG Default

		return switch (mode.toLowerCase(Locale.ROOT)) {
		case "multiply" -> BlendMode.MULTIPLY;
		case "screen" -> BlendMode.SCREEN;
		case "overlay" -> BlendMode.OVERLAY;
		case "darken" -> BlendMode.DARKEN;
		case "lighten" -> BlendMode.LIGHTEN;
		case "color-dodge" -> BlendMode.COLOR_DODGE;
		case "color-burn" -> BlendMode.COLOR_BURN;
		case "hard-light" -> BlendMode.HARD_LIGHT;
		case "soft-light" -> BlendMode.SOFT_LIGHT;
		case "difference" -> BlendMode.DIFFERENCE;
		case "exclusion" -> BlendMode.EXCLUSION;
		// Fallback for "normal" or unknown modes
		default -> BlendMode.SRC_OVER;
		};
	}

	/**
	 * Maps an SVG 'operator' attribute (from feComposite) to a JavaFX BlendMode.
	 * Note: JavaFX does not support all SVG Porter-Duff operators natively (e.g.,
	 * 'out'); in such cases, a visually similar fallback is used.
	 * 
	 * @param operator The SVG composite operator (e.g., "in", "xor").
	 * @return The best-matching JavaFX BlendMode.
	 */
	static BlendMode mapCompositeOperator(String operator) {
		return switch (operator) {
		case "in", "atop" -> BlendMode.SRC_ATOP;
		// JavaFX lacks a native 'Out' operator; falling back to SRC_OVER
		case "out" -> BlendMode.SRC_OVER;
		case "xor" -> BlendMode.EXCLUSION;
		case "lighten" -> BlendMode.LIGHTEN;
		case "darken" -> BlendMode.DARKEN;
		default -> BlendMode.SRC_OVER;
		};
	}

	/**
	 * Parses the 'values' string of an feColorMatrix into a float array. Expected
	 * format is a space or comma-separated list of 20 numerical values representing
	 * a 4x5 matrix.
	 * 
	 * @param values The raw attribute string from the SVG XML.
	 * @return A float array containing exactly 20 values. If input is invalid,
	 *         returns an identity matrix.
	 */
	static float[] parseMatrixValues(String values) {
		if (values == null || values.isBlank()) {
			// Default: Identity matrix (no color change)
			return new float[] { 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0 };
		}
		// Split string by whitespace, commas, or line breaks
		String[] parts = values.trim().split("[\\s,]+");
		float[] matrix = new float[20];
		for (int i = 0; i < Math.min(20, parts.length); i++) {
			try {
				matrix[i] = Float.parseFloat(parts[i]);
			} catch (NumberFormatException e) {
				// Fallback to 0 if an individual value is unparseable
				matrix[i] = 0;
			}
		}
		return matrix;
	}
}
