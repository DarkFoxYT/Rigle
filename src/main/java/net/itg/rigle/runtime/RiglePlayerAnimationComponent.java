package net.itg.rigle.runtime;

import java.util.List;
import java.util.Optional;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleAnimationController;
import net.itg.rigle.api.animation.RigleAnimationState;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.api.animation.RiglePose;
import net.minecraft.util.Identifier;

public final class RiglePlayerAnimationComponent {
    private final RigleAnimationController controller = new RigleAnimationController();

    public RigleAnimationController controller() {
        return this.controller;
    }

    public boolean play(RiglePlayRequest request) {
        return this.controller.play(request);
    }

    public void stop(RigleAnimationCategory category) {
        this.controller.stop(category);
    }

    public void stopAnimation(Identifier animationId, RigleAnimationCategory category) {
        this.controller.stopAnimation(animationId, category);
    }

    public boolean isPlaying(Identifier animationId) {
        return this.controller.isPlaying(animationId);
    }

    public boolean isPlaying(Identifier animationId, RigleAnimationCategory category) {
        return this.controller.isPlaying(animationId, category);
    }

    public RiglePose samplePose(RigleAnimationCategory category) {
        return this.controller.samplePose(category);
    }

    public List<RigleAnimationState> snapshot() {
        return this.controller.snapshot();
    }

    public Optional<Identifier> topAnimationId(RigleAnimationCategory category) {
        return this.controller.getTopAnimationId(category);
    }

    public void tick(float deltaSeconds) {
        this.controller.tick(deltaSeconds);
    }
}
