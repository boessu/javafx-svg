package ch.braincell.javafx.svg.loader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ch.braincell.javafx.svg.attribute.SVGLength;
import javafx.geometry.VPos;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;

/**
 * Collects the text runs of a single {@code <text>} element and positions them
 * once the element is complete.
 * <p>
 * SVG lets a {@code <text>} element mix character data with {@code <tspan>}
 * children, each of which may carry its own styling and position. JavaFX
 * {@link Text} is a leaf node, so every run has to become a separate node.
 * Their positions cannot be assigned while parsing, because a run that omits
 * {@code x}/{@code y} continues where the previous one ended, and that offset
 * is only known once the earlier run has text and a font.
 * </p>
 *
 * @author boessu
 * @since 1.0
 */
class SVGTextBuilder {

	/**
	 * @param node   the node carrying this run's characters
	 * @param x      absolute position, or {@code null} to continue the previous run
	 * @param y      absolute position, or {@code null} to keep the current baseline
	 * @param shift  baseline shift of this run alone; it does not move the pen
	 * @param anchor {@code text-anchor} in effect, or {@code null} for {@code start}
	 * @param textLength the {@code textLength} the run has to span, or {@code null}
	 */
	private record Run(Text node, Double x, Double y, double dx, double dy, double shift, String anchor,
			Double textLength) {
	}

	private final List<Run> runs = new ArrayList<>();
	private boolean active;
	private double originX;
	private double originY;
	private Double textLength;

	/**
	 * Starts collecting for a {@code <text>} element.
	 *
	 * @param attributes the attributes of the {@code <text>} element
	 */
	void beginText(Map<String, String> attributes) {
		runs.clear();
		active = true;
		textLength = toCoordinate(attributes.get("textLength"));
		Double x = toCoordinate(attributes.get("x"));
		Double y = toCoordinate(attributes.get("y"));
		originX = (x == null ? 0.0 : x) + toOffset(attributes.get("dx"));
		originY = (y == null ? 0.0 : y) + toOffset(attributes.get("dy"));
	}

	boolean inText() {
		return active;
	}

	/**
	 * Registers a run. Anonymous runs pass an empty position map and therefore
	 * always continue the previous one.
	 *
	 * @param node     the node carrying this run's characters
	 * @param position the {@code x}/{@code y}/{@code dx}/{@code dy} of the
	 *                 {@code <tspan>}, or an empty map for an anonymous run
	 * @param style    the styles in effect, including the inherited ones
	 */
	void addRun(Text node, Map<String, String> position, Map<String, String> style) {
		String baseline = styleValue(style, "dominant-baseline");
		if (baseline != null)
			node.setTextOrigin(toTextOrigin(baseline));
		runs.add(new Run(node, //
				toCoordinate(position.get("x"), node), //
				toCoordinate(position.get("y"), node), //
				toOffset(position.get("dx"), node), //
				toOffset(position.get("dy"), node), //
				toBaselineShift(styleValue(style, "baseline-shift"), node), //
				styleValue(style, "text-anchor"), //
				toCoordinate(position.get("textLength"))));
	}

	/**
	 * Reads a property that layout needs while parsing. A declaration inside
	 * {@code style} wins over the presentation attribute, as it does in CSS.
	 * {@link SVGStyleStack} only unpacks {@code style} for the inheritable
	 * properties of the enclosing scope, so a run's own declaration has to be read
	 * here.
	 */
	private static String styleValue(Map<String, String> style, String property) {
		String inline = style.get("style");
		if (inline != null)
			for (String part : inline.split(";")) {
				String[] declaration = part.split(":", 2);
				if (declaration.length == 2 && declaration[0].trim().equals(property))
					return declaration[1].trim();
			}
		return style.get(property);
	}

	private static VPos toTextOrigin(String baseline) {
		return switch (baseline.trim()) {
		case "middle", "central" -> VPos.CENTER;
		case "hanging", "text-before-edge" -> VPos.TOP;
		case "text-after-edge" -> VPos.BOTTOM;
		default -> VPos.BASELINE;
		};
	}

