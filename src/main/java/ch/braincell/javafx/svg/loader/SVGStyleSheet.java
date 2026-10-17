package ch.braincell.javafx.svg.loader;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Collects the rules declared by the {@code <style>} elements of a document and applies
 * them to the attributes of the elements they match.
 * 
 * <p>
 * Declarations are merged into the attribute map as if they had been written as
 * presentation attributes, overwriting any attribute of the same name. That reproduces the
 * SVG cascade, in which a CSS rule outranks a presentation attribute while the inline
 * {@code style} attribute still outranks the rule.
 * 
 * <p>
 * Only simple selectors are understood: an optional type or {@code *}, followed by any
 * number of class and id selectors. Combinators, attribute selectors, pseudo classes and
 * at-rules such as {@code @media} are ignored.
 * 
 * @since 1.0
 */
class SVGStyleSheet {

	private static final Logger LOGGER = Logger.getLogger(SVGStyleSheet.class.getName());

	private static final Pattern COMMENT = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);

	/** A type selector followed by any number of class and id selectors. */
	private static final Pattern SELECTOR = Pattern.compile("(\\*|[a-zA-Z][\\w-]*)?((?:[.#][\\w-]+)*)");

	private static final Pattern CLASS_OR_ID = Pattern.compile("([.#])([\\w-]+)");

	private final List<Rule> rules = new ArrayList<>();

	private record Rule(int specificity, int order, String type, Set<String> classes, Set<String> ids,
			Map<String, String> declarations) {
	}

	/**
	 * Adds the rules of one {@code <style>} element.
	 * 
	 * @param css The content of the element, may be {@code null}
	 */
	void parse(String css) {
		if (css == null || css.isBlank()) {
			return;
		}
		for (String block : COMMENT.matcher(css).replaceAll("").split("\\}")) {
			int brace = block.indexOf('{');
			if (brace < 0) {
				continue;
			}
			Map<String, String> declarations = parseDeclarations(block.substring(brace + 1));
			if (declarations.isEmpty()) {
				continue;
			}
			for (String selector : block.substring(0, brace).split(",")) {
				addRule(selector.trim(), declarations);
			}
		}
	}

	private static Map<String, String> parseDeclarations(String body) {
		Map<String, String> declarations = new LinkedHashMap<>();
		for (String declaration : body.split(";")) {
			int colon = declaration.indexOf(':');
			if (colon < 0) {
				continue;
			}
			String property = declaration.substring(0, colon).trim();
			String value = declaration.substring(colon + 1).trim();
			if (!property.isEmpty() && !value.isEmpty()) {
				declarations.put(property, value);
			}
		}
		return declarations;
	}

	private void addRule(String selector, Map<String, String> declarations) {
		Matcher matcher = SELECTOR.matcher(selector);
		if (selector.isEmpty() || !matcher.matches()) {
			LOGGER.fine("Unsupported CSS selector ignored: " + selector);
			return;
		}
		Set<String> classes = new HashSet<>();
		Set<String> ids = new HashSet<>();
		Matcher parts = CLASS_OR_ID.matcher(matcher.group(2));
		while (parts.find()) {
			(parts.group(1).equals(".") ? classes : ids).add(parts.group(2));
		}
		String type = matcher.group(1);
		int specificity = ids.size() * 100 + classes.size() * 10
				+ (type != null && !type.equals("*") ? 1 : 0);
		rules.add(new Rule(specificity, rules.size(), type, classes, ids, declarations));
	}

	/**
	 * Merges the declarations of every matching rule into the attributes of an element.
	 * 
	 * @param qName The name of the element
	 * @param attributes The attributes of the element, modified in place
	 */
	void apply(String qName, Map<String, String> attributes) {
		if (!rules.isEmpty()) {
			String id = attributes.get("id");
			Set<String> classes = new HashSet<>();
			String classAttribute = attributes.get("class");
			if (classAttribute != null) {
				for (String name : classAttribute.trim().split("\\s+")) {
					classes.add(name);
				}
			}
			rules.stream() //
					.filter(rule -> matches(rule, qName, id, classes)) //
					// Weaker rules first, so the strongest one is the last to overwrite.
					.sorted(Comparator.comparingInt(Rule::specificity).thenComparingInt(Rule::order)) //
					.forEach(rule -> attributes.putAll(rule.declarations()));
		}

		String inlineFilter = inlineFilter(attributes.get("style"));
		if (inlineFilter != null) {
			attributes.put("filter", inlineFilter);
		}

		String inlineDisplay = inlineDisplay(attributes.get("style"));
		if (inlineDisplay != null) {
			attributes.put("display", inlineDisplay);
		}
	}

	private static String inlineFilter(String style) {
		if (style == null || style.isBlank()) {
			return null;
		}
		String filter = null;
		for (String declaration : style.split(";")) {
			int colon = declaration.indexOf(':');
			if (colon >= 0 && declaration.substring(0, colon).trim().equals("filter")) {
				filter = declaration.substring(colon + 1).trim();
			}
		}
		return filter != null && filter.startsWith("url(#") && filter.endsWith(")") ? filter : null;
	}

	private static String inlineDisplay(String style) {
		if (style == null || style.isBlank()) {
			return null;
		}
		String display = null;
		for (String declaration : style.split(";")) {
			int colon = declaration.indexOf(':');
			if (colon >= 0 && declaration.substring(0, colon).trim().equals("display")) {
				display = declaration.substring(colon + 1).trim();
			}
		}
		return display == null || display.isEmpty() ? null : display;
	}

	private static boolean matches(Rule rule, String qName, String id, Set<String> classes) {
		if (rule.type() != null && !rule.type().equals("*") && !rule.type().equals(qName)) {
			return false;
		}
		// An element carries at most one id, so a compound of two never matches.
		if (!rule.ids().stream().allMatch(ruleId -> ruleId.equals(id))) {
			return false;
		}
		return classes.containsAll(rule.classes());
	}

	/**
	 * Drops all rules. Rules are scoped to a single document.
	 */
	void clear() {
		rules.clear();
	}
}
