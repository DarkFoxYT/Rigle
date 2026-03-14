package net.itg.rigle.api.animation;

import java.util.EnumSet;
import java.util.Locale;

public enum RigleAnimationCategory {
    THIRD_PERSON,
    FIRST_PERSON,
    BOTH;

    public EnumSet<RigleAnimationCategory> expand() {
        if (this == BOTH) {
            return EnumSet.of(THIRD_PERSON, FIRST_PERSON);
        }

        return EnumSet.of(this);
    }

    public boolean matches(RigleAnimationCategory target) {
        return this == BOTH || target == BOTH || this == target;
    }

    public static RigleAnimationCategory fromString(String value, RigleAnimationCategory fallback) {
        try {
            return RigleAnimationCategory.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
