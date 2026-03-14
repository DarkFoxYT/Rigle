package net.itg.rigle.client.api;

import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.itg.rigle.api.animation.RigleAnimationCondition;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RiglePlaySettings;
import net.itg.rigle.api.layer.RigleLayerFactory;
import net.itg.rigle.network.payload.RigleAnimationRequestPayload;
import net.itg.rigle.network.payload.RigleAnimationStopRequestPayload;
import net.itg.rigle.render.RigleBoneMapper;
import net.itg.rigle.render.RigleModelPartResolver;
import net.itg.rigle.runtime.RigleConditionRegistry;
import net.itg.rigle.runtime.RigleLayerRegistry;
import net.minecraft.util.Identifier;

public final class RigleClientApi {
    private RigleClientApi() {
    }

    public static void registerCondition(RigleAnimationCondition condition) {
        RigleConditionRegistry.register(condition);
    }

    public static void registerExtraRenderLayer(RigleLayerFactory factory) {
        RigleLayerRegistry.register(factory);
    }

    public static void registerBoneAlias(String boneName, RigleModelPartResolver resolver) {
        RigleBoneMapper.registerAlias(boneName, resolver);
    }

    public static boolean requestPlaySynced(Identifier animationId, RiglePlaySettings settings) {
        if (!ClientPlayNetworking.canSend(RigleAnimationRequestPayload.ID)) {
            return false;
        }

        ClientPlayNetworking.send(new RigleAnimationRequestPayload(animationId, settings));
        return true;
    }

    public static boolean requestStopSynced(RigleAnimationCategory category) {
        return requestStopSynced(Optional.empty(), category);
    }

    public static boolean requestStopSynced(Identifier animationId, RigleAnimationCategory category) {
        return requestStopSynced(Optional.of(animationId), category);
    }

    private static boolean requestStopSynced(Optional<Identifier> animationId, RigleAnimationCategory category) {
        if (!ClientPlayNetworking.canSend(RigleAnimationStopRequestPayload.ID)) {
            return false;
        }

        ClientPlayNetworking.send(new RigleAnimationStopRequestPayload(animationId, category));
        return true;
    }
}
