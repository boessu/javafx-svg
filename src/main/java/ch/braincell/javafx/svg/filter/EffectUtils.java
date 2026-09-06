package ch.braincell.javafx.svg.filter;

import java.util.logging.Logger;

import javafx.scene.effect.Blend;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.ColorInput;
import javafx.scene.effect.DisplacementMap;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.InnerShadow;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.effect.Reflection;
import javafx.scene.effect.SepiaTone;

/**
 * Utility class for handling JavaFX Effects, specifically for deep cloning 
 * effect chains to avoid shared state between different Nodes.
 * 
 * @author boessu
 * @since 1.0
 */
class EffectUtils {

    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = Logger.getLogger(EffectUtils.class.getName());

    /**
     * Creates a deep copy of the given effect.
     * This is necessary because JavaFX Effect instances cannot be shared 
     * reliably between multiple nodes if they require node-specific adjustments.
     *
     * @param original The effect to clone.
     * @return A new instance of the effect with the same parameters, or null if input was null.
     */
    static Effect clone(Effect original) {
        if (original == null) {
            return null;
        }

        return switch (original) {
            case GaussianBlur g -> {
                GaussianBlur copy = new GaussianBlur(g.getRadius());
                copy.setInput(clone(g.getInput()));
                yield copy;
            }
            case DropShadow d -> {
                DropShadow copy = new DropShadow(d.getRadius(), d.getOffsetX(), d.getOffsetY(), d.getColor());
                copy.setInput(clone(d.getInput()));
                copy.setSpread(d.getSpread());
                yield copy;
            }
            case Blend b -> {
                Blend copy = new Blend(b.getMode());
                copy.setBottomInput(clone(b.getBottomInput()));
                copy.setTopInput(clone(b.getTopInput()));
                copy.setOpacity(b.getOpacity());
                yield copy;
            }
            case ColorAdjust c -> {
                ColorAdjust copy = new ColorAdjust();
                copy.setHue(c.getHue());
                copy.setSaturation(c.getSaturation());
                copy.setBrightness(c.getBrightness());
                copy.setContrast(c.getContrast());
                copy.setInput(clone(c.getInput()));
                yield copy;
            }
            case ColorInput ci -> {
                ColorInput copy = new ColorInput();
                copy.setPaint(ci.getPaint());
                copy.setX(ci.getX());
                copy.setY(ci.getY());
                copy.setWidth(ci.getWidth());
                copy.setHeight(ci.getHeight());
                yield copy;
            }
            case Lighting l -> {
                Lighting copy = new Lighting();
                copy.setLight(cloneLight(l.getLight()));
                copy.setSurfaceScale(l.getSurfaceScale());
                copy.setDiffuseConstant(l.getDiffuseConstant());
                copy.setSpecularConstant(l.getSpecularConstant());
                copy.setSpecularExponent(l.getSpecularExponent());
                copy.setContentInput(clone(l.getContentInput()));
                copy.setBumpInput(clone(l.getBumpInput()));
                yield copy;
            }
            case DisplacementMap dm -> {
                DisplacementMap copy = new DisplacementMap();
                copy.setScaleX(dm.getScaleX());
                copy.setScaleY(dm.getScaleY());
                copy.setOffsetX(dm.getOffsetX());
                copy.setOffsetY(dm.getOffsetY());
                copy.setMapData(dm.getMapData()); // MapData is usually reusable
                copy.setInput(clone(dm.getInput()));
                yield copy;
            }
            case Bloom bl -> {
                Bloom copy = new Bloom(bl.getThreshold());
                copy.setInput(clone(bl.getInput()));
                yield copy;
            }
            case SepiaTone s -> {
                SepiaTone copy = new SepiaTone(s.getLevel());
                copy.setInput(clone(s.getInput()));
                yield copy;
            }
            case InnerShadow is -> {
                InnerShadow copy = new InnerShadow(is.getRadius(), is.getOffsetX(), is.getOffsetY(), is.getColor());
                copy.setInput(clone(is.getInput()));
                copy.setChoke(is.getChoke());
                yield copy;
            }
            case Reflection r -> {
                Reflection copy = new Reflection();
                copy.setTopOffset(r.getTopOffset());
                copy.setTopOpacity(r.getTopOpacity());
                copy.setBottomOpacity(r.getBottomOpacity());
                copy.setFraction(r.getFraction());
                copy.setInput(clone(r.getInput()));
                yield copy;
            }
            default -> {
                LOGGER.warning("Effect type " + original.getClass().getName() + " is not explicitly supported for cloning.");
                yield original; // Fallback to original if unknown, though not ideal
            }
        };
    }

    /**
     * Clones the Light source used in Lighting effects.
     */
    private static Light cloneLight(Light light) {
        if (light == null) return null;

        return switch (light) {
            case Light.Distant d -> {
                Light.Distant copy = new Light.Distant();
                copy.setAzimuth(d.getAzimuth());
                copy.setElevation(d.getElevation());
                copy.setColor(d.getColor());
                yield copy;
            }
            case Light.Spot s -> {
                Light.Spot copy = new Light.Spot();
                copy.setX(s.getX());
                copy.setY(s.getY());
                copy.setZ(s.getZ());
                copy.setPointsAtX(s.getPointsAtX());
                copy.setPointsAtY(s.getPointsAtY());
                copy.setPointsAtZ(s.getPointsAtZ());
                copy.setSpecularExponent(s.getSpecularExponent());
                copy.setColor(s.getColor());
                yield copy;
            }
            case Light.Point p -> {
                Light.Point copy = new Light.Point();
                copy.setX(p.getX());
                copy.setY(p.getY());
                copy.setZ(p.getZ());
                copy.setColor(p.getColor());
                yield copy;
            }
            default -> light;
        };
    }
}