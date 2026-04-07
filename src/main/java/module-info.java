module ch.braincell.javafx.svg {
	// JavaFX Modules
    requires transitive javafx.controls;
    requires javafx.graphics;
    
    // SAX XML parser
    requires transitive java.xml;
	requires javafx.base;
	requires java.naming;
    
    // enable access for others to this module
    opens ch.braincell.javafx to javafx.fxml;
    opens ch.braincell.javafx.svg to javafx.fxml;
    
    // exports for others
    exports ch.braincell.javafx;
    exports ch.braincell.javafx.svg;
}