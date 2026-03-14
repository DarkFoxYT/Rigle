package net.itg.rigle.client.condition;

import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RigleAnimationCondition;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleLoopMode;
import net.itg.rigle.api.animation.RiglePlayRequest;
import net.itg.rigle.api.animation.RiglePlaySettings;
import net.itg.rigle.runtime.RiglePlayerAnimationComponent;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import net.itg.rigle.util.RigleMathUtil;

public final class RigleWalkAnimationCondition implements RigleAnimationCondition {
    private static final Identifier CONDITION_ID = Identifier.of(RigleMod.MOD_ID, "walkone_condition");
    private static final Identifier ANIMATION_ID = Identifier.of(RigleMod.MOD_ID, "walkone");

    @Override
    public Identifier id() {
        return CONDITION_ID;
    }

    @Override
    public boolean shouldPlay(AbstractClientPlayerEntity player, RiglePlayerAnimationComponent component) {
        if (player.isSpectator() || player.isSleeping() || player.hasVehicle() || player.isFallFlying()) {
            return false;
        }

        return player.isOnGround() && player.getVelocity().horizontalLengthSquared() > 1.0E-4;
    }

    @Override
    public RiglePlayRequest playRequest(AbstractClientPlayerEntity player) {
        float horizontalSpeed = (float) player.getVelocity().horizontalLength();
        float speedMultiplier = RigleMathUtil.clamp(horizontalSpeed * 18.0F, 0.85F, 1.35F);

        RiglePlaySettings settings = RiglePlaySettings.builder(RigleAnimationCategory.THIRD_PERSON)
            .loopMode(RigleLoopMode.LOOP)
            .speedMultiplier(speedMultiplier)
            .blendInSeconds(0.18F)
            .blendOutSeconds(0.22F)
            .priority(20)
            .queueIfBlocked(false)
            .blockVanillaAnimations(true)
            .build();

        return new RiglePlayRequest(ANIMATION_ID, settings);
    }

    @Override
    public boolean stopWhenFalse() {
        return true;
    }

    @Override
    public boolean syncToServer() {
        return true;
    }
}
