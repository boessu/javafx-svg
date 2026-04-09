/**
 * This package contains classes for handling SVG definition elements and reusable
 * components. The define system processes SVG {@code defs} elements and their
 * contained definitions such as gradients, patterns, markers, and symbols.
 * 
 * Key components include:
 * <ul>
 *   <li>{@link ch.braincell.javafx.svg.define.Define} - Base class for definition
 *       elements that can be referenced elsewhere in the SVG document</li>
 *   <li>{@link ch.braincell.javafx.svg.define.DefineHandler} - Manages the storage
 *       and retrieval of definition elements during SVG parsing</li>
 * </ul>
 * 
 * The define package enables the creation of reusable SVG components through:
 * <ul>
 *   <li>Gradient definitions that can be referenced by multiple elements</li>
 *   <li>Pattern fills for repeated visual motifs</li>
 *   <li>Symbol definitions for complex graphical components</li>
 *   <li>Marker definitions for arrowheads and other graphical markers</li>
 * </ul>
 * 
 * These definitions are stored during the initial parsing phase and can be
 * referenced later when processing elements that use the {@code use} tag to
 * instantiate defined components. The system supports both direct definition
 * storage and reference resolution for efficient SVG rendering.
 * 
 * @author boessu
 * @since 1.0
 */
package ch.braincell.javafx.svg.define;
