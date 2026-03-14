package net.itg.rigle.mixin;

import net.itg.rigle.runtime.RigleComponentProvider;
import net.itg.rigle.runtime.RiglePlayerAnimationComponent;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements RigleComponentProvider {
    @Unique
    private final RiglePlayerAnimationComponent rigle$animationComponent = new RiglePlayerAnimationComponent();

    @Override
    public RiglePlayerAnimationComponent rigle$getAnimationComponent() {
        return this.rigle$animationComponent;
    }
}
