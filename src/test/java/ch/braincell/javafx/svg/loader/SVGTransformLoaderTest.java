package ch.braincell.javafx.svg.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.SVGParser;
import javafx.scene.Group;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

@DisplayName("SVG transform loading")
class SVGTransformLoaderTest {

    @Test
    void decodesNumericCharacterReferencesInTransformLists() {
        String[] transformLists = {
                "translate(10&#x20;20)&#x2C;scale(2&#x20;3)",
                "translate(10&#x09;20)&#x2C;scale(2&#x09;3)",
                "translate(10&#x0D;20)&#x2C;scale(2&#x0D;3)",
                "translate(10&#x0A;20)&#x2C;scale(2&#x0A;3)"
        };

        for (String transformList : transformLists) {
            SVGParser parser = new SVGParser();
            parser.parse("<svg xmlns='http://www.w3.org/2000/svg'>"
                    + "<rect width='10' height='10' transform='" + transformList + "'/></svg>");

            Group svg = assertInstanceOf(Group.class, parser.getRoot().getChildren().get(0));
            Rectangle rectangle = assertInstanceOf(Rectangle.class, svg.getChildren().get(0));
            assertEquals(2, rectangle.getTransforms().size(), transformList);
            Translate translate = assertInstanceOf(Translate.class, rectangle.getTransforms().get(0));
            Scale scale = assertInstanceOf(Scale.class, rectangle.getTransforms().get(1));
            assertEquals(10, translate.getX(), transformList);
            assertEquals(20, translate.getY(), transformList);
            assertEquals(2, scale.getX(), transformList);
            assertEquals(3, scale.getY(), transformList);
        }
    }
}
