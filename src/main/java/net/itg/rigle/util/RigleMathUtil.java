package net.itg.rigle.util;

import org.joml.Vector3f;

public final class RigleMathUtil {
    private RigleMathUtil() {
    }

    public static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float degreesToRadians(float degrees) {
        return degrees * ((float) Math.PI / 180.0F);
    }

    public static float lerp(float start, float end, float delta) {
        return start + ((end - start) * delta);
    }

    public static Vector3f catmullRom(Vector3f p0, Vector3f p1, Vector3f p2, Vector3f p3, float t) {
        float t2 = t * t;
        float t3 = t2 * t;

        return new Vector3f(
            catmullRomComponent(p0.x, p1.x, p2.x, p3.x, t, t2, t3),
            catmullRomComponent(p0.y, p1.y, p2.y, p3.y, t, t2, t3),
            catmullRomComponent(p0.z, p1.z, p2.z, p3.z, t, t2, t3)
        );
    }

    private static float catmullRomComponent(float p0, float p1, float p2, float p3, float t, float t2, float t3) {
        return 0.5F * (
            (2.0F * p1)
                + ((-p0 + p2) * t)
                + (((2.0F * p0) - (5.0F * p1) + (4.0F * p2) - p3) * t2)
                + ((-p0 + (3.0F * p1) - (3.0F * p2) + p3) * t3)
        );
    }
}
