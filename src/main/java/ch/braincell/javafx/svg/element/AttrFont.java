package ch.braincell.javafx.svg.element;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import ch.braincell.javafx.svg.attribute.SVGLength;
import ch.braincell.javafx.svg.attribute.SVGObject;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/**
 * Helper class to transform the font specific attributes of an element into a
 * JavaFX Font instance.
 * 
 * @author boessu
 * @since 1.0
 */
public class AttrFont extends SVGElement<Font> {
	private static final double DEFAULT_SIZE = 12.0;
	private static final double ROOT_SIZE = 16.0;

	protected final static SVGObject<String> fontFamily = new SVGObject<>("font-family", AttrFont::toFamily);
	protected final static SVGObject<FontWeight> fontWeight = new SVGObject<>("font-weight", AttrFont::toFontWeight);
	protected final static SVGObject<FontPosture> fontStyle = new SVGObject<>("font-style",
			AttrFont::toFontPosture);
	protected final static SVGObject<Double> fontSize = new SVGObject<>("font-size", v -> resolveSize(v, null));

	private static Set<String> installedFamilies;

	protected AttrFont() {
		super("fontattributes");
	}

	/**
	 * Converts a {@code font-size} to pixels. Relative values ({@code em},
	 * {@code ex}, {@code %}, {@code larger}, {@code smaller}) are resolved against
	 * the size of the parent, absolute keywords and lengths stand for themselves.
	 *
	 * @param value      the {@code font-size} value
	 * @param parentSize the already resolved parent size, or {@code null} if unknown
	 * @return the size in pixels, or {@code null} if the value is not a size
	 */
	public static Double resolveSize(String value, String parentSize) {
		if (value == null || value.isBlank())
			return null;
		Double parent = parentSize == null ? null : SVGLength.toDouble.apply(parentSize);
		double base = parent == null ? DEFAULT_SIZE : parent;
		String v = value.trim().toLowerCase(Locale.ROOT);
		switch (v) {
		case "xx-small": return 9.0;
		case "x-small": return 10.0;
		case "small": return 13.0;
		case "medium": return ROOT_SIZE;
		case "large": return 18.0;
		case "x-large": return 24.0;
		case "xx-large": return 32.0;
		case "larger": return base * 1.2;
		case "smaller": return base / 1.2;
		default:
		}
		if (v.endsWith("%"))
			return scaled(v.substring(0, v.length() - 1), base / 100);
		if (v.endsWith("rem"))
			return scaled(v.substring(0, v.length() - 3), ROOT_SIZE);
		if (v.endsWith("em"))
			return scaled(v.substring(0, v.length() - 2), base);
		if (v.endsWith("ex"))
			return scaled(v.substring(0, v.length() - 2), base / 2);
		return SVGLength.toDouble.apply(v);
	}

	private static Double scaled(String number, double factor) {
		Double n = SVGLength.toDouble.apply(number);
		return n == null ? null : n * factor;
	}

	/** Accepts CSS keywords as well as the numeric weights 100-900. */
	private static FontWeight toFontWeight(String value) {
		String v = value.trim().toLowerCase(Locale.ROOT);
		switch (v) {
		case "bold": return FontWeight.BOLD;
		case "bolder": return FontWeight.EXTRA_BOLD; // approximation, ignores the parent weight
		case "lighter": return FontWeight.LIGHT; // approximation, ignores the parent weight
		default:
		}
		FontWeight byName = FontWeight.findByName(v);
		if (byName != null)
			return byName;
		try {
			return FontWeight.findByWeight((int) Double.parseDouble(v));
		} catch (NumberFormatException e) {
			return null; // create() falls back to NORMAL
		}
	}

	private static FontPosture toFontPosture(String value) {
		String v = value.trim().toLowerCase(Locale.ROOT);
		return v.equals("oblique") ? FontPosture.ITALIC : FontPosture.findByName(v);
	}

	/**
	 * Picks the first usable entry of a {@code font-family} list. Generic families
	 * are mapped to their JavaFX counterparts, other names must be installed.
	 */
	private static String toFamily(String value) {
		String first = null;
		for (String entry : value.split(",")) {
			String name = entry.trim().replaceAll("^['\"]|['\"]$", "").trim();
			if (name.isEmpty())
				continue;
			String generic = switch (name.toLowerCase(Locale.ROOT)) {
			case "sans-serif", "cursive", "fantasy", "system-ui" -> "System";
			case "serif" -> "Serif";
			case "monospace" -> "Monospaced";
			default -> null;
			};
			if (generic != null)
				return generic;
			if (first == null)
				first = name;
			if (isInstalled(name))
				return name;
		}
		return first;
	}

	private static synchronized boolean isInstalled(String family) {
		if (installedFamilies == null) {
			installedFamilies = new HashSet<>();
			for (String f : Font.getFamilies())
				installedFamilies.add(f.toLowerCase(Locale.ROOT));
		}
		return installedFamilies.contains(family.toLowerCase(Locale.ROOT));
	}

	@Override
	protected Font create(Map<String, String> attributes) {
		return Font.font(//
				fontFamily.get(attributes), //
				fontWeight.get(attributes, FontWeight.NORMAL), //
				fontStyle.get(attributes, FontPosture.REGULAR), //
				fontSize.get(attributes, DEFAULT_SIZE));
	}

	@Override
	public void end(Font element, String text) {
		// do nothing.
	}

	@Override
	public Class<Font> getType() {
		return Font.class;
	}
}
