package ch.braincell.javafx.svg.filter;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

import ch.braincell.javafx.svg.attribute.SVGDouble;
import ch.braincell.javafx.svg.attribute.SVGLength;
import ch.braincell.javafx.svg.attribute.SVGLengthList;
import ch.braincell.javafx.svg.attribute.SVGString;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.ColorInput;
import javafx.scene.effect.DisplacementMap;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.effect.SepiaTone;
import javafx.scene.paint.Color;

/**
 * A builder class responsible for constructing JavaFX Effect chains from SVG
 * filter primitives. It manages the state of the current filter being built,
 * handles the coordination between different primitives, and resolves input
 * dependencies using the "in" and "result" attributes.
 * 
 * @author boessu
 * @since 1.0
 */
class SVGFilterBuilder {
	/**
	 * Logger for this class.
	 */
	private static final Logger LOGGER = Logger.getLogger(SVGFilterBuilder.class.getName());

	private final String id;
	private Effect lastEffect = null;
	private boolean unsupported;
	private final Map<String, Effect> namedResults = new HashMap<>();
	private final EffectLinker linker = new EffectLinker();

	private final static SVGLengthList stdDeviation = new SVGLengthList("stdDeviation");
	private final static SVGLength dx = new SVGLength("dx");
	private final static SVGLength dy = new SVGLength("dy");
	private final static SVGString mode = new SVGString("mode");
	private final static SVGDouble scale = new SVGDouble("scale");
	private final static SVGString type = new SVGString("type");
	private final static SVGDouble values = new SVGDouble("values");
	private final static SVGString floodColor = new SVGString("flood-color");
	private final static SVGDouble floodOpacity = new SVGDouble("flood-opacity");
	private final static SVGString operator = new SVGString("operator");
	private final static SVGDouble azimuth = new SVGDouble("azimuth");
	private final static SVGDouble elevation = new SVGDouble("elevation");
	private final static SVGLength x = new SVGLength("x");
	private final static SVGLength y = new SVGLength("y");
	private final static SVGLength z = new SVGLength("z");
	private final static SVGDouble surfaceScale = new SVGDouble("surfaceScale");
	private final static SVGString in = new SVGString("in");
	private final static SVGString in2 = new SVGString("in2");
	private final static SVGString result = new SVGString("result");


	/**
	 * Registry mapping SVG element names to their corresponding PrimitiveMapper
	 * implementation.
	 */
	private static final Map<String, PrimitiveMapper> MAPPERS = new HashMap<>();

	static {
		MAPPERS.put("feGaussianBlur", (attr, last, named) -> new GaussianBlur(blurRadius(attr)));

		MAPPERS.put("feDropShadow", (attr, last, named) -> {
			DropShadow ds = new DropShadow();
			ds.setOffsetX(dx.get(attr, 0.0));
			ds.setOffsetY(dy.get(attr, 0.0));
			ds.setRadius(blurRadius(attr));
			return ds;
		});

		MAPPERS.put("feBlend", (attr, last, named) -> {
			Blend blend = new Blend();
			blend.setMode(SVGAttributeParser.mapBlendMode(mode.get(attr)));
			return blend;
		});

		MAPPERS.put("feMerge", (attr, last, named) -> new Blend(BlendMode.SRC_OVER));

		MAPPERS.put("feDisplacementMap", (attr, last, named) -> {
			DisplacementMap dm = new DisplacementMap();
			dm.setScaleX(scale.get(attr, 1.0));
			return dm;
		});

		MAPPERS.put("feDiffuseLighting", (attr, last, named) -> createLighting(attr));
		MAPPERS.put("feSpecularLighting", (attr, last, named) -> createLighting(attr));

		MAPPERS.put("feColorMatrix", (attr, last, named) -> {
			ColorAdjust ca = new ColorAdjust();
			String type = SVGFilterBuilder.type.get(attr, "matrix").toLowerCase(Locale.ROOT);
			switch (type) {
			case "saturate" -> ca.setSaturation(values.get(attr, 1.0) - 1.0);
			case "huerotate" -> ca.setHue(values.get(attr, 0.0) / 180.0);
			default -> LOGGER.warning("feColorMatrix type '" + type + "' not supported via ColorAdjust.");
			}
			return ca;
		});

		MAPPERS.put("feFlood", (attr, last, named) -> {
			ColorInput flood = new ColorInput();
			String colorStr = floodColor.get(attr, "black");
			flood.setPaint(javafx.scene.paint.Color.web(colorStr, floodOpacity.get(attr, 1.0)));
			flood.setWidth(1000); // Placeholder, adjusted later by EffectHandler
			flood.setHeight(1000);
			return flood;
		});

		MAPPERS.put("feComposite", (attr, last, named) -> {
			Blend composite = new Blend();
			composite.setMode(SVGAttributeParser.mapCompositeOperator(operator.get(attr, "over")));
			return composite;
		});
	}

