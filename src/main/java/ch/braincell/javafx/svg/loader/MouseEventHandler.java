package ch.braincell.javafx.svg.loader;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

public record MouseEventHandler(EventHandler<? super MouseEvent> onClick, EventHandler<? super MouseEvent> onEntered,
		EventHandler<? super MouseEvent> onExited) {

}
