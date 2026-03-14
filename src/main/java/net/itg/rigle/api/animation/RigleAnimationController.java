package net.itg.rigle.api.animation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.itg.rigle.runtime.RigleAnimationRegistry;
import net.minecraft.util.Identifier;

public final class RigleAnimationController {
    private final EnumMap<RigleAnimationCategory, ChannelState> channels = new EnumMap<>(RigleAnimationCategory.class);

    public RigleAnimationController() {
        this.channels.put(RigleAnimationCategory.THIRD_PERSON, new ChannelState());
        this.channels.put(RigleAnimationCategory.FIRST_PERSON, new ChannelState());
    }

    public boolean play(RiglePlayRequest request) {
        Optional<RigleAnimation> animationOptional = RigleAnimationRegistry.get(request.animationId());

        if (animationOptional.isEmpty()) {
            return false;
        }

        RigleAnimation animation = animationOptional.get();
        boolean playedAtLeastOne = false;

        for (RigleAnimationCategory category : request.settings().category().expand()) {
            if (!animation.supports(category)) {
                continue;
            }

            RiglePlayRequest singleCategoryRequest = request.forCategory(category);
            if (playInCategory(animation, singleCategoryRequest)) {
                playedAtLeastOne = true;
            }
        }

        return playedAtLeastOne;
    }

    private boolean playInCategory(RigleAnimation animation, RiglePlayRequest request) {
        ChannelState state = this.channels.get(request.settings().category());

        if (state == null) {
            return false;
        }

        RigleAnimationInstance top = state.peekTop();

        if (top != null && isBlockedByPriority(top, request.settings())) {
            if (request.settings().queueIfBlocked()) {
                state.queue(request);
            }

            return false;
        }

        state.beginReplacement();

        RiglePlaySettings effectiveSettings = request.settings().toBuilder()
            .loopMode(resolveLoopMode(animation, request.settings()))
            .firstPersonTarget(resolveFirstPersonTarget(animation, request.settings()))
            .build();

        state.push(new RigleAnimationInstance(animation, effectiveSettings));
        return true;
    }

    private static RigleLoopMode resolveLoopMode(RigleAnimation animation, RiglePlaySettings settings) {
        if (settings.loopMode() == RigleLoopMode.USE_ANIMATION_DEFAULT) {
            return animation.loopMode();
        }

        return settings.loopMode();
    }

    private static RigleFirstPersonTarget resolveFirstPersonTarget(RigleAnimation animation, RiglePlaySettings settings) {
        if (settings.firstPersonTarget() == RigleFirstPersonTarget.USE_ANIMATION_DEFAULT) {
            return animation.firstPersonTarget();
        }

        return settings.firstPersonTarget();
    }

    private static boolean isBlockedByPriority(RigleAnimationInstance top, RiglePlaySettings incoming) {
        if (incoming.priority() < top.settings().priority()) {
            return true;
        }

        return incoming.priority() == top.settings().priority() && !incoming.canInterrupt();
    }

    public void tick(float deltaSeconds) {
        for (ChannelState channel : this.channels.values()) {
            channel.tick(deltaSeconds);
        }
    }

    public RiglePose samplePose(RigleAnimationCategory category) {
        RiglePose pose = new RiglePose();
        ChannelState channel = this.channels.get(category);

        if (channel == null) {
            return pose;
        }

        for (RigleAnimationInstance instance : channel.active()) {
            float weight = instance.currentWeight();

            if (weight <= 0.0F) {
                continue;
            }

            if (instance.settings().blockVanillaAnimations()) {
                pose.markVanillaBlocked(weight);
            }

            for (RigleBoneTrack track : instance.animation().boneTracks().values()) {
                RigleBonePose sampled = track.sample(instance.sampledTimeSeconds());
                pose.accumulate(
                    track.boneName(),
                    sampled.rotationDegrees(),
                    sampled.position(),
                    weight,
                    instance.settings().overrideVanillaMovement()
                );
            }
        }

        return pose;
    }

    public boolean isPlaying(Identifier animationId) {
        return this.channels.values().stream()
            .flatMap(channel -> channel.active().stream())
            .anyMatch(instance -> instance.animation().id().equals(animationId) && !instance.stopping());
    }

