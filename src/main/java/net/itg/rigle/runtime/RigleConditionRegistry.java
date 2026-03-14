package net.itg.rigle.runtime;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.itg.rigle.api.animation.RigleAnimationCondition;
import net.minecraft.util.Identifier;

public final class RigleConditionRegistry {
    private static final Map<Identifier, RigleAnimationCondition> CONDITIONS = new ConcurrentHashMap<>();

    private RigleConditionRegistry() {
    }

    public static void register(RigleAnimationCondition condition) {
        CONDITIONS.put(condition.id(), condition);
    }

    public static Collection<RigleAnimationCondition> all() {
        return Collections.unmodifiableCollection(CONDITIONS.values());
    }
}
