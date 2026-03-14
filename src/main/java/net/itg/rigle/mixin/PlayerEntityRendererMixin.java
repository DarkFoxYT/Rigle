package net.itg.rigle.mixin;

import net.itg.rigle.render.RigleFirstPersonAnimator;
import net.itg.rigle.runtime.RigleLayerRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void rigle$attachLayers(EntityRendererFactory.Context context, boolean slim, CallbackInfo ci) {
        @SuppressWarnings("unchecked")
        LivingEntityRendererAccessor<AbstractClientPlayerEntity, net.minecraft.client.render.entity.model.PlayerEntityModel<AbstractClientPlayerEntity>> accessor =
            (LivingEntityRendererAccessor<AbstractClientPlayerEntity, net.minecraft.client.render.entity.model.PlayerEntityModel<AbstractClientPlayerEntity>>) (Object) this;

        RigleLayerRegistry.attach(
            (PlayerEntityRenderer) (Object) this,
            context,
            feature -> accessor.rigle$addFeature(feature)
        );
    }

    @Inject(
        method = "renderArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/model/ModelPart;Lnet/minecraft/client/model/ModelPart;)V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/ModelPart;pitch:F", opcode = Opcodes.PUTFIELD, ordinal = 0, shift = At.Shift.AFTER)
    )
    private void rigle$applyArmPose(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        int light,
        AbstractClientPlayerEntity player,
        ModelPart arm,
        ModelPart sleeve,
        CallbackInfo ci
    ) {
        Arm armSide = ((PlayerEntityRenderer) (Object) this).getModel().rightArm == arm ? Arm.RIGHT : Arm.LEFT;
        RigleFirstPersonAnimator.applyArmPose(player, armSide, arm);
    }

    @Inject(
        method = "renderArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/model/ModelPart;Lnet/minecraft/client/model/ModelPart;)V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/model/ModelPart;pitch:F", opcode = Opcodes.PUTFIELD, ordinal = 1, shift = At.Shift.AFTER)
    )
    private void rigle$copySleevePose(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        int light,
        AbstractClientPlayerEntity player,
        ModelPart arm,
        ModelPart sleeve,
        CallbackInfo ci
    ) {
        RigleFirstPersonAnimator.copyWearLayerPose(sleeve, arm);
    }
}
