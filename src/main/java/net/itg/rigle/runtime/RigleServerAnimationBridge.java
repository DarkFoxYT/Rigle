package net.itg.rigle.runtime;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.minecraft.util.Identifier;

public final class RigleServerAnimationBridge {
    private static final Map<UUID, EnumMap<RigleAnimationCategory, Identifier>> ACTIVE = new ConcurrentHashMap<>();

    private RigleServerAnimationBridge() {
    }

    public static boolean update(UUID playerId, Map<RigleAnimationCategory, Identifier> currentTopAnimations) {
        EnumMap<RigleAnimationCategory, Identifier> next = new EnumMap<>(RigleAnimationCategory.class);
        next.putAll(currentTopAnimations);
        EnumMap<RigleAnimationCategory, Identifier> previous = ACTIVE.put(playerId, next);
        return previous == null || !previous.equals(next);
    }

    public static Optional<Identifier> top(UUID playerId, RigleAnimationCategory category) {
        EnumMap<RigleAnimationCategory, Identifier> state = ACTIVE.get(playerId);

        if (state == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(state.get(category));
    }

    public static void clear(UUID playerId) {
        ACTIVE.remove(playerId);
    }
}
