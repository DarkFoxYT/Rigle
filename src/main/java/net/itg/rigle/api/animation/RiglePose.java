package net.itg.rigle.api.animation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.joml.Vector3f;

public final class RiglePose {
    private final Map<String, RiglePoseBoneResult> bones = new HashMap<>();
    private float vanillaBlockWeight;

    public void accumulate(String boneName, Vector3f rotationDegrees, Vector3f position, float weight, boolean overrideVanilla) {
        if (boneName == null || boneName.isBlank()) {
            return;
        }

        this.bones.computeIfAbsent(boneName, key -> new RiglePoseBoneResult())
            .accumulate(rotationDegrees, position, weight, overrideVanilla);
    }

    public Map<String, RiglePoseBoneResult> bones() {
        return Collections.unmodifiableMap(this.bones);
    }

    public void markVanillaBlocked(float weight) {
        this.vanillaBlockWeight = Math.max(this.vanillaBlockWeight, weight);
    }

    public float vanillaBlockWeight() {
        return this.vanillaBlockWeight;
    }

    public boolean isEmpty() {
        return this.bones.isEmpty() && this.vanillaBlockWeight <= 0.0F;
    }
}
