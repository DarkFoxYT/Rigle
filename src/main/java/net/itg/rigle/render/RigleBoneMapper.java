package net.itg.rigle.render;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Arm;

public final class RigleBoneMapper {
    private static final Map<String, RigleModelPartResolver> RESOLVERS = new ConcurrentHashMap<>();

    static {
        registerAlias("head", model -> model.head);
        registerAlias("waist", model -> model.body);
        registerAlias("body", model -> model.body);
        registerAlias("torso", model -> model.body);
        registerAlias("right arm", model -> model.rightArm);
        registerAlias("right_arm", model -> model.rightArm);
        registerAlias("left arm", model -> model.leftArm);
        registerAlias("left_arm", model -> model.leftArm);
        registerAlias("right leg", model -> model.rightLeg);
        registerAlias("right_leg", model -> model.rightLeg);
        registerAlias("left leg", model -> model.leftLeg);
        registerAlias("left_leg", model -> model.leftLeg);
    }

    private RigleBoneMapper() {
    }

    public static void registerAlias(String boneName, RigleModelPartResolver resolver) {
        RESOLVERS.put(normalize(boneName), resolver);
    }

    public static Optional<ModelPart> resolve(String boneName, PlayerEntityModel<AbstractClientPlayerEntity> model) {
        RigleModelPartResolver resolver = RESOLVERS.get(normalize(boneName));

        if (resolver == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(resolver.resolve(model));
    }

    public static String armBoneName(Arm arm) {
        return arm == Arm.RIGHT ? "Right Arm" : "Left Arm";
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).trim();
    }
}
