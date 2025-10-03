package ch.braincell.javafx;

import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;

/**
 * A zoomable ScrollPane implementation for graphics.
 * 
 * @author boessu
 *
 */
public class ZoomableScrollPane extends ScrollPane {
	private double scaleValue = 1.0;
	private double zoomIntensity = 0.02;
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
		targetScale = targetScale > 1.0 ? 1.0 : targetScale;
		return targetScale;
	}

	private Double getHeightFitScale() {
		double targetScale = getViewportBounds().getHeight() / target.getLayoutBounds().getHeight();
		targetScale = targetScale > 1.0 ? 1.0 : targetScale;
		return targetScale;
	}

	private Node outerNode(Node node) {
		Node outerNode = centeredNode(node);
		outerNode.setOnScroll(e -> {
			if (e.isControlDown()) {
				e.consume();
				onScroll(e.getTextDeltaY(), new Point2D(e.getX(), e.getY()));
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

		Bounds innerBounds = zoomNode.getLayoutBounds();
		Bounds viewportBounds = getViewportBounds();

		// calculate pixel offsets from [0, 1] range
		double valX = this.getHvalue() * (innerBounds.getWidth() - viewportBounds.getWidth());
		double valY = this.getVvalue() * (innerBounds.getHeight() - viewportBounds.getHeight());

		scaleValue = scaleValue * zoomFactor;
		updateScale();
		this.layout(); // refresh ScrollPane scroll positions & target bounds

		// convert target coordinates to zoomTarget coordinates
		Point2D posInZoomTarget = target.parentToLocal(zoomNode.parentToLocal(mousePoint));

		// calculate adjustment of scroll position (pixels)
		Point2D adjustment = target.getLocalToParentTransform()
				.deltaTransform(posInZoomTarget.multiply(zoomFactor - 1));

		// convert back to [0, 1] range
		// (too large/small values are automatically corrected by ScrollPane)
		Bounds updatedInnerBounds = zoomNode.getBoundsInLocal();
		this.setHvalue((valX + adjustment.getX()) / (updatedInnerBounds.getWidth() - viewportBounds.getWidth()));
		this.setVvalue((valY + adjustment.getY()) / (updatedInnerBounds.getHeight() - viewportBounds.getHeight()));
	}
}
