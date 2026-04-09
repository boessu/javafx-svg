package ch.braincell.javafx.svg.loader;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/**
 * A record class that encapsulates mouse event handlers for SVG elements. This
 * class provides a convenient way to pass multiple mouse event handlers (click,
 * enter, exit) together when processing SVG elements during parsing.
 * 
 * The record contains three optional event handlers:
 * <ul>
 * <li>{@code onClick} - Handles mouse click events</li>
 * <li>{@code onEntered} - Handles mouse enter events (mouse hover)</li>
 * <li>{@code onExited} - Handles mouse exit events (mouse leave)</li>
 * </ul>
 * 
 * This record is typically used in the SVG parsing process to associate mouse
 * event handlers with JavaFX nodes created from SVG elements.
 * 
 * @author boessu
 * @since 1.0
 */
public record MouseEventHandler(EventHandler<? super MouseEvent> onClick, EventHandler<? super MouseEvent> onEntered,
		EventHandler<? super MouseEvent> onExited) {

}