	/**
	 * SVG shifts the baseline upwards, JavaFX lets y grow downwards, hence the
	 * inverted signs.
	 */
	private static double toBaselineShift(String value, Text node) {
		if (value == null || value.isBlank())
			return 0.0;
		double fontSize = node.getFont().getSize();
		return switch (value.trim()) {
		// Both are font dependent in SVG; half an em is the usual approximation.
		case "super" -> -fontSize / 2;
		case "sub" -> fontSize / 2;
		case "baseline" -> 0.0;
		default -> toExplicitShift(value.trim(), fontSize);
		};
	}

	private static double toExplicitShift(String value, double fontSize) {
		if (value.endsWith("%")) {
			Double percent = SVGLength.toDouble.apply(value.substring(0, value.length() - 1));
			return percent == null ? 0.0 : -fontSize * percent / 100;
		}
		Double length = SVGLength.toDouble.apply(value);
		return length == null ? 0.0 : -length;
	}

	private static double toOffset(String value) {
		Double offset = toCoordinate(value);
		return offset == null ? 0.0 : offset;
	}

	private static double toOffset(String value, Text node) {
	    Double offset = toCoordinate(value, node);
	    return offset == null ? 0.0 : offset;
	}

	/**
	 * Reads a position that SVG allows to be a list, one value per glyph. Per-glyph
	 * placement is out of reach while a run is a single JavaFX node, so the first
	 * value positions the whole run. That keeps the run near where it belongs,
	 * whereas parsing the list as one number would drop it at the origin.
	 *
	 * @param value the attribute value, possibly {@code null}
	 * @return the first coordinate, or {@code null} if there is none
	 */
	private static Double toCoordinate(String value) {
		if (value == null || value.isBlank())
			return null;
		return SVGLength.toDouble.apply(value.trim().split("[\\s,]+")[0]);
	}

	/**
	 * Reads a position that SVG allows to be a list, one value per glyph. Per-glyph
	 * placement is out of reach while a run is a single JavaFX node, so the first
	 * value positions the whole run. That keeps the run near where it belongs,
	 * whereas parsing the list as one number would drop it at the origin.
	 *
	 * @param value the attribute value, possibly {@code null}
	 * @param node the node with the font to calculate "em"
	 * @return the first coordinate, or {@code null} if there is none
	 */
	private static Double toCoordinate(String value, Text node) {
	    if (value == null || value.isBlank())
	        return null;
	        
	    String token = value.trim().split("[\\s,]+")[0];
	    
	    // SVGLength extrahiert die nackte Zahl (z.B. 1.1 aus "1.1em")
	    Double parsedValue = SVGLength.toDouble.apply(token); 
	    
	    if (parsedValue != null && token.toLowerCase(java.util.Locale.ROOT).endsWith("em")) {
	        return parsedValue * node.getFont().getSize();
	    }
	    
	    return parsedValue;
	}

	/**
	 * Forgets a run again. Used for a {@code <tspan>} that turned out to hold
	 * nothing but other tspans, and therefore contributes no glyphs itself. Its
	 * position is not lost with it: it moves to the run that follows, which is
	 * where the content of the tspan actually starts.
	 *
	 * @param node the node to drop
	 */
	void removeRun(Text node) {
		int index = -1;
		for (int i = 0; i < runs.size(); i++)
			if (runs.get(i).node() == node)
				index = i;
		if (index < 0)
			return;
		Run dropped = runs.remove(index);
		if (index < runs.size())
			runs.set(index, adopt(runs.get(index), dropped));
	}

	/**
	 * Merges the position of a dissolved run into its successor. An absolute
	 * coordinate of the successor is the more specific one and wins, while the
	 * relative offsets of the two add up.
	 */
	private static Run adopt(Run next, Run dropped) {
		return new Run(next.node(), //
				next.x() == null ? dropped.x() : next.x(), //
				next.y() == null ? dropped.y() : next.y(), //
				next.dx() + dropped.dx(), //
				next.dy() + dropped.dy(), //
				next.shift(), next.anchor(), next.textLength());
	}

