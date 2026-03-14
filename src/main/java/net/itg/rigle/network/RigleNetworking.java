package net.itg.rigle.network;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.itg.rigle.api.RigleApi;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.network.payload.RigleAnimationRequestPayload;
import net.itg.rigle.network.payload.RigleAnimationStartPayload;
import net.itg.rigle.network.payload.RigleAnimationStopPayload;
import net.itg.rigle.network.payload.RigleAnimationStopRequestPayload;
import net.itg.rigle.network.payload.RigleAnimationSyncPayload;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class RigleNetworking {
    private RigleNetworking() {
    }

    public static void registerCommon() {
        PayloadTypeRegistry.playS2C().register(RigleAnimationStartPayload.ID, RigleAnimationStartPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RigleAnimationStopPayload.ID, RigleAnimationStopPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RigleAnimationSyncPayload.ID, RigleAnimationSyncPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RigleAnimationRequestPayload.ID, RigleAnimationRequestPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RigleAnimationStopRequestPayload.ID, RigleAnimationStopRequestPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(RigleAnimationRequestPayload.ID, (payload, context) -> {
            if (RigleApi.getAnimation(payload.animationId()).isPresent()) {
                RigleApi.play(context.player(), payload.toPlayRequest());
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(RigleAnimationStopRequestPayload.ID, (payload, context) -> payload.animationId().ifPresentOrElse(
            animationId -> RigleApi.stop(context.player(), animationId, payload.category()),
            () -> RigleApi.stop(context.player(), payload.category())
        ));
    }

    public static void broadcastAnimationStarted(ServerPlayerEntity player, RiglePlayRequest request) {
        broadcastToTrackingAndSelf(player, new RigleAnimationStartPayload(player.getUuid(), request.animationId(), request.settings()));
    }

    public static void broadcastAnimationStopped(ServerPlayerEntity player, Optional<Identifier> animationId, RigleAnimationCategory category) {
        broadcastToTrackingAndSelf(player, new RigleAnimationStopPayload(player.getUuid(), animationId, category));
    }

    public static void broadcastSync(ServerPlayerEntity player) {
        broadcastToTrackingAndSelf(player, buildSyncPayload(player));
    }

    public static void syncPlayerTo(ServerPlayerEntity subject, ServerPlayerEntity receiver) {
        sendIfPossible(receiver, buildSyncPayload(subject));
    }

    private static RigleAnimationSyncPayload buildSyncPayload(ServerPlayerEntity player) {
        return new RigleAnimationSyncPayload(
            player.getUuid(),
            RigleApi.component(player).topAnimationId(RigleAnimationCategory.THIRD_PERSON),
            RigleApi.component(player).topAnimationId(RigleAnimationCategory.FIRST_PERSON)
        );
    }

    private static void broadcastToTrackingAndSelf(ServerPlayerEntity player, CustomPayload payload) {
        Set<ServerPlayerEntity> recipients = new HashSet<>(PlayerLookup.tracking(player));
        recipients.add(player);

        for (ServerPlayerEntity recipient : recipients) {
            sendIfPossible(recipient, payload);
        }
    }

    private static void sendIfPossible(ServerPlayerEntity recipient, CustomPayload payload) {
        if (ServerPlayNetworking.canSend(recipient, payload.getId())) {
            ServerPlayNetworking.send(recipient, payload);
        }
    }
}
