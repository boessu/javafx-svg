package ch.braincell.javafx.svg.elem;

import java.util.Map;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class SVGImage extends SVGNode<ImageView> {

	public SVGImage() {
		super("image");
	}

	@Override
	protected ImageView create(Map<String, String> attributes) {
		Image image = new Image(xhref.get(attributes));
		ImageView imageView = new ImageView(image);
		x.set(imageView.xProperty(), attributes);
		y.set(imageView.yProperty(), attributes);
		width.set(imageView.fitWidthProperty(), attributes);
		height.set(imageView.fitHeightProperty(), attributes);
		return imageView;
	}

	@Override
	public Class<ImageView> getType() {
		return ImageView.class;
	}

	@Override
	protected ImageView cloneNodeOriginal(ImageView original) {
		ImageView clone = new ImageView(original.getImage());
		clone.setX(original.getX());
		clone.setY(original.getY());
		clone.setFitWidth(original.getFitWidth());
		clone.setFitHeight(original.getFitHeight());
		return clone;
	}
}
