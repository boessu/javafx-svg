package ch.braincell.javafx.svg.element.fx;

import javafx.scene.Group;

public class SVG extends Group {
	protected ViewPort port;
	
	public SVG(double x, double y, double width, double height, ViewPort port) {
		this.port = port;
		
	}
	
	record ViewPort(double x, double y, double width, double height) {};
}
