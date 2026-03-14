package net.itg.rigle.runtime;

import java.io.InputStream;
import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.loader.RigleAnimationFileLoader;
import net.itg.rigle.loader.RigleAnimationFormat;
import net.minecraft.util.Identifier;

public final class RigleBuiltInContent {
    private RigleBuiltInContent() {
    }

    public static void registerBuiltInAnimations() {
        register("/assets/rigle/animations/third_person_test.animation.json", Identifier.of(RigleMod.MOD_ID, "test_third_person"), RigleAnimationFormat.BLOCKBENCH_PLAYER, RigleAnimationCategory.THIRD_PERSON);
        register("/assets/rigle/animations/first_person_test.animation.json", Identifier.of(RigleMod.MOD_ID, "test_first_person"), RigleAnimationFormat.FIRST_PERSON, RigleAnimationCategory.FIRST_PERSON);
        register("/assets/rigle/animations/vector_geo_test.animation.json", Identifier.of(RigleMod.MOD_ID, "test_vector_geo"), RigleAnimationFormat.GECKO_VECTOR, RigleAnimationCategory.BOTH);
        register("/assets/rigle/animations/walkone.json", Identifier.of(RigleMod.MOD_ID, "walkone"), RigleAnimationFormat.AUTO, RigleAnimationCategory.THIRD_PERSON);
    }

    private static void register(String classpathPath, Identifier animationId, RigleAnimationFormat format, RigleAnimationCategory category) {
        try (InputStream stream = RigleBuiltInContent.class.getResourceAsStream(classpathPath)) {
            if (stream == null) {
                RigleMod.LOGGER.warn("Missing built-in Rigle animation resource {}", classpathPath);
                return;
            }

            RigleAnimationFileLoader.loadAndRegister(animationId, stream, format, category);
        } catch (Exception exception) {
            RigleMod.LOGGER.error("Failed to load built-in Rigle animation {}", classpathPath, exception);
        }
    }
}
