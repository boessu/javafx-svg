package ch.braincell.javafx.svg.attribute;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Parses SVG attributes containing comma- or whitespace-separated lengths.
 */
public class SVGLengthList extends SVGObject<Collection<Double>> {

    private static final Logger LOGGER = Logger.getLogger(SVGLengthList.class.getName());
        private static final Pattern LENGTH = Pattern.compile(
            "[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?(?:[a-zA-Z%]+)?");

    public SVGLengthList(String qName) {
        super(qName, toDoubleList);
    }

    /**
     * Converts each length in an SVG length list to pixels.
     *
     * @return an immutable list, or an empty list for null or blank input
     */
    public static final Function<String, Collection<Double>> toDoubleList = lengthList -> {
        if (lengthList == null || lengthList.isBlank()) {
            return List.of();
        }

        List<Double> lengths = new ArrayList<>();
        for (String token : lengthList.trim().split("[,\\s]+")) {
            if (!LENGTH.matcher(token).matches()) {
                LOGGER.warning("Invalid SVG length in list: " + token);
                continue;
            }
            Double length = SVGLength.toDouble.apply(token);
            if (length == null || !Double.isFinite(length)) {
                LOGGER.warning("Invalid SVG length in list: " + token);
                continue;
            }
            lengths.add(length);
        }
        return List.copyOf(lengths);
    };
}
