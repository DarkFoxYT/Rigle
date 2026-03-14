package net.itg.rigle.runtime;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.itg.rigle.api.animation.RigleAnimation;
import net.minecraft.util.Identifier;

public final class RigleAnimationRegistry {
    private static final Map<Identifier, RigleAnimation> ANIMATIONS = new ConcurrentHashMap<>();

    private RigleAnimationRegistry() {
    }

    public static RigleAnimation register(RigleAnimation animation) {
        ANIMATIONS.put(animation.id(), animation);
        return animation;
    }

    public static Optional<RigleAnimation> get(Identifier id) {
        return Optional.ofNullable(ANIMATIONS.get(id));
    }

    public static Collection<RigleAnimation> all() {
        return Collections.unmodifiableCollection(ANIMATIONS.values());
    }

    public static Collection<Identifier> ids() {
        return Collections.unmodifiableCollection(ANIMATIONS.keySet());
    }

    public static void clear() {
        ANIMATIONS.clear();
    }
}
