module ch.braincell.javafx.svg {
	// JavaFX Modules
    requires javafx.controls;
    requires javafx.graphics;
    
    // SAX XML parser
    requires java.xml;
    
    // enable access for others to this module
    opens ch.braincell.javafx to javafx.fxml;
    opens ch.braincell.javafx.svg to javafx.fxml;
    
    // exports for others
    exports ch.braincell.javafx;
    exports ch.braincell.javafx.svg;
}