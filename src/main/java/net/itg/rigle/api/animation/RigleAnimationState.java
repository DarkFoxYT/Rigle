package net.itg.rigle.api.animation;

import net.minecraft.util.Identifier;

public record RigleAnimationState(
    Identifier animationId,
    RigleAnimationCategory category,
    float elapsedSeconds,
    float lengthSeconds,
    float currentWeight,
    RiglePlaySettings settings,
    boolean stopping
) {
    public float progress() {
        if (this.lengthSeconds <= 0.0F) {
            return 1.0F;
        }

        return Math.min(1.0F, this.elapsedSeconds / this.lengthSeconds);
    }
}
