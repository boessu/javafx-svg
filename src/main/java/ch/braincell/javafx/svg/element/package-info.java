/**
 * This package contains classes responsible for converting SVG elements into
 * JavaFX graphical nodes.
 * 
 * The core concept revolves around
 * {@link ch.braincell.javafx.svg.element.SVGElement}, which serves as the base
 * class for all SVG element converters. Each specific SVG element (e.g.,
 * {@link ch.braincell.javafx.svg.elem.SVGPath},
 * {@link ch.braincell.javafx.svg.element.SVGCircle},
 * {@link ch.braincell.javafx.svg.element.SVGText}) extends this base class to
 * define how its corresponding SVG attributes are parsed and translated into
 * JavaFX node properties.
 * 
 * The package also includes utility classes such as:
 * <ul>
 * <li>{@link ch.braincell.javafx.svg.attribute.SVGString} and related attribute
 * handlers for parsing standard SVG attributes.</li>
 * <li>{@link ch.braincell.javafx.svg.element.AttrFont} which specifically handles
 * font-related attributes and constructs a JavaFX
 * {@link javafx.scene.text.Font} object.</li>
 * <li>Abstract base classes like {@link ch.braincell.javafx.svg.element.SVGNode},
 * {@link ch.braincell.javafx.svg.element.SVGShape}, and
 * {@link ch.braincell.javafx.svg.element.SVGElement} that provide common
 * functionality for node creation, cloning, attribute handling, and data store
 * population.</li>
 * </ul>
 *
 * The conversion process typically involves:
 * <ol>
 * <li>Parsing SVG element attributes from a map of key-value pairs.</li>
 * <li>Using the appropriate {@link ch.braincell.javafx.svg.element.SVGElement}
 * subclass to create a corresponding JavaFX node.</li>
 * <li>Applying parsed attributes to set properties on the JavaFX node (e.g.,
 * position, size, fill, stroke).</li>
 * <li>Handling special cases like text content and transformations.</li>
 * </ol>
 *
 * @author boessu
 * @since 1.0
 */
package ch.braincell.javafx.svg.element;
