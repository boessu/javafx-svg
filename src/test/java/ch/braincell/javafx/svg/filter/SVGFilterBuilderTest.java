package ch.braincell.javafx.svg.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.Test;

class SVGFilterBuilderTest {

	@Test
	void mapsOneOrTwoDeviationValuesToJavaFxRadius() {
		SVGFilterBuilder builder = new SVGFilterBuilder("test-filter");
		builder.addPrimitive("feGaussianBlur", Map.of("stdDeviation", "20 1"));

		GaussianBlur blur = (GaussianBlur) builder.build();

		assertEquals(20.0, blur.getRadius());
	}

	@Test
	void mapsDeviationValuesForDropShadow() {
		SVGFilterBuilder builder = new SVGFilterBuilder("test-filter");
		builder.addPrimitive("feDropShadow", Map.of("stdDeviation", "1 4"));

		DropShadow shadow = (DropShadow) builder.build();

		assertEquals(4.0, shadow.getRadius());
	}

	@Test
	void logsUnsupportedPrimitive() {
		SVGFilterBuilder builder = new SVGFilterBuilder("test-filter");
		CapturingHandler handler = new CapturingHandler();
		Logger logger = Logger.getLogger(SVGFilterBuilder.class.getName());
		logger.addHandler(handler);
		logger.setLevel(Level.WARNING);

		try {
			builder.addPrimitive("feGaussianBlur", Map.of("stdDeviation", "4"));
			builder.addPrimitive("feOffset", Map.of("dx", "4", "dy", "4"));
		} finally {
			logger.removeHandler(handler);
		}

		assertTrue(handler.message.contains("Unsupported SVG filter primitive 'feOffset'"));
	}

	@Test
	void resolvesFloodResultAsCompositeInput() {
		SVGFilterBuilder builder = new SVGFilterBuilder("test-filter");
		builder.addPrimitive("feFlood", Map.of("result", "flood", "flood-color", "#5F9EA0"));
		builder.addPrimitive("feComposite", Map.of("in", "SourceGraphic", "in2", "flood", "operator", "over"));

		Blend composite = (Blend) builder.build();

		assertEquals(BlendMode.SRC_OVER, composite.getMode());
		assertNull(composite.getTopInput());
		assertInstanceOf(ColorInput.class, composite.getBottomInput());
		ColorInput flood = (ColorInput) composite.getBottomInput();
		assertEquals(Color.web("#5F9EA0"), flood.getPaint());
	}

	private static final class CapturingHandler extends Handler {
		private String message = "";

		@Override
		public void publish(LogRecord record) {
			message = record.getMessage();
		}

		@Override
		public void flush() {
		}

		@Override
		public void close() {
		}
	}
}