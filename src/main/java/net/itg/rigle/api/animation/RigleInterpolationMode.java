package net.itg.rigle.api.animation;

import java.util.Locale;

public enum RigleInterpolationMode {
    LINEAR,
    STEP,
    CATMULLROM;

    public static RigleInterpolationMode fromString(String value) {
        if (value == null || value.isBlank()) {
            return LINEAR;
        }

        String normalized = value.trim().toUpperCase(Locale.ROOT).replace('-', '_');

        return switch (normalized) {
            case "CATMULL_ROM", "CATMULLROM" -> CATMULLROM;
            case "STEP", "HOLD" -> STEP;
            default -> LINEAR;
        };
    }
}
