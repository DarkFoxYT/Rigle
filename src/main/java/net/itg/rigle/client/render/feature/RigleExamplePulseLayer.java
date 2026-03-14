package net.itg.rigle.client.render.feature;

import net.itg.rigle.RigleMod;
import net.itg.rigle.api.RigleApi;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class RigleExamplePulseLayer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final Identifier TEST_ANIMATION = Identifier.of(RigleMod.MOD_ID, "test_vector_geo");

    public RigleExamplePulseLayer(PlayerEntityRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        int light,
        AbstractClientPlayerEntity player,
        float limbAngle,
        float limbDistance,
        float tickDelta,
        float customAngle,
        float headYaw,
        float headPitch
    ) {
        if (!RigleApi.isPlaying(player, TEST_ANIMATION, RigleAnimationCategory.THIRD_PERSON)) {
            return;
        }

        matrices.push();
        matrices.scale(1.02F, 1.02F, 1.02F);
        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(getTexture(player)));
        getContextModel().render(matrices, consumer, light, LivingEntityRenderer.getOverlay(player, 0.0F), 0x66FFFFFF);
        matrices.pop();
    }
}
