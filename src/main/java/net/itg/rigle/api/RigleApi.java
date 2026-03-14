package net.itg.rigle.api;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.itg.rigle.api.animation.RigleAnimation;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleAnimationState;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.api.animation.RiglePlaySettings;
import net.itg.rigle.api.animation.RiglePose;
import net.itg.rigle.loader.RigleAnimationFileLoader;
import net.itg.rigle.loader.RigleAnimationFormat;
import net.itg.rigle.network.RigleNetworking;
import net.itg.rigle.runtime.RigleAnimationRegistry;
import net.itg.rigle.runtime.RigleComponentProvider;
import net.itg.rigle.runtime.RiglePlayerAnimationComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class RigleApi {
    private RigleApi() {
    }

    public static RigleAnimation registerAnimation(RigleAnimation animation) {
        return RigleAnimationRegistry.register(animation);
    }

    public static RigleAnimation loadAndRegister(
        Identifier baseId,
        InputStream stream,
        RigleAnimationFormat format,
        RigleAnimationCategory defaultCategory
    ) throws IOException {
        return RigleAnimationFileLoader.loadAndRegister(baseId, stream, format, defaultCategory);
    }

    public static Optional<RigleAnimation> getAnimation(Identifier animationId) {
        return RigleAnimationRegistry.get(animationId);
    }

    public static Collection<Identifier> animationIds() {
        return RigleAnimationRegistry.ids();
    }

    public static RiglePlayerAnimationComponent component(PlayerEntity player) {
        if (player instanceof RigleComponentProvider provider) {
            return provider.rigle$getAnimationComponent();
        }

        throw new IllegalStateException("Player does not expose a Rigle animation component: " + player.getClass().getName());
    }

    public static boolean play(PlayerEntity player, Identifier animationId) {
        return play(player, new RiglePlayRequest(animationId, RiglePlaySettings.defaults(RigleAnimationCategory.BOTH)));
    }

    public static boolean play(PlayerEntity player, RiglePlayRequest request) {
        boolean played = component(player).play(request);

        if (played && player instanceof ServerPlayerEntity serverPlayer) {
            RigleNetworking.broadcastAnimationStarted(serverPlayer, request);
        }

        return played;
    }

    public static void stop(PlayerEntity player, RigleAnimationCategory category) {
        component(player).stop(category);

        if (player instanceof ServerPlayerEntity serverPlayer) {
            RigleNetworking.broadcastAnimationStopped(serverPlayer, Optional.empty(), category);
        }
    }

    public static void stop(PlayerEntity player, Identifier animationId, RigleAnimationCategory category) {
        component(player).stopAnimation(animationId, category);

        if (player instanceof ServerPlayerEntity serverPlayer) {
            RigleNetworking.broadcastAnimationStopped(serverPlayer, Optional.of(animationId), category);
        }
    }

    public static boolean isPlaying(PlayerEntity player, Identifier animationId) {
        return component(player).isPlaying(animationId);
    }

    public static boolean isPlaying(PlayerEntity player, Identifier animationId, RigleAnimationCategory category) {
        return component(player).isPlaying(animationId, category);
    }

    public static RiglePose samplePose(PlayerEntity player, RigleAnimationCategory category) {
        return component(player).samplePose(category);
    }

    public static List<RigleAnimationState> snapshot(PlayerEntity player) {
        return component(player).snapshot();
    }
}
