package ch.braincell.javafx.svg.filter;

import java.util.HashMap;
import java.util.Map;

import ch.braincell.javafx.svg.attribute.SVGString;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.effect.Blend;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.ColorInput;
import javafx.scene.effect.DisplacementMap;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Lighting;
import javafx.scene.paint.Color;

/**
 * Manages the lifecycle of SVG filter parsing and provides mapped JavaFX
 * Effects. This class acts as a registry for parsed filters and ensures that
 * effects are correctly adapted to the target JavaFX Nodes.
 * 
 * @author boessu
 * @since 1.0
 */
public class EffectHandler {
	public record FilterOffset(double x, double y) {
	}
	/** Stores completed Effect prototypes mapped by their SVG 'id'. */
	private final Map<String, Effect> effectMap = new HashMap<>();
	/** The builder currently processing a <filter> element and its primitives. */
	private SVGFilterBuilder currentFilter = null;
	private String currentFilterId;
	private final Map<String, FilterOffset> filterOffsets = new HashMap<>();

	private final static SVGString id = new SVGString("id");
	
	/**
	 * Called when a new XML element starts during parsing.
	 * 
	 * @param qName      The XML tag name (e.g., "filter" or "feGaussianBlur").
	 * @param attributes The attributes associated with the element.
	 * @return true if the element was handled as part of a filter definition.
	 */
	public boolean start(String qName, Map<String, String> attributes) {
		if (qName.equals("filter")) {
			// Start a new filter definition block
			currentFilterId = id.get(attributes);
			currentFilter = new SVGFilterBuilder(currentFilterId);
			return true;
		} else if (currentFilter != null && qName.startsWith("fe")) {
			// Forward SVG filter primitives to the active builder
			if (qName.equals("feOffset")) {
				double offsetX = parseDouble(attributes.get("dx"));
				double offsetY = parseDouble(attributes.get("dy"));
				filterOffsets.put(currentFilterId, new FilterOffset(offsetX, offsetY));
			}
			currentFilter.addPrimitive(qName, attributes);
			return true;
		}
		return false;
	}

	/**
	 * Called when an XML element ends during parsing.
	 * 
	 * @param qName The XML tag name.
	 * @return true if the element belonged to a filter definition.
	 */
	public boolean end(String qName) {
		if (qName.equals("filter") && currentFilter != null) {
			// Finalize the filter and store it in the registry
			effectMap.put(currentFilter.getId(), currentFilter.build());
			currentFilter = null;
			currentFilterId = null;
			return true;
		}
		return qName.startsWith("fe");
	}

	private double parseDouble(String value) {
		if (value == null || value.isBlank())
			return 0.0;
		try {
			return Double.parseDouble(value.trim());
		} catch (NumberFormatException ex) {
			return 0.0;
		}
	}

	public FilterOffset getOffset(String id) {
		if (id == null)
			return null;
		String cleanId = id.replaceAll("^url\\(#|\\)$", "").trim();
		return filterOffsets.get(cleanId);
	}

	/**
	 * Retrieves a specialized instance of an effect for a specific Node. Filters
	 * are cloned from prototypes to ensure that state changes (like bounds
	 * adjustments) do not affect other nodes using the same filter ID.
	 * 
	 * @param id   The filter ID, potentially wrapped in 'url(#id)'.
	 * @param node The target Node the effect will be applied to.
	 * @return A tailored JavaFX Effect instance, or null if not found.
	 */
	public Effect getEffect(String id, Node node) {
		if (id == null || id.isEmpty())
			return null;

		// Clean SVG url syntax: url(#myFilter) -> myFilter
		String cleanId = id.replaceAll("^url\\(#|\\)$", "").trim();
		Effect prototype = effectMap.get(cleanId);

		if (prototype == null) {
			return effectMap.containsKey(cleanId) ? null : transparentEffect(node);
		}

		// CRITICAL: Clone the effect chain so each Node has its own unique instance.
		// This prevents property changes on one node from affecting another.
		Effect instance = EffectUtils.clone(prototype);

		adjustEffectToNode(instance, node);
		return instance;
	}

	private Effect transparentEffect(Node node) {
		ColorInput transparent = new ColorInput();
		transparent.setPaint(Color.TRANSPARENT);
		transparent.setWidth(1000);
		transparent.setHeight(1000);
		adjustEffectToNode(transparent, node);
		return transparent;
	}

	/**
	 * Recursively traverses the effect chain to perform node-specific adjustments.
	 * Primarily used to scale generator effects (like feFlood) to the node's
	 * dimensions.
	 * 
	 * @param effect The effect (or part of a chain) to adjust.
	 * @param node   The target node providing the coordinate space.
	 */
	private void adjustEffectToNode(Effect effect, Node node) {
		if (effect == null)
			return;

		// Specialized handling for ColorInput (SVG feFlood)
		if (effect instanceof ColorInput flood) {
			handleFloodAdjustment(node, flood);
		}

		// Recursive traversal for complex effect chains
		switch (effect) {
		case GaussianBlur e -> adjustEffectToNode(e.getInput(), node);
		case DropShadow e -> adjustEffectToNode(e.getInput(), node);
		case Lighting e -> adjustEffectToNode(e.getContentInput(), node);
		case DisplacementMap e -> adjustEffectToNode(e.getInput(), node);
		case ColorAdjust e -> adjustEffectToNode(e.getInput(), node);
		case Blend e -> {
			adjustEffectToNode(e.getTopInput(), node);
			adjustEffectToNode(e.getBottomInput(), node);
		}
		default -> {
		}
		}
	}

	/**
	 * Adapts a ColorInput (feFlood) to the layout bounds of a Node.
	 * 
	 * @param node  The reference node for sizing.
	 * @param flood The flood effect to be sized.
	 */
	private void handleFloodAdjustment(Node node, ColorInput flood) {
		if (flood.getWidth() != 1000 || flood.getHeight() != 1000 || flood.getX() != 0 || flood.getY() != 0)
			return;

		// Text nodes require a CSS pass to calculate accurate font metrics
		if (node instanceof javafx.scene.text.Text textNode) {
			// A little trick: Text nodes sometimes require a CSS pass
			// to load their font metrics for accurate LayoutBounds.
			textNode.applyCss();
		}

		// Use LayoutBounds to avoid circular dependencies with the Effect's own bounds
		var bounds = node.getLayoutBounds();

		// If bounds are not yet available (e.g., node not in SceneGraph),
        // attach a one-time listener to perform the update once layout occurs.
		if (bounds.getWidth() <= 0) {
			// One-time listener to avoid memory leaks and multiple registrations
			ChangeListener<Bounds> listener = new ChangeListener<>() {
				@Override
				public void changed(ObservableValue<? extends Bounds> obs, Bounds oldB, Bounds newB) {
					if (newB.getWidth() > 0) {
						updateFlood(flood, newB);
						// Immediately remove listener to prevent memory leaks
						node.layoutBoundsProperty().removeListener(this);
					}
				}
			};
			node.layoutBoundsProperty().addListener(listener);
		} else {
			updateFlood(flood, bounds);
		}
	}

	/**
     * Synchronizes the ColorInput dimensions with the provided bounds.
     */
	private void updateFlood(ColorInput flood, Bounds b) {
		flood.setX(b.getMinX());
		flood.setY(b.getMinY());
		flood.setWidth(b.getWidth());
		flood.setHeight(b.getHeight());
	}

	/**
     * Clears all registered filter prototypes and resets the current build state.
     */
	public void clear() {
		effectMap.clear();
		filterOffsets.clear();
		currentFilter = null;
		currentFilterId = null;
	}
}