package ch.braincell.javafx.svg.element;

import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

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
	 * Logger for this class.
	 */
	private static final Logger LOGGER = Logger.getLogger(SVGImage.class.getName());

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
		ImageView imageView = new ImageView();
		String imageUrl = attributes.containsKey("href") ? href.get(attributes) : xhref.get(attributes);
		
		// Validate URL - only allow safe protocols (http, https, data)
		if (imageUrl != null && !imageUrl.isBlank()) {
			if (isValidImageUrl(imageUrl)) {
				try {
					Image image = new Image(imageUrl); // async loading
					imageView.setImage(image);
				} catch (IllegalArgumentException | NullPointerException e) {
					LOGGER.warning("Failed to load image: " + imageUrl + " - " + e.getMessage());
				}
			} else {
				LOGGER.warning("Rejected image URL (not http/https/data): " + imageUrl);
			}
		}
		
		x.set(imageView.xProperty(), attributes);
		y.set(imageView.yProperty(), attributes);
		width.set(imageView.fitWidthProperty(), attributes);
		height.set(imageView.fitHeightProperty(), attributes);
		// JavaFX only offers the "meet" behaviour; alignment and "slice" are not expressible.
		imageView.setPreserveRatio(!attributes.getOrDefault("preserveAspectRatio", "xMidYMid meet")
				.trim().startsWith("none"));
		return imageView;
	}
	
	/**
	 * Validates image URLs to prevent loading from unsafe locations.
	 * Only allows http://, https://, and data: URIs.
	 * 
	 * @param url The URL to validate
	 * @return true if the URL is safe to load, false otherwise
	 */
	private static boolean isValidImageUrl(String url) {
		if (url == null) return false;
		String lowerUrl = url.toLowerCase(Locale.ROOT);
		return lowerUrl.startsWith("http://") || 
		       lowerUrl.startsWith("https://") || 
		       lowerUrl.startsWith("data:");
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
}