	/**
	 * Creates a new builder for a specific filter ID.
	 * 
	 * @param id The unique identifier of the SVG filter.
	 */
	public SVGFilterBuilder(String id) {
		this.id = id;
	}

	/**
	 * Adds a new primitive to the filter chain. This method handles special cases
	 * like light sources and merge nodes, while delegating standard primitives to
	 * the mapper registry.
	 * 
	 * @param qname The XML element name.
	 * @param attr  The attributes associated with the primitive.
	 */
	public void addPrimitive(String qname, Map<String, String> attr) {
		if ("feFlood".equals(qname)) {
			ColorInput current = createFlood(attr);
			linker.link(current, attr, lastEffect, namedResults);
			String resultId = result.get(attr);
			if (resultId != null) {
				namedResults.put(resultId, current);
			}
			lastEffect = current;
			return;
		}

		// Special case: lightsources
		if (isLightSource(qname)) {
			handleLightSource(qname, attr);
			return;
		}

		// Special case: feMergeNode defines inputs for an feMerge (represented as a
		// Blend)
		if ("feMergeNode".equals(qname)) {
			if (lastEffect instanceof Blend mergeBlend) {
				handleMergeNode(mergeBlend, attr);
			}
			return;
		}

		// Process standard primitives using the registered mappers
		PrimitiveMapper mapper = MAPPERS.get(qname);
		if (mapper != null) {
			Effect current = mapper.create(attr, lastEffect, namedResults);

			// Link the inputs (chaining)
			linker.link(current, attr, lastEffect, namedResults);

			// Register the result ID for future reference in the same filter
			String resultId = result.get(attr);
			if (resultId != null) {
				namedResults.put(resultId, current);
			}
			this.lastEffect = current;
		} else {
			unsupported = true;
			LOGGER.warning("Unsupported SVG filter primitive '" + qname + "' in filter '" + id + "'.");
		}
	}

	private ColorInput createFlood(Map<String, String> attr) {
		ColorInput flood = new ColorInput();
		String colorStr = floodColor.get(attr, "black");
		flood.setPaint(Color.web(colorStr, floodOpacity.get(attr, 1.0)));
		flood.setWidth(attr.containsKey("width") ? SVGLength.toDouble.apply(attr.get("width")) : 1000);
		flood.setHeight(attr.containsKey("height") ? SVGLength.toDouble.apply(attr.get("height")) : 1000);
		flood.setX(attr.containsKey("x") ? SVGLength.toDouble.apply(attr.get("x")) : 0);
		flood.setY(attr.containsKey("y") ? SVGLength.toDouble.apply(attr.get("y")) : 0);
		return flood;
	}

	private static double blurRadius(Map<String, String> attr) {
		var deviations = stdDeviation.get(attr, List.of());
		if (deviations.isEmpty()) {
			return 0.0;
		}
		return deviations.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
	}

	private boolean isLightSource(String qname) {
		return qname.equals("feDistantLight") || qname.equals("fePointLight") || qname.equals("feSpotLight");
	}

	private static Lighting createLighting(Map<String, String> attr) {
		Lighting l = new Lighting();
		l.setSurfaceScale(surfaceScale.get(attr, 1.0));
		return l;
	}

