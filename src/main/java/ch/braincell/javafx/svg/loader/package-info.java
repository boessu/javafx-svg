/**
 * This package contains the main SVG loader implementation for converting SVG content
 * into JavaFX graphical nodes. The loader uses SAX parsing to process SVG documents
 * and construct a corresponding JavaFX node hierarchy.
 * 
 * Key components include:
 * <ul>
 *   <li>{@link ch.braincell.javafx.svg.loader.SVGLoader} - The main parser class that
 *       handles SVG document parsing and node construction</li>
 *   <li>Element factories for various SVG shapes including {@code circle}, {@code rect},
 *       {@code line}, {@code polygon}, {@code polyline}, {@code path}, {@code text},
 *       {@code image}, and {@code g} elements</li>
 *   <li>Support for SVG features like gradients, styles, transforms, and mouse events</li>
 *   <li>Handling of SVG containers such as {@code defs}, {@code symbol}, and {@code use}</li>
 * </ul>
 * 
 * The loader processes SVG elements in a hierarchical manner, creating corresponding
 * JavaFX nodes and applying appropriate styling and transformations. It supports
 * various SVG attributes and provides mechanisms for handling mouse events on rendered
 * elements.
 * 
 * @author boessu
 * @since 1.0
 */
package ch.braincell.javafx.svg.loader;
