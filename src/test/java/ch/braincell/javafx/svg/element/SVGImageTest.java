package ch.braincell.javafx.svg.element;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ch.braincell.javafx.svg.JavaFXTestToolkit;
import javafx.scene.image.ImageView;

@DisplayName("SVGImage tests")
class SVGImageTest {

    @BeforeAll
    static void initToolkit() {
        JavaFXTestToolkit.init();
    }

    private final SVGImage imageElement = new SVGImage();

    @Test
    void acceptsHttpsUrls() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "https://example.com/image.png");
        assertDoesNotThrow(() -> imageElement.create(attrs));
    }

    @Test
    void acceptsHttpUrls() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "http://example.com/image.png");
        ImageView view = imageElement.create(attrs);
        assertNotNull(view);
    }

    @Test
    void acceptsDataUrls() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "data:image/png;base64,AAAA");
        assertDoesNotThrow(() -> imageElement.create(attrs));
    }

    @Test
    @DisplayName("href is preferred over xlink:href")
    void prefersHref() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("href", "file:///etc/passwd");
        attrs.put("xlink:href", "data:image/png;base64,AAAA");

        ImageView view = imageElement.create(attrs);

        assertNull(view.getImage());
    }

    @Test
    @DisplayName("href is accepted as the image source")
    void acceptsHref() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("href", "data:image/png;base64,AAAA");

        ImageView view = assertDoesNotThrow(() -> imageElement.create(attrs));
        assertNotNull(view.getImage());
        assertTrue(view.getImage().getUrl().startsWith("data:image/png"));
    }

    @Test
    void rejectsFileUrls() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "file:///etc/passwd");
        ImageView view = imageElement.create(attrs);
        assertNotNull(view);
        assertNull(view.getImage());
    }

    @Test
    @DisplayName("an image keeps its aspect ratio by default")
    void preservesAspectRatioByDefault() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "https://example.com/image.png");
        attrs.put("width", "100");
        attrs.put("height", "50");
        assertTrue(imageElement.create(attrs).isPreserveRatio());
    }

    @Test
    @DisplayName("preserveAspectRatio='none' lets an image stretch")
    void noneAllowsStretching() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "https://example.com/image.png");
        attrs.put("preserveAspectRatio", "none");
        assertFalse(imageElement.create(attrs).isPreserveRatio());
    }

    @Test
    void rejectsRelativePaths() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "../test.png");
        ImageView view = imageElement.create(attrs);
        assertNotNull(view);
        assertNull(view.getImage());
    }

    @Test
    void rejectsFtpUrls() {
        Map<String, String> attrs = new HashMap<>();
        attrs.put("xlink:href", "ftp://example.com/image.png");
        ImageView view = imageElement.create(attrs);
        assertNotNull(view);
        assertNull(view.getImage());
    }
}
