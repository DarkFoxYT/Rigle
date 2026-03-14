package net.itg.rigle.api.animation;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;

public final class RigleAnimation {
    private final Identifier id;
    private final String sourceName;
    private final float lengthSeconds;
    private final Map<String, RigleBoneTrack> boneTracks;
    private final RigleAnimationCategory category;
    private final RigleLoopMode loopMode;
    private final RigleFirstPersonTarget firstPersonTarget;

    public RigleAnimation(
        Identifier id,
        String sourceName,
        float lengthSeconds,
        Map<String, RigleBoneTrack> boneTracks,
        RigleAnimationCategory category,
        RigleLoopMode loopMode,
        RigleFirstPersonTarget firstPersonTarget
    ) {
        this.id = id;
        this.sourceName = sourceName;
        this.lengthSeconds = Math.max(lengthSeconds, 0.0F);
        this.boneTracks = Collections.unmodifiableMap(new HashMap<>(boneTracks));
        this.category = category == null ? RigleAnimationCategory.THIRD_PERSON : category;
        this.loopMode = loopMode == null ? RigleLoopMode.PLAY_ONCE : loopMode;
        this.firstPersonTarget = firstPersonTarget == null ? RigleFirstPersonTarget.ARMS_AND_ITEM : firstPersonTarget;
    }

    public Identifier id() {
        return this.id;
    }

    public String sourceName() {
        return this.sourceName;
    }

    public float lengthSeconds() {
        return this.lengthSeconds;
    }

    public RigleAnimationCategory category() {
        return this.category;
    }

    public RigleLoopMode loopMode() {
        return this.loopMode;
    }

    public RigleFirstPersonTarget firstPersonTarget() {
        return this.firstPersonTarget;
    }

    public Map<String, RigleBoneTrack> boneTracks() {
        return this.boneTracks;
    }

    public Optional<RigleBoneTrack> track(String boneName) {
        return Optional.ofNullable(this.boneTracks.get(boneName));
    }

    public boolean supports(RigleAnimationCategory target) {
        return this.category.matches(target);
    }
}
