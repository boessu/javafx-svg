package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * SVG element converter for the {@code <image>} element. This class handles the
 * conversion of SVG image attributes into a JavaFX
 * {@link javafx.scene.image.ImageView} node.
 * 
 * The {@code <image>} element is used to display raster images within SVG
 * graphics. This implementation extracts image source information from the
 * {@code xlink:href} attribute and creates an {@link ImageView} with
 * appropriate positioning and sizing based on attributes like {@code x},
 * {@code y}, {@code width}, and {@code height}.
 * 
 * Example usage in SVG:
 * 
 * <pre>
 * &lt;image x="10" y="10" width="100" height="100" xlink:href="image.png" /&gt;
 * </pre>
 * 
 * @author boessu
 * @since 1.0
 */
public class SVGImage extends SVGNode<ImageView> {

	/**
	 * Default constructor for creating an SVG image element converter. Initializes
	 * the converter with the tag name "image".
	 */
	public SVGImage() {
		super("image");
	}

	/**
	 * Creates a JavaFX {@link ImageView} node from the provided SVG attributes.
	 * 
	 * @param attributes Map containing SVG element attributes including:
	 *                   <ul>
	 *                   <li>{@code xlink:href} - image source URL or path</li>
	 *                   <li>{@code x} - x-coordinate of image position</li>
	 *                   <li>{@code y} - y-coordinate of image position</li>
	 *                   <li>{@code width} - image width</li>
	 *                   <li>{@code height} - image height</li>
	 *                   </ul>
	 * @return A new {@link ImageView} instance with properties set according to the
	 *         SVG attributes
	 */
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

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link ImageView}
	 */
	@Override
	public Class<ImageView> getType() {
		return ImageView.class;
	}

	/**
	 * Creates a deep copy of an existing {@link ImageView} node.
	 * 
	 * @param original The original {@link ImageView} to be cloned
	 * @return A new {@link ImageView} instance with the same image and positioning
	 *         as the original
	 */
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
