package net.itg.rigle.api.animation;

import org.jetbrains.annotations.Nullable;

public final class RigleAnimationInstance {
    private final RigleAnimation animation;
    private final RiglePlaySettings settings;
    private float elapsedSeconds;
    private float stopElapsedSeconds;
    private boolean stopping;

    public RigleAnimationInstance(RigleAnimation animation, RiglePlaySettings settings) {
        this.animation = animation;
        this.settings = settings;
    }

    public RigleAnimation animation() {
        return this.animation;
    }

    public RiglePlaySettings settings() {
        return this.settings;
    }

    public float elapsedSeconds() {
        return this.elapsedSeconds;
    }

    public void setElapsedSeconds(float elapsedSeconds) {
        this.elapsedSeconds = Math.max(0.0F, elapsedSeconds);
    }

    public boolean stopping() {
        return this.stopping;
    }

    public void startStopping() {
        if (this.stopping) {
            return;
        }

        this.stopping = true;
        this.stopElapsedSeconds = 0.0F;
    }

    public void tick(float deltaSeconds) {
        float speed = this.settings.speedMultiplier();
        this.elapsedSeconds += deltaSeconds * speed;

        if (!this.stopping && this.animation.lengthSeconds() > 0.0F) {
            if (this.settings.loopMode() == RigleLoopMode.PLAY_ONCE && this.elapsedSeconds >= this.animation.lengthSeconds()) {
                this.startStopping();
            } else if (this.settings.loopMode() == RigleLoopMode.HOLD_LAST_FRAME) {
                this.elapsedSeconds = Math.min(this.elapsedSeconds, this.animation.lengthSeconds());
            }
        }

        if (this.stopping) {
            this.stopElapsedSeconds += deltaSeconds;
        }
    }

    public float sampledTimeSeconds() {
        float length = this.animation.lengthSeconds();

        if (length <= 0.0F) {
            return 0.0F;
        }

        if (this.settings.loopMode() == RigleLoopMode.LOOP) {
            return this.elapsedSeconds % length;
        }

        return Math.min(this.elapsedSeconds, length);
    }

    public float currentWeight() {
        float inWeight;

        if (this.settings.blendInSeconds() <= 0.0F) {
            inWeight = 1.0F;
        } else {
            inWeight = Math.min(1.0F, this.elapsedSeconds / this.settings.blendInSeconds());
        }

        float outWeight = 1.0F;

        if (this.stopping) {
            if (this.settings.blendOutSeconds() <= 0.0F) {
                outWeight = 0.0F;
            } else {
                outWeight = 1.0F - Math.min(1.0F, this.stopElapsedSeconds / this.settings.blendOutSeconds());
            }
        }

        return Math.max(0.0F, Math.min(1.0F, inWeight * outWeight));
    }

    public boolean shouldRemove() {
        if (this.stopping && this.currentWeight() <= 0.0F) {
            return true;
        }

        if (this.settings.loopMode().isLooping() || this.settings.loopMode().holdsLastFrame()) {
            return false;
        }

        return this.stopping && this.settings.blendOutSeconds() <= 0.0F;
    }

    public RigleAnimationState toState() {
        return new RigleAnimationState(
            this.animation.id(),
            this.settings.category(),
            this.elapsedSeconds,
            this.animation.lengthSeconds(),
            this.currentWeight(),
            this.settings,
            this.stopping
        );
    }

    @Nullable
    public RigleBonePose sampleBone(String boneName) {
        return this.animation.track(boneName)
            .map(track -> track.sample(this.sampledTimeSeconds()))
            .orElse(null);
    }
}
