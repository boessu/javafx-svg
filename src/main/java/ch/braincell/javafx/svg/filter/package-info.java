/**
 * This package contains classes for handling SVG filter effects and graphical 
 * transformations. The filter system processes SVG filter definitions and applies
 * various visual effects to JavaFX nodes during the SVG rendering process.
 * 
 * Key components include:
 * <ul>
 *   <li>{@link ch.braincell.javafx.svg.filter.EffectHandler} - Manages the application
 *       of filter effects to SVG elements</li>
 *   <li>Support for various SVG filter primitives such as blur, shadow, and color
 *       adjustments</li>
 *   <li>Integration with the main SVG loader to apply filters during node construction</li>
 * </ul>
 * 
 * The filter system translates SVG filter definitions into JavaFX effect equivalents,
 * allowing for the application of sophisticated visual effects like:
 * <ul>
 *   <li>Drop shadows and glows</li>
 *   <li>Blur effects</li>
 *   <li>Color modifications and adjustments</li>
 *   <li>Opacity and transparency effects</li>
 * </ul>
 * 
 * This package works in conjunction with the main SVG loader to provide complete
 * support for SVG filter effects, ensuring that graphical elements are rendered
 * with the appropriate visual enhancements defined in the original SVG document.
 * 
 * @author boessu
 * @since 1.0
 */
package ch.braincell.javafx.svg.filter;