	/**
	 * Configures a light source and attaches it to the current Lighting effect.
	 */
	private void handleLightSource(String qname, Map<String, String> attr) {
		
		if (lastEffect instanceof Lighting lighting) {
			Light light = switch (qname) {
			case "feDistantLight" -> {
				Light.Distant l = new Light.Distant();
				l.setAzimuth(azimuth.get(attr, 0.0));
				l.setElevation(elevation.get(attr, 0.0));
				yield l;
			}
			case "fePointLight" -> {
				Light.Point l = new Light.Point();
				l.setX(x.get(attr, 0.0));
				l.setY(y.get(attr, 0.0));
				l.setZ(z.get(attr, 0.0));
				yield l;
			}
			case "feSpotLight" -> {
				Light.Spot l = new Light.Spot();
				l.setX(x.get(attr, 0.0));
				l.setY(y.get(attr, 0.0));
				l.setZ(z.get(attr, 0.0));
				yield l;
			}
			default -> null;
			};
			lighting.setLight(light);
		}
	}

	/**
	 * Handles layering of merge nodes by nesting JavaFX Blend effects.
	 */
	private void handleMergeNode(Blend mergeBlend, Map<String, String> attr) {
		Effect input = linker.resolve(in.get(attr), lastEffect, namedResults);
		if (mergeBlend.getBottomInput() == null) {
			mergeBlend.setBottomInput(input);
		} else {
			Blend nextLayer = new Blend(BlendMode.SRC_OVER);
			nextLayer.setBottomInput(mergeBlend.getBottomInput());
			nextLayer.setTopInput(input);
			mergeBlend.setBottomInput(nextLayer);
		}
	}

	/**
	 * @return The final effect in the chain.
	 */
	public Effect build() {
		if (unsupported) {
			return null;
		}
		if (lastEffect == null) {
			ColorInput transparent = new ColorInput();
			transparent.setPaint(Color.TRANSPARENT);
			transparent.setWidth(1000);
			transparent.setHeight(1000);
			return transparent;
		}
		return lastEffect;
	}

	public String getId() {
		return id;
	}

	/**
	 * Internal helper class to handle the wiring (input/output) of the effect
	 * graph.
	 */
	private static class EffectLinker {
		
		/**
		 * Connects inputs for the target effect based on SVG attributes.
		 * 
		 * @param target       The effect to configure.
		 * @param attr         Attributes containing "in" and "in2".
		 * @param lastEffect   The default input if none is specified.
		 * @param namedResults Map of previously named effect results.
		 */
		public void link(Effect target, Map<String, String> attr, Effect lastEffect, Map<String, Effect> namedResults) {
			String inStr = in.get(attr);
			Effect input1 = resolve(inStr, lastEffect, namedResults);

			if (target instanceof Blend blend) {
				// Blends and Composites require two inputs (in and in2)
				String in2Str = in2.get(attr);
				Effect input2 = resolve(in2Str, lastEffect, namedResults);

				// Per SVG spec: 'in' is typically foreground (top), 'in2' is background
				// (bottom)
				blend.setTopInput(input1);
				blend.setBottomInput(input2);
			} else {
				// Standard effects with a single primary input
				assignSingleInput(target, input1);
			}
		}

		/**
		 * Resolves an input string (SourceGraphic, SourceAlpha, or result ID) to an
		 * Effect object.
		 */
		private Effect resolve(String in, Effect lastEffect, Map<String, Effect> namedResults) {
			if (in == null)
				return lastEffect;

			return switch (in) {
			case "SourceGraphic" -> null; // JavaFX Standard (no Effekt = Original)
			case "SourceAlpha" -> createSourceAlpha();
			default -> namedResults.get(in);
			};
		}

		/**
		 * Routes the input to the correct setter based on the effect's type.
		 */
		private void assignSingleInput(Effect target, Effect input) {
			switch (target) {
			case GaussianBlur e -> e.setInput(input);
			case DropShadow e -> e.setInput(input);
			case Lighting e -> e.setContentInput(input);
			case DisplacementMap e -> e.setInput(input);
			case ColorAdjust e -> e.setInput(input);
			case SepiaTone e -> e.setInput(input);
			case Bloom e -> e.setInput(input);
			default -> {
				/* Generators like ColorInput do not have inputs */
			}
			}
		}

		/**
		 * Simulates the 'SourceAlpha' input by creating a black silhouette.
		 */
		private Effect createSourceAlpha() {
			DropShadow alpha = new DropShadow(0, javafx.scene.paint.Color.BLACK);
			alpha.setRadius(0);
			return alpha;
		}
	}
}