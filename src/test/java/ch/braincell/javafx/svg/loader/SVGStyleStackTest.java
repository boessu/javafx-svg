package ch.braincell.javafx.svg.loader;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SVGStyleStack tests")
class SVGStyleStackTest {

    private SVGStyleStack stack;

    @BeforeEach
    void setUp() {
        stack = new SVGStyleStack();
    }

    @Test
    void initializesWithoutNpe() {
        assertDoesNotThrow(() -> stack.pushAttributes(new HashMap<>()));
    }

    @Test
    void pushesAndPopsAttributes() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("fill", "red");
        stack.pushAttributes(attrs);
        Map<String, String> popped = stack.popAttributes();
        assertEquals("red", popped.get("fill"));
    }

    @Test
    void mergesInheritedStyles() {
        Map<String, String> parent = new HashMap<>();
        parent.put("fill", "red");
        stack.pushAttributes(parent);

        Map<String, String> child = new HashMap<>();
        child.put("stroke", "blue");
        stack.pushAttributes(child);

        Map<String, String> popped = stack.popAttributes();
        assertEquals("red", popped.get("fill"));
        assertEquals("blue", popped.get("stroke"));
    }

    @Test
    void clearResetsStack() {
        stack.pushAttributes(Map.of("fill", "red"));
        stack.clear();
        assertDoesNotThrow(() -> stack.pushAttributes(Map.of("stroke", "black")));
    }

    @Test
    void initialResetsToPropertyDefault() {
        stack.pushAttributes(Map.of("fill", "red"));
        stack.pushAttributes(Map.of("fill", "initial"));

        assertEquals("black", stack.popAttributes().get("fill"));
    }

    @Test
    void unsetInheritsOrUsesPropertyDefault() {
        stack.pushAttributes(Map.of("fill", "red"));
        stack.pushAttributes(Map.of("fill", "unset"));
        assertEquals("red", stack.popAttributes().get("fill"));

        stack.clear();
        stack.pushAttributes(Map.of("fill", "unset"));
        assertEquals("black", stack.popAttributes().get("fill"));
    }

    @Test
    void strokeDashOffsetIsInherited() {
        stack.pushAttributes(Map.of("stroke-dashoffset", "4"));
        Map<String, String> child = new HashMap<>();
        stack.mergeAttributes(child);

        assertEquals("4", child.get("stroke-dashoffset"));
    }
}
