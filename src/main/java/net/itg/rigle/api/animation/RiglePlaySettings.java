package net.itg.rigle.api.animation;

public record RiglePlaySettings(
    RigleAnimationCategory category,
    RigleLoopMode loopMode,
    float speedMultiplier,
    float blendInSeconds,
    float blendOutSeconds,
    int priority,
    boolean canInterrupt,
    boolean overrideVanillaMovement,
    boolean queueIfBlocked,
    RigleFirstPersonTarget firstPersonTarget
) {
    public RiglePlaySettings {
        category = category == null ? RigleAnimationCategory.THIRD_PERSON : category;
        loopMode = loopMode == null ? RigleLoopMode.USE_ANIMATION_DEFAULT : loopMode;
        speedMultiplier = speedMultiplier <= 0.0F ? 1.0F : speedMultiplier;
        blendInSeconds = Math.max(0.0F, blendInSeconds);
        blendOutSeconds = Math.max(0.0F, blendOutSeconds);
        firstPersonTarget = firstPersonTarget == null ? RigleFirstPersonTarget.USE_ANIMATION_DEFAULT : firstPersonTarget;
    }

    public static RiglePlaySettings defaults(RigleAnimationCategory category) {
        return builder(category).build();
    }

    public static Builder builder(RigleAnimationCategory category) {
        return new Builder(category);
    }

    public boolean blockVanillaAnimations() {
        return this.overrideVanillaMovement;
    }

    public Builder toBuilder() {
        return new Builder(this.category)
            .loopMode(this.loopMode)
            .speedMultiplier(this.speedMultiplier)
            .blendInSeconds(this.blendInSeconds)
            .blendOutSeconds(this.blendOutSeconds)
            .priority(this.priority)
            .canInterrupt(this.canInterrupt)
            .overrideVanillaMovement(this.overrideVanillaMovement)
            .queueIfBlocked(this.queueIfBlocked)
            .firstPersonTarget(this.firstPersonTarget);
    }

    public static final class Builder {
        private RigleAnimationCategory category;
        private RigleLoopMode loopMode = RigleLoopMode.USE_ANIMATION_DEFAULT;
        private float speedMultiplier = 1.0F;
        private float blendInSeconds = 0.08F;
        private float blendOutSeconds = 0.08F;
        private int priority = 0;
        private boolean canInterrupt = true;
        private boolean overrideVanillaMovement = false;
        private boolean queueIfBlocked = true;
        private RigleFirstPersonTarget firstPersonTarget = RigleFirstPersonTarget.USE_ANIMATION_DEFAULT;

        private Builder(RigleAnimationCategory category) {
            this.category = category == null ? RigleAnimationCategory.THIRD_PERSON : category;
        }

        public Builder category(RigleAnimationCategory category) {
            this.category = category;
            return this;
        }

        public Builder loopMode(RigleLoopMode loopMode) {
            this.loopMode = loopMode;
            return this;
        }

        public Builder speedMultiplier(float speedMultiplier) {
            this.speedMultiplier = speedMultiplier;
            return this;
        }

        public Builder blendInSeconds(float blendInSeconds) {
            this.blendInSeconds = blendInSeconds;
            return this;
        }

        public Builder blendOutSeconds(float blendOutSeconds) {
            this.blendOutSeconds = blendOutSeconds;
            return this;
        }

        public Builder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public Builder canInterrupt(boolean canInterrupt) {
            this.canInterrupt = canInterrupt;
            return this;
        }

        public Builder overrideVanillaMovement(boolean overrideVanillaMovement) {
            this.overrideVanillaMovement = overrideVanillaMovement;
            return this;
        }

        public Builder blockVanillaAnimations(boolean blockVanillaAnimations) {
            return this.overrideVanillaMovement(blockVanillaAnimations);
        }

        public Builder queueIfBlocked(boolean queueIfBlocked) {
            this.queueIfBlocked = queueIfBlocked;
            return this;
        }

        public Builder firstPersonTarget(RigleFirstPersonTarget firstPersonTarget) {
            this.firstPersonTarget = firstPersonTarget;
            return this;
        }

        public RiglePlaySettings build() {
            return new RiglePlaySettings(
                this.category,
                this.loopMode,
                this.speedMultiplier,
                this.blendInSeconds,
                this.blendOutSeconds,
                this.priority,
                this.canInterrupt,
                this.overrideVanillaMovement,
                this.queueIfBlocked,
                this.firstPersonTarget
            );
        }
    }
}