    public boolean isPlaying(Identifier animationId, RigleAnimationCategory category) {
        if (category == RigleAnimationCategory.BOTH) {
            return isPlaying(animationId, RigleAnimationCategory.THIRD_PERSON)
                || isPlaying(animationId, RigleAnimationCategory.FIRST_PERSON);
        }

        ChannelState channel = this.channels.get(category);

        if (channel == null) {
            return false;
        }

        return channel.active().stream().anyMatch(instance -> instance.animation().id().equals(animationId) && !instance.stopping());
    }

    public void stop(RigleAnimationCategory category) {
        if (category == RigleAnimationCategory.BOTH) {
            stop(RigleAnimationCategory.THIRD_PERSON);
            stop(RigleAnimationCategory.FIRST_PERSON);
            return;
        }

        ChannelState channel = this.channels.get(category);

        if (channel != null) {
            channel.stopAll();
        }
    }

    public void stopAnimation(Identifier animationId, RigleAnimationCategory category) {
        if (category == RigleAnimationCategory.BOTH) {
            stopAnimation(animationId, RigleAnimationCategory.THIRD_PERSON);
            stopAnimation(animationId, RigleAnimationCategory.FIRST_PERSON);
            return;
        }

        ChannelState channel = this.channels.get(category);

        if (channel == null) {
            return;
        }

        for (RigleAnimationInstance instance : channel.active()) {
            if (instance.animation().id().equals(animationId)) {
                instance.startStopping();
            }
        }
    }

    public List<RigleAnimationState> snapshot() {
        List<RigleAnimationState> states = new ArrayList<>();
        this.channels.values().forEach(channel -> channel.active().stream()
            .map(RigleAnimationInstance::toState)
            .forEach(states::add));
        return List.copyOf(states);
    }

    public Optional<Identifier> getTopAnimationId(RigleAnimationCategory category) {
        if (category == RigleAnimationCategory.BOTH) {
            return Optional.empty();
        }

        ChannelState channel = this.channels.get(category);

        if (channel == null || channel.peekTop() == null) {
            return Optional.empty();
        }

        return Optional.of(channel.peekTop().animation().id());
    }

    public void applySyncState(Map<RigleAnimationCategory, Identifier> desiredTopAnimationIds) {
        for (Map.Entry<RigleAnimationCategory, ChannelState> entry : this.channels.entrySet()) {
            RigleAnimationCategory category = entry.getKey();
            ChannelState channel = entry.getValue();
            Identifier desiredId = desiredTopAnimationIds.get(category);
            RigleAnimationInstance current = channel.peekTop();

            if (desiredId == null) {
                channel.stopAll();
                continue;
            }

            if (current != null && current.animation().id().equals(desiredId)) {
                continue;
            }

            RiglePlaySettings settings = RiglePlaySettings.builder(category)
                .priority(0)
                .canInterrupt(true)
                .queueIfBlocked(false)
                .build();

            play(new RiglePlayRequest(desiredId, settings));
        }
    }

    private final class ChannelState {
        private final List<RigleAnimationInstance> active = new ArrayList<>();
        private final ArrayDeque<RiglePlayRequest> queued = new ArrayDeque<>();

        private List<RigleAnimationInstance> active() {
            return this.active;
        }

        private RigleAnimationInstance peekTop() {
            return this.active.isEmpty() ? null : this.active.getLast();
        }

        private void queue(RiglePlayRequest request) {
            this.queued.addLast(request);
        }

        private void push(RigleAnimationInstance instance) {
            this.active.add(instance);
        }

        private void beginReplacement() {
            for (RigleAnimationInstance instance : this.active) {
                instance.startStopping();
            }
        }

        private void stopAll() {
            for (RigleAnimationInstance instance : this.active) {
                instance.startStopping();
            }
        }

        private void tick(float deltaSeconds) {
            for (RigleAnimationInstance instance : this.active) {
                instance.tick(deltaSeconds);
            }

            this.active.removeIf(RigleAnimationInstance::shouldRemove);
            pullQueueIfNeeded();
        }

        private void pullQueueIfNeeded() {
            if (!this.active.isEmpty() || this.queued.isEmpty()) {
                return;
            }

            RiglePlayRequest next = this.queued.pollFirst();
            if (next != null) {
                RigleAnimationController.this.play(next);
            }
        }
    }
}