	/**
	 * Normalises the collected character data and lays the runs out, then resets
	 * for the next {@code <text>} element.
	 */
	void endText() {
		trimOuterWhitespace();
		applyTextLevelLength();
		double[] scales = new double[runs.size()];
		double cursorX = originX;
		double cursorY = originY;
		int chunkStart = 0;
		double chunkStartX = originX;
		for (int i = 0; i < runs.size(); i++) {
			Run run = runs.get(i);
			double penBeforeRun = cursorX;
			boolean startsNewChunk = i > 0 && (run.x() != null || run.y() != null);
			if (run.x() != null)
				cursorX = run.x();
			if (run.y() != null)
				cursorY = run.y();
			cursorX += run.dx();
			cursorY += run.dy();
			if (startsNewChunk) {
				anchorChunk(chunkStart, i, chunkStartX, penBeforeRun);
				chunkStart = i;
				chunkStartX = cursorX;
			}
			run.node().setX(cursorX);
			run.node().setY(cursorY + run.shift());
			// The advance is only correct once the text and the font are in place.
			double width = run.node().getLayoutBounds().getWidth();
			scales[i] = 1.0;
			if (run.textLength() != null && run.textLength() > 0 && width > 0) {
				scales[i] = run.textLength() / width;
				width = run.textLength();
			}
			cursorX += width;
		}
		anchorChunk(chunkStart, runs.size(), chunkStartX, cursorX);
		// Stretched only now, as the pivot has to be the final position of the run.
		for (int i = 0; i < runs.size(); i++) {
			Text node = runs.get(i).node();
			if (scales[i] != 1.0)
				node.getTransforms().add(new Scale(scales[i], 1.0, node.getX(), node.getY()));
		}
		runs.clear();
		active = false;
	}

	/**
	 * A {@code textLength} on the {@code <text>} element spans all of its runs, so
	 * every run that has no length of its own is stretched by the same factor.
	 * JavaFX cannot widen the gaps between glyphs, so the glyphs are stretched too.
	 */
	private void applyTextLevelLength() {
		if (textLength == null || textLength <= 0)
			return;
		double total = 0.0;
		for (Run run : runs)
			total += run.node().getLayoutBounds().getWidth();
		if (total <= 0)
			return;
		double factor = textLength / total;
		for (int i = 0; i < runs.size(); i++) {
			Run run = runs.get(i);
			if (run.textLength() == null)
				runs.set(i, new Run(run.node(), run.x(), run.y(), run.dx(), run.dy(), run.shift(), run.anchor(),
						run.node().getLayoutBounds().getWidth() * factor));
		}
	}

	/**
	 * Moves one text chunk so that the position it was laid out from becomes the
	 * anchor rather than the left edge. A chunk runs until the next run positions
	 * itself absolutely, and takes its anchor from the run that starts it.
	 */
	private void anchorChunk(int from, int to, double startX, double endX) {
		if (from >= to)
			return;
		String anchor = runs.get(from).anchor();
		if (anchor == null)
			return;
		double shift = switch (anchor.trim()) {
		case "middle" -> -(endX - startX) / 2;
		case "end" -> -(endX - startX);
		default -> 0.0;
		};
		if (shift == 0.0)
			return;
		for (int i = from; i < to; i++) {
			Text node = runs.get(i).node();
			node.setX(node.getX() + shift);
		}
	}

	/**
	 * Drops the whitespace that only exists because the source was indented. The
	 * whitespace *between* runs is significant and has already been collapsed to a
	 * single space by the loader.
	 */
	private void trimOuterWhitespace() {
		if (runs.isEmpty())
			return;
		Text first = runs.get(0).node();
		first.setText(stripLeading(first.getText()));
		Text last = runs.get(runs.size() - 1).node();
		last.setText(stripTrailing(last.getText()));
	}

	private static String stripLeading(String text) {
		return text == null ? null : text.replaceAll("^\\s+", "");
	}

	private static String stripTrailing(String text) {
		return text == null ? null : text.replaceAll("\\s+$", "");
	}

	void clear() {
		runs.clear();
		textLength = null;
		active = false;
	}
}
