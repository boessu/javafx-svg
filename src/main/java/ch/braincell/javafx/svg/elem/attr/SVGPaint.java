package ch.braincell.javafx.svg.elem.attr;

import java.util.function.Function;
import java.util.regex.Pattern;

import ch.braincell.javafx.svg.loader.SVGLoader;
import javafx.scene.paint.Paint;

public class SVGPaint extends SVGFunctionAttribute<Paint> {
	private final static Pattern urlPattern = Pattern.compile("url\\(#([_a-zA-Z0-9\\-\\.]+)\\)");

	public SVGPaint(String qName) {
		super(qName, toPaint);
	}

	public static final Function<String, Paint> toPaint = paintString -> {
		if (urlPattern.matcher(paintString).matches()) {
			// cut out "id" in url(#id)
			return Paint.valueOf(SVGLoader.getPaintServer(paintString.substring(5, paintString.length() - 1)));
		}
		return Paint.valueOf(paintString);
	};
}
