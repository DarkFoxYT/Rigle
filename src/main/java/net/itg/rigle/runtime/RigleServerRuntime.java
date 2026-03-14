package net.itg.rigle.runtime;

import java.util.EnumMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.itg.rigle.api.RigleApi;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.network.RigleNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.util.Identifier;

public final class RigleServerRuntime {
    private static final float TICK_DELTA_SECONDS = 1.0F / 20.0F;

    private RigleServerRuntime() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(RigleServerRuntime::onServerTick);
        ServerPlayConnectionEvents.JOIN.register(RigleServerRuntime::onPlayerJoin);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> RigleServerAnimationBridge.clear(handler.player.getUuid()));
        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) -> {
            if (trackedEntity instanceof ServerPlayerEntity trackedPlayer) {
                RigleNetworking.syncPlayerTo(trackedPlayer, player);
            }
        });
    }

    private static void onServerTick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            RigleApi.component(player).tick(TICK_DELTA_SECONDS);

            EnumMap<RigleAnimationCategory, Identifier> current = new EnumMap<>(RigleAnimationCategory.class);
            RigleApi.component(player).topAnimationId(RigleAnimationCategory.THIRD_PERSON)
                .ifPresent(id -> current.put(RigleAnimationCategory.THIRD_PERSON, id));
            RigleApi.component(player).topAnimationId(RigleAnimationCategory.FIRST_PERSON)
                .ifPresent(id -> current.put(RigleAnimationCategory.FIRST_PERSON, id));

            if (RigleServerAnimationBridge.update(player.getUuid(), current)) {
                RigleNetworking.broadcastSync(player);
            }
        }
    }

    private static void onPlayerJoin(ServerPlayNetworkHandler handler, net.fabricmc.fabric.api.networking.v1.PacketSender sender, MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            RigleNetworking.syncPlayerTo(player, handler.player);
        }
    }
}
