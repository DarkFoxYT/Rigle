package net.itg.rigle.api.animation;

import net.itg.rigle.runtime.RiglePlayerAnimationComponent;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;

public interface RigleAnimationCondition {
    Identifier id();

    boolean shouldPlay(AbstractClientPlayerEntity player, RiglePlayerAnimationComponent component);

    RiglePlayRequest playRequest(AbstractClientPlayerEntity player);

    default boolean stopWhenFalse() {
        return false;
    }

    default boolean syncToServer() {
        return false;
    }
}
