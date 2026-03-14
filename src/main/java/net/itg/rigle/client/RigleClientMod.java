package net.itg.rigle.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.itg.rigle.client.api.RigleClientApi;
import net.itg.rigle.client.condition.RigleWalkAnimationCondition;
import net.itg.rigle.client.network.RigleClientNetworking;
import net.itg.rigle.client.render.feature.RigleExamplePulseLayer;
import net.itg.rigle.runtime.RigleClientRuntime;

public final class RigleClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RigleClientNetworking.registerReceivers();
        ClientTickEvents.END_CLIENT_TICK.register(RigleClientRuntime::onClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> RigleClientRuntime.clear());
        RigleClientApi.registerExtraRenderLayer((renderer, context) -> new RigleExamplePulseLayer(renderer));
        RigleClientApi.registerCondition(new RigleWalkAnimationCondition());
    }
}
