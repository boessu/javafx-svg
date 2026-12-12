package ch.braincell.javafx.svg.loader;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.braincell.javafx.svg.element.AttrFont;
/**
 * A stack-based manager for handling SVG style inheritance during the parsing
 * process. This class maintains a stack of style attribute maps to properly
 * handle the inheritance of SVG styles from parent elements to child elements.
 * 
 * SVG elements can inherit certain style properties from their parent elements,
 * and this class implements that inheritance behavior. The stack-based approach
 * allows for proper handling of nested elements and ensures that child elements
 * receive the correct inherited styles while also allowing for local overrides.
 * 
 * The implementation focuses on the set of SVG attributes that are inheritable
 * according to the SVG specification, including fill properties, stroke
 * properties, font properties, text alignment properties, and visibility
 * settings.
 * 
 * @author boessu
 * @since 1.0
 */
class SVGStyleStack {
	/**
	 * The internal stack that maintains the style attribute maps for each level of
	 * nesting. Each entry represents the accumulated styles at a particular level
	 * in the SVG hierarchy.
	 */
	private final Deque<Map<String, String>> styleStack;
	/**
	 * A list of SVG attributes that are inheritable from parent elements to child
	 * elements. These properties follow the SVG specification for inheritance
	 * behavior.
	 */
	private static final List<String> inheritableStyles = List.of(//
			"color", // the target of the currentColor keyword
			"fill", //
			"fill-opacity", //
			"fill-rule", //
			"stroke", //
			"stroke-opacity", //
			"stroke-width", //
			"stroke-linecap", //
			"stroke-linejoin", //
			"stroke-dasharray", //
			"stroke-dashoffset", //
			"font-family", //
			"font-size", //
			"font-weight", //
			"font-style", //
			"text-anchor", //
			"dominant-baseline", //
			"text-decoration", // propagates from <text> to its runs
			"visibility");

	private static final Map<String, String> initialValues = Map.ofEntries(//
			Map.entry("color", "black"),
			Map.entry("fill", "black"),
			Map.entry("fill-opacity", "1"),
			Map.entry("fill-rule", "nonzero"),
			Map.entry("stroke", "none"),
			Map.entry("stroke-opacity", "1"),
			Map.entry("stroke-width", "1"),
			Map.entry("stroke-linecap", "butt"),
			Map.entry("stroke-linejoin", "miter"),
			Map.entry("stroke-dasharray", "none"),
			Map.entry("stroke-dashoffset", "0"),
			Map.entry("font-weight", "normal"),
			Map.entry("font-style", "normal"),
			Map.entry("text-anchor", "start"),
			Map.entry("dominant-baseline", "auto"),
			Map.entry("visibility", "visible"));

	/**
	 * Constructs a new SVGStyleStack with an initial empty style map. The initial
	 * state contains only the default empty style map to start the inheritance
	 * chain.
	 */
	public SVGStyleStack() {
		styleStack = new ArrayDeque<>();
		styleStack.push(new HashMap<>()); // Initialize with empty map to prevent NPE on peek()
	}

	/**
	 * Pushes a new style map onto the stack, inheriting styles from the parent
	 * level and incorporating any new attributes provided.
	 * 
	 * This method implements SVG's style inheritance behavior by:
	 * <ol>
	 * <li>Copying the current top of stack (parent styles)</li>
	 * <li>Adding/overriding with the provided element attributes</li>
	 * <li>Pushing the resulting combined map onto the stack</li>
	 * </ol>
	 * 
	 * @param elementAttrs A map of SVG attributes for the current element
	 */
	public void pushAttributes(Map<String, String> elementAttrs) {
		Map<String, String> target = new HashMap<>(styleStack.peek());
		// Check attributes for inheritance
		for (String key : inheritableStyles) {
			if (elementAttrs.containsKey(key)) {
				applyValue(target, key, elementAttrs.get(key));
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
						applyValue(target, k, kv[1].trim());
					}
				}
			}
		}
		styleStack.push(target);
	}

	private static void applyValue(Map<String, String> target, String key, String value) {
		if ("initial".equalsIgnoreCase(value)) {
			target.put(key, initialValues.get(key));
		} else if ("unset".equalsIgnoreCase(value)) {
			if (!target.containsKey(key)) {
				target.put(key, initialValues.get(key));
			}
		} else if (!"inherit".equalsIgnoreCase(value)) {
			if ("font-size".equals(key)) {
				// em, % and friends are relative to the parent, which is only known here.
				Double size = AttrFont.resolveSize(value, target.get(key));
				if (size == null)
					return;
				value = size.toString();
			}
			target.put(key, value);
		}
	}

	/**
	 * Merges the current style attributes with the provided attributes map. This
	 * method copies all non-null values from the current style context into the
	 * target attributes map, but only for keys that are not already present. This
	 * is used to preserve local attribute values while maintaining inherited
	 * styles.
	 * 
	 * @param attributes The target map where merged attributes will be stored
	 */
	public void mergeAttributes(Map<String, String> attributes) {
		Map<String, String> source = new HashMap<>(styleStack.peek());
		source.forEach((key, value) -> {
			String existing = attributes.get(key);
			if (existing == null) {
				attributes.put(key, value);
			} else if ("initial".equalsIgnoreCase(existing)) {
				attributes.put(key, initialValues.get(key));
			} else if ("unset".equalsIgnoreCase(existing) || "inherit".equalsIgnoreCase(existing)) {
				attributes.put(key, value);
			}
		});
		for (Map.Entry<String, String> entry : initialValues.entrySet()) {
			String existing = attributes.get(entry.getKey());
			if ("initial".equalsIgnoreCase(existing) || "unset".equalsIgnoreCase(existing)) {
				attributes.put(entry.getKey(), entry.getValue());
			}
		}
		String style = attributes.get("style");
		if (style != null && !style.isBlank()) {
			for (String declaration : style.split(";")) {
				String[] keyValue = declaration.split(":", 2);
				if (keyValue.length != 2 || !"visibility".equals(keyValue[0].trim())) {
					continue;
				}
				String value = keyValue[1].trim();
				if ("inherit".equalsIgnoreCase(value) || "unset".equalsIgnoreCase(value)) {
					attributes.put("visibility", source.getOrDefault("visibility", "visible"));
				} else if ("initial".equalsIgnoreCase(value)) {
					attributes.put("visibility", "visible");
				} else {
					attributes.put("visibility", value);
				}
			}
		}
		// An own relative font-size refers to the size inherited from the parent.
		String ownSize = attributes.get("font-size");
		if (ownSize != null) {
			Double size = AttrFont.resolveSize(ownSize, source.get("font-size"));
			if (size != null)
				attributes.put("font-size", size.toString());
		}
	}

	/**
	 * Removes the top entry from the style stack, effectively ending the scope of
	 * styles for the current element and returning to the parent's style context.
	 */
	public Map<String, String> popAttributes() {
		return styleStack.pop();
	}

	/**
	 * Clears all style information from the stack and resets to the initial empty
	 * state. This method should be called during initialization or cleanup to
	 * ensure a clean starting point for SVG parsing or at the end of document
	 * processing.
	 */
	public void clear() {
		styleStack.clear();
		styleStack.push(new HashMap<>());
	}
}
