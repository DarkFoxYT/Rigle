package net.itg.rigle.runtime;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.itg.rigle.RigleMod;
import net.itg.rigle.client.api.RigleClientApi;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleAnimationCondition;
import net.itg.rigle.api.animation.RigleAnimationState;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.api.animation.RiglePose;
import net.itg.rigle.network.payload.RigleAnimationStartPayload;
import net.itg.rigle.network.payload.RigleAnimationStopPayload;
import net.itg.rigle.network.payload.RigleAnimationSyncPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

public final class RigleClientRuntime {
    private static final float TICK_DELTA_SECONDS = 1.0F / 20.0F;

    private RigleClientRuntime() {
    }

    public static void onClientTick(MinecraftClient client) {
        if (client.world == null) {
            return;
        }

        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            RiglePlayerAnimationComponent component = componentFor(player);
            component.tick(TICK_DELTA_SECONDS);
        }

        if (client.player != null) {
            evaluateConditions(client.player, componentFor(client.player));
        }
    }

    private static void evaluateConditions(AbstractClientPlayerEntity player, RiglePlayerAnimationComponent component) {
        for (RigleAnimationCondition condition : RigleConditionRegistry.all()) {
            try {
                boolean shouldPlay = condition.shouldPlay(player, component);
                RiglePlayRequest request = condition.playRequest(player);
                boolean active = component.isPlaying(request.animationId(), request.settings().category());

                if (shouldPlay) {
                    if (!active) {
                        component.play(request);

                        if (condition.syncToServer()) {
                            RigleClientApi.requestPlaySynced(request.animationId(), request.settings());
                        }
                    }
                } else if (condition.stopWhenFalse() && active) {
                    component.stopAnimation(request.animationId(), request.settings().category());

                    if (condition.syncToServer()) {
                        RigleClientApi.requestStopSynced(request.animationId(), request.settings().category());
                    }
                }
            } catch (Exception exception) {
                logMalformedCondition(condition, exception);
            }
        }
    }

    public static RiglePlayerAnimationComponent componentFor(PlayerEntity player) {
        if (!(player instanceof RigleComponentProvider provider)) {
            throw new IllegalStateException("Player does not expose Rigle component: " + player.getClass().getName());
        }

        return provider.rigle$getAnimationComponent();
    }

    public static boolean play(AbstractClientPlayerEntity player, RiglePlayRequest request) {
        return componentFor(player).play(request);
    }

    public static void stop(AbstractClientPlayerEntity player, RigleAnimationCategory category) {
        componentFor(player).stop(category);
    }

    public static boolean isPlaying(AbstractClientPlayerEntity player, Identifier animationId) {
        return componentFor(player).isPlaying(animationId);
    }

    public static List<RigleAnimationState> snapshot(AbstractClientPlayerEntity player) {
        return componentFor(player).snapshot();
    }

    public static RiglePose samplePose(AbstractClientPlayerEntity player, RigleAnimationCategory category) {
        return componentFor(player).samplePose(category);
    }

    public static void clear() {
        // Components are attached to player instances, so swapping worlds naturally clears state.
    }

    public static void handleStartPayload(RigleAnimationStartPayload payload) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null) {
            return;
        }

        PlayerEntity entity = client.world.getPlayerByUuid(payload.playerUuid());

        if (!(entity instanceof AbstractClientPlayerEntity player)) {
            return;
        }

        RiglePlayRequest request = payload.toPlayRequest();

        if (componentFor(player).isPlaying(request.animationId(), request.settings().category())) {
            return;
        }

        componentFor(player).play(request);
    }

    public static void handleStopPayload(RigleAnimationStopPayload payload) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null) {
            return;
        }

        PlayerEntity entity = client.world.getPlayerByUuid(payload.playerUuid());

        if (!(entity instanceof AbstractClientPlayerEntity player)) {
            return;
        }

        RiglePlayerAnimationComponent component = componentFor(player);
        payload.animationId().ifPresentOrElse(
            id -> component.stopAnimation(id, payload.category()),
            () -> component.stop(payload.category())
        );
    }

    public static void handleSyncPayload(RigleAnimationSyncPayload payload) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null) {
            return;
        }

        PlayerEntity entity = client.world.getPlayerByUuid(payload.playerUuid());

        if (!(entity instanceof AbstractClientPlayerEntity player)) {
            return;
        }

        Map<RigleAnimationCategory, Identifier> desired = new java.util.EnumMap<>(RigleAnimationCategory.class);
        payload.thirdPersonAnimationId().ifPresent(id -> desired.put(RigleAnimationCategory.THIRD_PERSON, id));
        payload.firstPersonAnimationId().ifPresent(id -> desired.put(RigleAnimationCategory.FIRST_PERSON, id));
        componentFor(player).controller().applySyncState(desired);
    }

    public static Optional<Identifier> topAnimationId(AbstractClientPlayerEntity player, RigleAnimationCategory category) {
        return componentFor(player).controller().getTopAnimationId(category);
    }

    public static void logMalformedCondition(RigleAnimationCondition condition, Exception exception) {
        RigleMod.LOGGER.warn("Rigle condition {} threw during evaluation", condition.id(), exception);
    }
}
