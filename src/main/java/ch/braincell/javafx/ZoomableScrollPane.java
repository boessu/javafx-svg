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
 * A zoomable ScrollPane implementation designed for graphics and scalable
 * content. This component provides smooth zooming and panning capabilities
 * across different platforms, including Windows, macOS, and Linux
 * (X11/Wayland), with support for both mouse wheel and trackpad scrolling.
 *
 * <p>
 * Features include:
 * <ul>
 * <li>Smooth zooming using mouse wheel or trackpad</li>
 * <li>Panning via mouse drag</li>
 * <li>Reset zoom to fit content using Ctrl+Right-click</li>
 * <li>Platform-aware scroll handling for consistent behavior across OSes</li>
 * <li>Zoom factor clamping to prevent excessive zooming</li>
 * </ul>
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * Node content = new Rectangle(200, 200, Color.BLUE);
 * ZoomableScrollPane zoomPane = new ZoomableScrollPane(content);
 * Scene scene = new Scene(zoomPane, 800, 600);
 * </pre>
 *
 * @author boessu
 * @since 1.0
 */
public class ZoomableScrollPane extends ScrollPane {
	private double scaleValue = 1.0;
	private double zoomIntensity = 0.05;
	private Node target;
	private Node zoomNode;

	/**
	 * Constructs a new ZoomableScrollPane with the specified content node. The
	 * content will be wrapped in a Group and made zoomable.
	 * 
	 * @param target the node to be displayed and made zoomable
	 */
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

	/**
	 * Resets the zoom level to fit the content within the visible area. This method
	 * calculates the appropriate scale factor based on the current viewport
	 * dimensions and the target node's layout bounds, ensuring that the entire
	 * content is visible without overflow.
	 */
	public void resetZoom() {
		double heightFit = getHeightFitScale();
		double widthFit = getWidthFitScale();
		scaleValue = (heightFit - widthFit) < 0.0 ? widthFit : heightFit;
		updateScale();
		setHvalue(0.0);
		setVvalue(0.0);
	}

	/**
	 * Calculates the zoom factor required to fit the content width within the
	 * viewport. Returns the minimum of the calculated scale and 1.0 to prevent
	 * zooming out beyond the original size when the content is smaller than the
	 * viewport.
	 *
	 * @return the scale factor needed to fit content width, capped at 1.0
	 */
	private Double getWidthFitScale() {
		double targetScale = getViewportBounds().getWidth() / target.getLayoutBounds().getWidth();
		return Math.min(targetScale, 1.0);
	}

	/**
	 * Calculates the zoom factor required to fit the content height within the
	 * viewport. Returns the minimum of the calculated scale and 1.0 to prevent
	 * zooming out beyond the original size when the content is smaller than the
	 * viewport.
	 *
	 * @return the scale factor needed to fit content height, capped at 1.0
	 */
	private Double getHeightFitScale() {
		double targetScale = getViewportBounds().getHeight() / target.getLayoutBounds().getHeight();
		return Math.min(targetScale, 1.0);
	}

	/**
	 * Wraps the given node in a centered VBox with padding to create a container
	 * that handles scroll events properly for zooming functionality.
	 * 
	 * @param node the node to be wrapped and centered
	 * @return a VBox container with the node centered and scroll event handling
	 */
	private Node outerNode(Node node) {
		Node outerNode = centeredNode(node);
		outerNode.setOnScroll(e -> {
			if (e.isControlDown()) {
				e.consume();

				double delta = 0;

				// Check if the OS provides scroll increments in lines (Typical for Windows
				// Mouse Wheel)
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

	/**
	 * Creates a VBox container with the specified node centered and padded.
	 * 
	 * @param node the node to be centered within the VBox
	 * @return a VBox container with centered and padded content
	 */
	private Node centeredNode(Node node) {
		VBox vBox = new VBox(node);
		vBox.setAlignment(Pos.CENTER);
		vBox.setPadding(new Insets(5.0));
		return vBox;
	}

	/**
	 * Updates the scale of the target node based on the current scaleValue. This
	 * method applies the same scaling factor to both X and Y axes.
	 */
	private void updateScale() {
		target.setScaleX(scaleValue);
		target.setScaleY(scaleValue);
	}

	/**
	 * Handles scroll events to implement zoom functionality. Calculates new zoom
	 * factor based on wheel delta and adjusts scroll position to keep the mouse
	 * position fixed during zoom operations.
	 * 
	 * @param wheelDelta the normalized scroll delta from the mouse wheel or
	 *                   trackpad
	 * @param mousePoint the coordinates of the mouse pointer when the scroll
	 *                   occurred
	 */
	private void onScroll(double wheelDelta, Point2D mousePoint) {
		double zoomFactor = Math.exp(wheelDelta * zoomIntensity);

		// Optional: Clamp zoom to prevent vanishing or extreme pixelation
		double newScale = scaleValue * zoomFactor;
		if (newScale < 0.05 || newScale > 20.0)
			return;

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