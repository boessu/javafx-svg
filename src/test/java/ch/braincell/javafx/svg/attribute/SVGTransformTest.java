package ch.braincell.javafx.svg.attribute;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

@DisplayName("SVGTransform tests")
class SVGTransformTest {

    @Test
    void parsesTranslate() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "translate(10,20)");
        assertFalse(SVGTransform.transform.get(attributes).isEmpty());
    }

    @Test
    void parsesScale() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "scale(2)");
        assertFalse(SVGTransform.transform.get(attributes).isEmpty());
    }

    @Test
    void parsesRotate() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "rotate(45)");
        assertFalse(SVGTransform.transform.get(attributes).isEmpty());
    }

    @Test
    void parsesMatrix() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "matrix(1,0,0,1,10,20)");
        assertFalse(SVGTransform.transform.get(attributes).isEmpty());
    }

    @Test
    void parsesSkewX() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "skewX(30)");
        assertFalse(SVGTransform.transform.get(attributes).isEmpty());
    }

    @Test
    void parsesSkewY() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "skewY(30)");
        assertFalse(SVGTransform.transform.get(attributes).isEmpty());
    }

    @Test
    void handlesChainedTransforms() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "translate(10, 20) rotate(45)");
        assertFalse(SVGTransform.transform.get(attributes).isEmpty());
    }

    @Test
    void parsesWhitespaceAndCommaSeparatedTransformLists() {
        String[] transformLists = {
                "translate(10 20) scale(2 3)",
                "translate(10,20),scale(2,3)",
                "translate(10\t20)\r\nscale(2\u00093)",
                "translate( 10 20 ) scale( 2 3 )"
        };

        for (String transformList : transformLists) {
            Map<String, String> attributes = new HashMap<>();
            attributes.put("transform", transformList);

            var transforms = SVGTransform.transform.get(attributes);

            assertEquals(2, transforms.size(), transformList);
            Translate translate = assertInstanceOf(Translate.class, transforms.toArray()[0]);
            Scale scale = assertInstanceOf(Scale.class, transforms.toArray()[1]);
            assertEquals(10, translate.getX(), transformList);
            assertEquals(20, translate.getY(), transformList);
            assertEquals(2, scale.getX(), transformList);
            assertEquals(3, scale.getY(), transformList);
        }
    }

    @Test
    void handlesMalformedTransform() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "translate(abc, xyz)");
        assertDoesNotThrow(() -> SVGTransform.transform.get(attributes));
    }

    @Test
    void handlesMissingAttributes() {
        Map<String, String> attributes = new HashMap<>();
        attributes.put("transform", "translate()");
        assertDoesNotThrow(() -> SVGTransform.transform.get(attributes));
    }

    @Test
    void returnsEmptyForNullTransform() {
        Map<String, String> attributes = new HashMap<>();
        assertNotNull(SVGTransform.transform.get(attributes));
    }
}
