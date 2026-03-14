package net.itg.rigle.render;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

@FunctionalInterface
public interface RigleModelPartResolver {
    ModelPart resolve(PlayerEntityModel<AbstractClientPlayerEntity> model);
}
