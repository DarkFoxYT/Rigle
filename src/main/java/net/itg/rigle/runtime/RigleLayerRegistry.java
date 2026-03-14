package net.itg.rigle.runtime;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.itg.rigle.api.layer.RigleLayerFactory;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class RigleLayerRegistry {
    private static final List<RigleLayerFactory> FACTORIES = new CopyOnWriteArrayList<>();

    private RigleLayerRegistry() {
    }

    public static void register(RigleLayerFactory factory) {
        FACTORIES.add(factory);
    }

    public static void attach(
        PlayerEntityRenderer renderer,
        EntityRendererFactory.Context context,
        Consumer<FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>>> adder
    ) {
        for (RigleLayerFactory factory : FACTORIES) {
            adder.accept(factory.create(renderer, context));
        }
    }
}
