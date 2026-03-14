package net.itg.rigle.render;

import java.util.List;
import net.itg.rigle.api.animation.RigleAnimation;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleAnimationState;
import net.itg.rigle.api.animation.RiglePoseBoneResult;
import net.itg.rigle.runtime.RigleAnimationRegistry;
import net.itg.rigle.runtime.RigleClientRuntime;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public final class RigleFirstPersonAnimator {
    private RigleFirstPersonAnimator() {
    }

    public static void applyArmPose(AbstractClientPlayerEntity player, Arm arm, ModelPart part) {
        RiglePoseBoneResult result = sampleArmResult(player, arm);

        if (result != null) {
            RigleModelPoseApplier.applyBoneResult(part, result);
        }
    }

    public static void copyWearLayerPose(ModelPart sleeve, ModelPart arm) {
        sleeve.copyTransform(arm);
    }

    public static void applyItemTransform(AbstractClientPlayerEntity player, Hand hand, MatrixStack matrices) {
        Arm arm = armForHand(player, hand);
        RiglePoseBoneResult result = sampleItemResult(player, arm);

        if (result == null) {
            return;
        }

        Vector3f position = result.averagePosition().mul(1.0F / 16.0F);
        Vector3f rotation = result.averageRotationDegrees();

        matrices.translate(position.x, position.y, position.z);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rotation.x));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation.y));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation.z));
    }

    @Nullable
    private static RiglePoseBoneResult sampleArmResult(AbstractClientPlayerEntity player, Arm arm) {
        return sampleFiltered(player, RigleBoneMapper.armBoneName(arm), state -> state.settings().firstPersonTarget().affectsArm(arm));
    }

    @Nullable
    private static RiglePoseBoneResult sampleItemResult(AbstractClientPlayerEntity player, Arm arm) {
        return sampleFiltered(player, RigleBoneMapper.armBoneName(arm), state -> state.settings().firstPersonTarget().affectsHeldItem(arm));
    }

    @Nullable
    private static RiglePoseBoneResult sampleFiltered(
        AbstractClientPlayerEntity player,
        String boneName,
        java.util.function.Predicate<RigleAnimationState> filter
    ) {
        List<RigleAnimationState> states = RigleClientRuntime.snapshot(player);
        RiglePoseBoneResult result = new RiglePoseBoneResult();

        for (RigleAnimationState state : states) {
            if (state.category() != RigleAnimationCategory.FIRST_PERSON || !filter.test(state)) {
                continue;
            }

            RigleAnimationRegistry.get(state.animationId())
                .flatMap(animation -> animation.track(boneName).map(track -> track.sample(sampledTime(animation, state))))
                .ifPresent(pose -> result.accumulate(
                    pose.rotationDegrees(),
                    pose.position(),
                    state.currentWeight(),
                    state.settings().overrideVanillaMovement()
                ));
        }

        return result.totalWeight() > 0.0F ? result : null;
    }

    private static float sampledTime(RigleAnimation animation, RigleAnimationState state) {
        float length = animation.lengthSeconds();

        if (length <= 0.0F) {
            return 0.0F;
        }

        return switch (state.settings().loopMode()) {
            case LOOP -> state.elapsedSeconds() % length;
            default -> Math.min(state.elapsedSeconds(), length);
        };
    }

    private static Arm armForHand(AbstractClientPlayerEntity player, Hand hand) {
        return hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
    }
}
