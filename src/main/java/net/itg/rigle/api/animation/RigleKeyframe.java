package net.itg.rigle.api.animation;

import org.joml.Vector3f;

public final class RigleKeyframe {
    private final float timeSeconds;
    private final Vector3f value;
    private final RigleInterpolationMode interpolationMode;
    private final RigleEasing easing;

    public RigleKeyframe(float timeSeconds, Vector3f value, RigleInterpolationMode interpolationMode, RigleEasing easing) {
        this.timeSeconds = Math.max(0.0F, timeSeconds);
        this.value = new Vector3f(value);
        this.interpolationMode = interpolationMode == null ? RigleInterpolationMode.LINEAR : interpolationMode;
        this.easing = easing == null ? RigleEasing.LINEAR : easing;
    }

    public float timeSeconds() {
        return this.timeSeconds;
    }

    public Vector3f value() {
        return new Vector3f(this.value);
    }

    public RigleInterpolationMode interpolationMode() {
        return this.interpolationMode;
    }

    public RigleEasing easing() {
        return this.easing;
    }
}
