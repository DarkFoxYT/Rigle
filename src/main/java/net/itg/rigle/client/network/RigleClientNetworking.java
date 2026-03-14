package net.itg.rigle.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.itg.rigle.network.payload.RigleAnimationStartPayload;
import net.itg.rigle.network.payload.RigleAnimationStopPayload;
import net.itg.rigle.network.payload.RigleAnimationSyncPayload;
import net.itg.rigle.runtime.RigleClientRuntime;

public final class RigleClientNetworking {
    private RigleClientNetworking() {
    }

    public static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(RigleAnimationStartPayload.ID, (payload, context) ->
            RigleClientRuntime.handleStartPayload(payload)
        );
        ClientPlayNetworking.registerGlobalReceiver(RigleAnimationStopPayload.ID, (payload, context) ->
            RigleClientRuntime.handleStopPayload(payload)
        );
        ClientPlayNetworking.registerGlobalReceiver(RigleAnimationSyncPayload.ID, (payload, context) ->
            RigleClientRuntime.handleSyncPayload(payload)
        );
    }
}
