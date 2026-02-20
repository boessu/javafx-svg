package ch.braincell.javafx.svg.define;

import java.util.HashMap;
import java.util.Map;

public class DefineManager {
	private Define activeContainer = null;
	private Define activeLeaf = null;
	private final Map<String, Define> defines;
	private boolean building = false;

	public DefineManager() {
		defines = new HashMap<>();
	}
	
	public void clear() {
		activeContainer = null;
		activeLeaf = null;
		defines.clear();
	}

	public void startDefine() {
		building  = true;
	}
	
	public void start(Define define) {
		if (define.getId() != null)
			defines.put(define.getId(), define);
		if (activeContainer != null) {
			activeContainer.addChild(define);
		}
		if (define.isContainer()) {
			if (define.getId() != null) {
				activeContainer = define;
			}
		} else {
			activeLeaf = define;
		}
	}

	public void end(String text) {
	    if (activeLeaf != null) {
	        if (text != null) activeLeaf.setText(text);
	        activeLeaf = null;
	    } else if (activeContainer != null) {
	        // go back to parent if the container ends
	        activeContainer = activeContainer.getParent();
	    }
	}	
	public void endDefine() {
		building  = false;
	}

	public boolean inDefs() {
		return building;
	}
	
	public Define get(String id) {
		return defines.get(id);
	}
	
	public void debug() {
		System.out.println(defines);
	}
}
