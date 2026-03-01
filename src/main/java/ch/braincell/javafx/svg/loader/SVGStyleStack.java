package ch.braincell.javafx.svg.loader;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SVGStyleStack {
	// Inheritance of styles
	private final Deque<Map<String, String>> styleStack;
	// list of tags which will be inheritated
	private static final List<String> inheritableStyles = List.of(//
			"fill", //
			"fill-opacity", //
			"fill-rule", //
			"stroke", //
			"stroke-opacity", //
			"stroke-width", //
			"stroke-linecap", //
			"stroke-linejoin", //
			"stroke-dasharray", //
			"font-family", //
			"font-size", //
			"font-weight", //
			"font-style", //
			"text-anchor", //
			"dominant-baseline", //
			"visibility");

	public SVGStyleStack() {
		styleStack = new ArrayDeque<>();
	}

	/**
	 * Helper method to copy parent styles into child nodes. SVG does inherit the
	 * styles of parents to childs, JavaFX does not.
	 * 
	 * @param elementAttrs Attributes to search for
	 * @param target
	 */
	public void pushAttributes(Map<String, String> elementAttrs) {
		Map<String, String> target = new HashMap<>(styleStack.peek());
		// Check attributes for inheritance
		for (String key : inheritableStyles) {
			if (elementAttrs.containsKey(key)) {
				target.put(key, elementAttrs.get(key));
			}
		}

		// Check Style-Attribut for tags (if it is there)
		String style = elementAttrs.get("style");
		if (style != null && !style.isBlank()) {
			for (String part : style.split(";")) {
				String[] kv = part.split(":", 2);
				if (kv.length == 2) {
					String k = kv[0].trim();
					if (inheritableStyles.contains(k)) {
						target.put(k, kv[1].trim());
					}
				}
			}
		}
		styleStack.push(target);
	}

	public void mergeAttributes(Map<String, String> attributes) {
		Map<String, String> source = new HashMap<>(styleStack.peek());
		source.forEach(attributes::putIfAbsent);
	}

	public Map<String, String> popAttributes() {
		return styleStack.pop();
	}

	public void clear() {
		styleStack.clear();
		styleStack.push(new HashMap<>());
	}
}
