package net.itg.rigle.api.animation;

import org.joml.Vector3f;

public final class RigleBoneTrack {
    private final String boneName;
    private final RigleKeyframeTrack rotationTrack;
    private final RigleKeyframeTrack positionTrack;

    public RigleBoneTrack(String boneName, RigleKeyframeTrack rotationTrack, RigleKeyframeTrack positionTrack) {
        this.boneName = boneName;
        this.rotationTrack = rotationTrack == null ? RigleKeyframeTrack.empty() : rotationTrack;
        this.positionTrack = positionTrack == null ? RigleKeyframeTrack.empty() : positionTrack;
    }

    public String boneName() {
        return this.boneName;
    }

    public RigleKeyframeTrack rotationTrack() {
        return this.rotationTrack;
    }

    public RigleKeyframeTrack positionTrack() {
        return this.positionTrack;
    }

    public RigleBonePose sample(float timeSeconds) {
        Vector3f rotation = this.rotationTrack.sample(timeSeconds);
        Vector3f position = this.positionTrack.sample(timeSeconds);
        return new RigleBonePose(rotation, position);
    }
}
