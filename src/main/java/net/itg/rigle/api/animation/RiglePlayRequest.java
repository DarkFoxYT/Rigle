package net.itg.rigle.api.animation;

import net.minecraft.util.Identifier;

public record RiglePlayRequest(Identifier animationId, RiglePlaySettings settings) {
    public RiglePlayRequest {
        if (animationId == null) {
            throw new IllegalArgumentException("animationId cannot be null");
        }

        settings = settings == null ? RiglePlaySettings.defaults(RigleAnimationCategory.BOTH) : settings;
    }

    public RiglePlayRequest forCategory(RigleAnimationCategory category) {
        return new RiglePlayRequest(this.animationId, this.settings.toBuilder().category(category).build());
    }
}
