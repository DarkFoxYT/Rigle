package net.itg.rigle.runtime;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.minecraft.util.Identifier;

public final class RigleCategoryRegistry {
    private static final Map<Identifier, RigleAnimationCategory> CATEGORIES = new ConcurrentHashMap<>();

    static {
        CATEGORIES.put(Identifier.of(RigleMod.MOD_ID, "third_person"), RigleAnimationCategory.THIRD_PERSON);
        CATEGORIES.put(Identifier.of(RigleMod.MOD_ID, "first_person"), RigleAnimationCategory.FIRST_PERSON);
        CATEGORIES.put(Identifier.of(RigleMod.MOD_ID, "both"), RigleAnimationCategory.BOTH);
    }

    private RigleCategoryRegistry() {
    }

    public static void register(Identifier id, RigleAnimationCategory category) {
        CATEGORIES.put(id, category);
    }

    public static Optional<RigleAnimationCategory> resolve(Identifier id) {
        return Optional.ofNullable(CATEGORIES.get(id));
    }
}
