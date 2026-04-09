/**
 * This package contains classes for handling SVG paint servers, specifically gradients
 * (linear and radial) and other paint-related functionality for converting SVG content
 * to JavaFX graphical elements.
 * 
 * The main components include:
 * <ul>
 *   <li>{@link ch.braincell.javafx.svg.paint.PaintServerHandler} - Manages the registration
 *       and retrieval of paint servers (gradients) during SVG parsing</li>
 *   <li>{@link ch.braincell.javafx.svg.paint.SVGGradient} - Abstract base class for gradient
 *       implementations with common functionality</li>
 *   <li>{@link ch.braincell.javafx.svg.paint.SVGLinearGradient} - Implementation for linear gradients</li>
 *   <li>{@link ch.braincell.javafx.svg.paint.SVGRadialGradient} - Implementation for radial gradients</li>
 * </ul>
 * 
 * The package handles the conversion of SVG gradient definitions into CSS-compatible
 * gradient strings that can be used with JavaFX's styling system.
 * 
 * @author boessu
 * @since 1.0
 */
package ch.braincell.javafx.svg.paint;
