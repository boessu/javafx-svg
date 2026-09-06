package ch.braincell.javafx.svg.element;

import java.util.Map;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.text.Text;

/**
 * SVG element converter for the {@code <text>} element. This class handles the
 * conversion of SVG text attributes into a JavaFX {@link javafx.scene.Group}
 * holding one {@link javafx.scene.text.Text} node per text run.
 *
 * <p>
 * A {@code <text>} element may mix character data with {@code <tspan>}
 * children, each carrying its own position and styling. Since
 * {@link javafx.scene.text.Text} is a leaf node and cannot hold children, every
 * run becomes a sibling node inside this group. The positioning attributes
 * {@code x} and {@code y} are therefore not applied here; they seed the layout
 * performed once the element is complete.
 * </p>
 *
 * <p>
 * Presentation attributes such as {@code fill} or {@code font-size} are not
 * applied to the group either. They reach the individual runs through the
 * normal SVG inheritance handled by the style stack.
 * </p>
 *
 * Example usage in SVG:
 *
 * <pre>
 * &lt;text x="10" y="20" font-family="Arial" fill="black"&gt;Hello &lt;tspan fill="red"&gt;World&lt;/tspan&gt;&lt;/text&gt;
 * </pre>
 *
 * @author boessu
 * @since 1.0
 */
public class SVGText extends SVGNode<Group> {

	/** Builds the run of a definition; the loader uses its own instance. */
	private static final SVGTspan RUN = new SVGTspan();

	/**
	 * Default constructor for creating an SVG text element converter. Initializes
	 * the converter with the tag name "text".
	 */
	public SVGText() {
		super("text");
	}

	/**
	 * Creates the JavaFX {@link Group} that collects the runs of this element.
	 *
	 * @param attributes Map containing SVG element attributes
	 * @return A new {@link Group} that the text runs are added to
	 */
	@Override
	protected Group create(Map<String, String> attributes) {
		return new Group();
	}

	/**
	 * Builds the single text run of a {@code <text>} definition that is inflated by
	 * a {@code <use>} element.
	 * <p>
	 * The regular parsing path never gets here: the loader collects the runs of a
	 * {@code <text>} element itself, because only it can see the {@code <tspan>}
	 * children and the character data between them. A definition, in contrast, is
	 * replayed from stored attributes and one string.
	 * </p>
	 *
	 * @param node       The group created by {@link #create(Map)}
	 * @param text       The text content to be displayed
	 * @param attributes The attributes of the {@code <text>} element
	 */
	@Override
	public void end(Node node, String text, Map<String, String> attributes) {
		if (!(node instanceof Group group) || text == null || text.isBlank())
			return;
		Text run = RUN.begin(attributes);
		run.setText(text.strip());
		run.setX(x.get(attributes, 0.0));
		run.setY(y.get(attributes, 0.0));
		group.getChildren().add(run);
	}

	/**
	 * Returns the class type of the JavaFX node created by this converter.
	 * 
	 * @return The {@link Class} object representing {@link Group}
	 */
	@Override
	public Class<Group> getType() {
		return Group.class;
	}
}
