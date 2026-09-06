module ch.braincell.javafx.svg {
	// JavaFX Modules
    requires transitive javafx.controls;
    requires javafx.graphics;
    
    // SAX XML parser
    requires transitive java.xml;
    requires java.logging;
	requires javafx.base;
	requires java.naming;
    
    // exports for others
    exports ch.braincell.javafx;
    exports ch.braincell.javafx.svg;
}