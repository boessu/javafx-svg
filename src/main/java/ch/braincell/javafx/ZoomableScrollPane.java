package ch.braincell.javafx;

import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.ScrollEvent; // Ensure this import is present
import javafx.scene.layout.VBox;

/**
 * A zoomable ScrollPane implementation for graphics.
 * Works across Windows, macOS, and Linux (X11/Wayland).
 * 
 * @author boessu
 * @since 1.0
 */
public class ZoomableScrollPane extends ScrollPane {
    private double scaleValue = 1.0;
    private double zoomIntensity = 0.05;
    private Node target;
    private Node zoomNode;

    public ZoomableScrollPane(Node target) {
        super();
        this.target = target;
        this.zoomNode = new Group(target);
        setContent(outerNode(zoomNode));

        setPannable(true);

        setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY && e.isControlDown()) {
                resetZoom();
            }
        });

        updateScale();
    }

    public void resetZoom() {
        double heightFit = getHeightFitScale();
        double widthFit = getWidthFitScale();
        scaleValue = (heightFit - widthFit) < 0.0 ? widthFit : heightFit;
        updateScale();
        setHvalue(0.0);
        setVvalue(0.0);
    }

    private Double getWidthFitScale() {
        double targetScale = getViewportBounds().getWidth() / target.getLayoutBounds().getWidth();
        return Math.min(targetScale, 1.0);
    }

    private Double getHeightFitScale() {
        double targetScale = getViewportBounds().getHeight() / target.getLayoutBounds().getHeight();
        return Math.min(targetScale, 1.0);
    }

    private Node outerNode(Node node) {
        Node outerNode = centeredNode(node);
        outerNode.setOnScroll(e -> {
            if (e.isControlDown()) {
                e.consume();

                double delta = 0;

                // Check if the OS provides scroll increments in lines (Typical for Windows Mouse Wheel)
                if (e.getTextDeltaYUnits() == ScrollEvent.VerticalTextScrollUnits.LINES) {
                    delta = e.getTextDeltaY();
                } 
                // Fallback for Pixel-based scrolling (macOS, Linux X11/Wayland, Trackpads)
                else {
                    double rawDelta = e.getDeltaY();
                    
                    // Normalization: X11 typically returns ~33.3, Windows/Mac mouse ~40.0
                    // We treat values >= 32 as a single 'notchy' wheel click.
                    if (Math.abs(rawDelta) >= 32.0) {
                        delta = rawDelta / 32.0; 
                    } else {
                        // High-precision scrolling (Trackpads) provides small, frequent deltas.
                        // We use a smaller divisor to keep it feeling smooth and responsive.
                        delta = rawDelta / 10.0;
                    }
                }

                onScroll(delta, new Point2D(e.getX(), e.getY()));
            }
        });
        return outerNode;
    }

    private Node centeredNode(Node node) {
        VBox vBox = new VBox(node);
        vBox.setAlignment(Pos.CENTER);
        vBox.setPadding(new Insets(5.0));
        return vBox;
    }

    private void updateScale() {
        target.setScaleX(scaleValue);
        target.setScaleY(scaleValue);
    }

    private void onScroll(double wheelDelta, Point2D mousePoint) {
        double zoomFactor = Math.exp(wheelDelta * zoomIntensity);

        // Optional: Clamp zoom to prevent vanishing or extreme pixelation
        double newScale = scaleValue * zoomFactor;
        if (newScale < 0.05 || newScale > 20.0) return; 

        Bounds innerBounds = zoomNode.getLayoutBounds();
        Bounds viewportBounds = getViewportBounds();

        // Calculate current pixel offsets
        double valX = this.getHvalue() * (innerBounds.getWidth() - viewportBounds.getWidth());
        double valY = this.getVvalue() * (innerBounds.getHeight() - viewportBounds.getHeight());

        scaleValue = newScale;
        updateScale();
        this.layout(); 

        // Adjust scroll position to keep mouse point fixed
        Point2D posInZoomTarget = target.parentToLocal(zoomNode.parentToLocal(mousePoint));
        Point2D adjustment = target.getLocalToParentTransform()
                .deltaTransform(posInZoomTarget.multiply(zoomFactor - 1));

        Bounds updatedInnerBounds = zoomNode.getBoundsInLocal();
        this.setHvalue((valX + adjustment.getX()) / (updatedInnerBounds.getWidth() - viewportBounds.getWidth()));
        this.setVvalue((valY + adjustment.getY()) / (updatedInnerBounds.getHeight() - viewportBounds.getHeight()));
    }
}