package net.itg.rigle.mixin;

import net.itg.rigle.render.RigleModelPoseApplier;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void rigle$applyThirdPersonPose(
        LivingEntity entity,
        float limbAngle,
        float limbDistance,
        float animationProgress,
        float headYaw,
        float headPitch,
        CallbackInfo ci
    ) {
        if (entity instanceof AbstractClientPlayerEntity player) {
            RigleModelPoseApplier.applyThirdPersonPose(player, (PlayerEntityModel<AbstractClientPlayerEntity>) (Object) this);
        }
    }
}
