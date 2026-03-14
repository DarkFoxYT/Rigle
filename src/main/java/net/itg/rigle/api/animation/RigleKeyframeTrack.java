package net.itg.rigle.api.animation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.itg.rigle.util.RigleMathUtil;
import org.joml.Vector3f;

public final class RigleKeyframeTrack {
    private final List<RigleKeyframe> keyframes;

    public RigleKeyframeTrack(List<RigleKeyframe> keyframes) {
        List<RigleKeyframe> sorted = new ArrayList<>(keyframes);
        sorted.sort(Comparator.comparingDouble(RigleKeyframe::timeSeconds));
        this.keyframes = List.copyOf(sorted);
    }

    public static RigleKeyframeTrack empty() {
        return new RigleKeyframeTrack(List.of());
    }

    public boolean isEmpty() {
        return this.keyframes.isEmpty();
    }

    public Vector3f sample(float timeSeconds) {
        if (this.keyframes.isEmpty()) {
            return new Vector3f();
        }

        if (this.keyframes.size() == 1) {
            return this.keyframes.getFirst().value();
        }

        if (timeSeconds <= this.keyframes.getFirst().timeSeconds()) {
            return this.keyframes.getFirst().value();
        }

        RigleKeyframe last = this.keyframes.getLast();

        if (timeSeconds >= last.timeSeconds()) {
            return last.value();
        }

        RigleKeyframe left = this.keyframes.getFirst();

        for (int i = 1; i < this.keyframes.size(); i++) {
            RigleKeyframe right = this.keyframes.get(i);

            if (timeSeconds <= right.timeSeconds()) {
                if (right.interpolationMode() == RigleInterpolationMode.STEP) {
                    return left.value();
                }

                float span = right.timeSeconds() - left.timeSeconds();
                float progress = span <= 0.0F ? 0.0F : (timeSeconds - left.timeSeconds()) / span;
                progress = right.easing().apply(progress);

                if (right.interpolationMode() == RigleInterpolationMode.CATMULLROM) {
                    RigleKeyframe previous = i > 1 ? this.keyframes.get(i - 2) : left;
                    RigleKeyframe next = i + 1 < this.keyframes.size() ? this.keyframes.get(i + 1) : right;
                    return RigleMathUtil.catmullRom(previous.value(), left.value(), right.value(), next.value(), progress);
                }

                return left.value().lerp(right.value(), progress);
            }

            left = right;
        }

        return last.value();
    }
}
