/**
 * This package contains classes for parsing and converting SVG attributes to JavaFX values.
 * 
 * The framework provides a set of attribute classes that handle the conversion of SVG
 * attribute values (such as colors, lengths, numbers, transforms, etc.) into their
 * corresponding JavaFX representations. These classes are designed to be used in an SVG
 * parsing context where SVG attributes need to be interpreted and converted for use in
 * JavaFX components.
 * 
 * Key features include:
 * <ul>
 *   <li>Conversion of SVG color values (including named colors, hex codes, RGB, and opacity)</li>
 *   <li>Parsing of SVG length units (px, cm, mm, pt, pc, in) into JavaFX compatible values</li>
 *   <li>Handling of relative coordinate systems for SVG elements</li>
 *   <li>Support for SVG transform functions (translate, scale, rotate, skew, matrix)</li>
 *   <li>Conversion of SVG CSS styles to JavaFX properties</li>
 *   <li>Parsing of SVG string lists and other complex attribute types</li>
 * </ul>
 * 
 * The classes are structured around base abstract classes:
 * <ul>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGBiFunctionAttribute} - for attributes that take two parameters (e.g., color with opacity)</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGFunctionAttribute} - for attributes that take one parameter</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGNumber} - for numeric SVG attributes</li>
 * </ul>
 * 
 * Specific implementations are provided for common attribute types:
 * <ul>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGColor} - for color attributes</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGDouble} - for double-valued attributes</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGLength} - for length attributes</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGPaint} - for paint-related attributes (including gradients and patterns)</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGRelative} - for relative coordinate values</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGString} - for string attributes</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGStringList} - for list-valued attributes</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGCSS} - for CSS-style attribute conversion</li>
 *   <li>{@link ch.braincell.javafx.svg.attribute.SVGTransform} - for SVG transform functions</li>
 * </ul>
 * 
 * @author boessu
 * @since 1.0
 */
package ch.braincell.javafx.svg.attribute;
