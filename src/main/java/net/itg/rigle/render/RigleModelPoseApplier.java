package net.itg.rigle.render;

import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RiglePose;
import net.itg.rigle.api.animation.RiglePoseBoneResult;
import net.itg.rigle.runtime.RigleClientRuntime;
import net.itg.rigle.util.RigleMathUtil;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.joml.Vector3f;

public final class RigleModelPoseApplier {
    private RigleModelPoseApplier() {
    }

    public static void applyThirdPersonPose(AbstractClientPlayerEntity player, PlayerEntityModel<AbstractClientPlayerEntity> model) {
        RiglePose pose = RigleClientRuntime.samplePose(player, RigleAnimationCategory.THIRD_PERSON);

        if (pose.isEmpty()) {
            return;
        }

        suppressVanillaMotion(model, pose.vanillaBlockWeight());

        pose.bones().forEach((boneName, result) -> RigleBoneMapper.resolve(boneName, model)
            .ifPresent(part -> applyBoneResult(part, result)));
        syncWearLayers(model);
    }

    private static void suppressVanillaMotion(PlayerEntityModel<AbstractClientPlayerEntity> model, float blockWeight) {
        float influence = RigleMathUtil.clamp01(blockWeight);

        if (influence <= 0.0F) {
            return;
        }

        dampenRotation(model.head, influence);
        dampenRotation(model.body, influence);
        dampenRotation(model.rightArm, influence);
        dampenRotation(model.leftArm, influence);
        dampenRotation(model.rightLeg, influence);
        dampenRotation(model.leftLeg, influence);
    }

    private static void dampenRotation(ModelPart part, float influence) {
        part.pitch = RigleMathUtil.lerp(part.pitch, 0.0F, influence);
        part.yaw = RigleMathUtil.lerp(part.yaw, 0.0F, influence);
        part.roll = RigleMathUtil.lerp(part.roll, 0.0F, influence);
    }

    public static void applyBoneResult(ModelPart part, RiglePoseBoneResult result) {
        float influence = RigleMathUtil.clamp01(result.totalWeight());

        if (influence <= 0.0F) {
            return;
        }

        float override = RigleMathUtil.clamp01(result.overrideRatio() * influence);
        float additive = influence * (1.0F - override);
        Vector3f rotation = result.averageRotationDegrees();
        Vector3f position = result.averagePosition();

        float pitch = RigleMathUtil.degreesToRadians(rotation.x);
        float yaw = RigleMathUtil.degreesToRadians(rotation.y);
        float roll = RigleMathUtil.degreesToRadians(rotation.z);

        part.pitch = RigleMathUtil.lerp(part.pitch + (pitch * additive), pitch, override);
        part.yaw = RigleMathUtil.lerp(part.yaw + (yaw * additive), yaw, override);
        part.roll = RigleMathUtil.lerp(part.roll + (roll * additive), roll, override);
        part.pivotX = RigleMathUtil.lerp(part.pivotX + (position.x * additive), part.pivotX + position.x, override);
        part.pivotY = RigleMathUtil.lerp(part.pivotY + (position.y * additive), part.pivotY + position.y, override);
        part.pivotZ = RigleMathUtil.lerp(part.pivotZ + (position.z * additive), part.pivotZ + position.z, override);
    }

    public static void syncWearLayers(PlayerEntityModel<AbstractClientPlayerEntity> model) {
        model.hat.copyTransform(model.head);
        model.jacket.copyTransform(model.body);
        model.leftSleeve.copyTransform(model.leftArm);
        model.rightSleeve.copyTransform(model.rightArm);
        model.leftPants.copyTransform(model.leftLeg);
        model.rightPants.copyTransform(model.rightLeg);
    }
}
