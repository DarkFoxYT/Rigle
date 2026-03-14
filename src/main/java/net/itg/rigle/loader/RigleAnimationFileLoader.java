package net.itg.rigle.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.itg.rigle.RigleMod;
import net.itg.rigle.api.animation.RigleAnimation;
import net.itg.rigle.api.animation.RigleAnimationCategory;
import net.itg.rigle.api.animation.RigleBoneTrack;
import net.itg.rigle.api.animation.RigleEasing;
import net.itg.rigle.api.animation.RigleFirstPersonTarget;
import net.itg.rigle.api.animation.RigleInterpolationMode;
import net.itg.rigle.api.animation.RigleKeyframe;
import net.itg.rigle.api.animation.RigleKeyframeTrack;
import net.itg.rigle.api.animation.RigleLoopMode;
import net.itg.rigle.runtime.RigleAnimationRegistry;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;

public final class RigleAnimationFileLoader {
    private RigleAnimationFileLoader() {
    }

    public static RigleAnimation loadAndRegister(
        Identifier baseId,
        InputStream stream,
        RigleAnimationFormat format,
        RigleAnimationCategory defaultCategory
    ) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            Map<Identifier, RigleAnimation> loaded = parse(baseId, root, format, defaultCategory);

            if (loaded.isEmpty()) {
                throw new RigleAnimationLoaderException("No animations found in file for " + baseId);
            }

            loaded.values().forEach(RigleAnimationRegistry::register);
            return loaded.values().iterator().next();
        } catch (JsonParseException exception) {
            throw new RigleAnimationLoaderException("Malformed animation json for " + baseId, exception);
        }
    }

    public static Map<Identifier, RigleAnimation> parse(
        Identifier baseId,
        JsonObject root,
        RigleAnimationFormat format,
        RigleAnimationCategory defaultCategory
    ) {
        JsonObject animations = root.has("animations") && root.get("animations").isJsonObject()
            ? root.getAsJsonObject("animations")
            : new JsonObject();

        if (animations.isEmpty()) {
            return Map.of();
        }

        Map<Identifier, RigleAnimation> result = new HashMap<>();
        int animationCount = animations.size();

        for (Map.Entry<String, JsonElement> animationEntry : animations.entrySet()) {
            String animationName = animationEntry.getKey();

            if (!animationEntry.getValue().isJsonObject()) {
                RigleMod.LOGGER.warn("Skipping malformed animation {} in {}", animationName, baseId);
                continue;
            }

            JsonObject animationObject = animationEntry.getValue().getAsJsonObject();
            RigleAnimationFormat effectiveFormat = format == RigleAnimationFormat.AUTO ? detectFormat(animationObject) : format;
            RigleAnimationCategory category = inferCategory(effectiveFormat, defaultCategory, animationObject);
            RigleLoopMode loopMode = parseLoopMode(animationObject);
            RigleFirstPersonTarget firstPersonTarget = parseFirstPersonTarget(animationObject);
            float animationLength = parseFloat(animationObject.get("animation_length"), 0.0F);
            Map<String, RigleBoneTrack> tracks = parseBoneTracks(animationObject, effectiveFormat);

            Identifier animationId = animationCount == 1 ? baseId : baseId.withSuffixedPath("/" + sanitize(animationName));
            RigleAnimation animation = new RigleAnimation(animationId, animationName, animationLength, tracks, category, loopMode, firstPersonTarget);
            result.put(animationId, animation);
        }

        return result;
    }

    private static RigleAnimationCategory inferCategory(RigleAnimationFormat format, RigleAnimationCategory fallback, JsonObject animationObject) {
        if (format == RigleAnimationFormat.FIRST_PERSON) {
            return RigleAnimationCategory.FIRST_PERSON;
        }

        if (animationObject.has("rigle_category")) {
            return RigleAnimationCategory.fromString(animationObject.get("rigle_category").getAsString(), fallback);
        }

        return fallback;
    }

    private static RigleAnimationFormat detectFormat(JsonObject animationObject) {
        if (!animationObject.has("bones") || !animationObject.get("bones").isJsonObject()) {
            return RigleAnimationFormat.BLOCKBENCH_PLAYER;
        }

        for (Map.Entry<String, JsonElement> entry : animationObject.getAsJsonObject("bones").entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }

            JsonObject boneObject = entry.getValue().getAsJsonObject();

            if (containsVectorMarkers(boneObject.get("rotation")) || containsVectorMarkers(boneObject.get("position"))) {
                return RigleAnimationFormat.GECKO_VECTOR;
            }
        }

        return RigleAnimationFormat.BLOCKBENCH_PLAYER;
    }

    private static boolean containsVectorMarkers(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return false;
        }

        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();

            if (object.has("vector") || object.has("post") || object.has("pre")) {
                return true;
            }

            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                if (containsVectorMarkers(entry.getValue())) {
                    return true;
                }
            }
        }

        return false;
    }

    private static RigleLoopMode parseLoopMode(JsonObject animationObject) {
        if (!animationObject.has("loop")) {
            return RigleLoopMode.PLAY_ONCE;
        }

        JsonElement loop = animationObject.get("loop");

        if (loop.isJsonPrimitive() && loop.getAsJsonPrimitive().isBoolean()) {
            return loop.getAsBoolean() ? RigleLoopMode.LOOP : RigleLoopMode.PLAY_ONCE;
        }

        if (loop.isJsonPrimitive() && loop.getAsJsonPrimitive().isString()) {
            String value = loop.getAsString().toUpperCase(Locale.ROOT);

            if (value.equals("LOOP")) {
                return RigleLoopMode.LOOP;
            }

            if (value.equals("HOLD") || value.equals("HOLD_LAST_FRAME")) {
                return RigleLoopMode.HOLD_LAST_FRAME;
            }
        }

        return RigleLoopMode.PLAY_ONCE;
    }

    private static RigleFirstPersonTarget parseFirstPersonTarget(JsonObject animationObject) {
        if (!animationObject.has("rigle_first_person_target")) {
            return RigleFirstPersonTarget.ARMS_AND_ITEM;
        }

        String target = animationObject.get("rigle_first_person_target").getAsString().toUpperCase(Locale.ROOT);

        try {
            return RigleFirstPersonTarget.valueOf(target);
        } catch (IllegalArgumentException ignored) {
            return RigleFirstPersonTarget.ARMS_AND_ITEM;
        }
    }

    private static Map<String, RigleBoneTrack> parseBoneTracks(JsonObject animationObject, RigleAnimationFormat format) {
        if (!animationObject.has("bones") || !animationObject.get("bones").isJsonObject()) {
            return Map.of();
        }

        JsonObject bonesObject = animationObject.getAsJsonObject("bones");
        Map<String, RigleBoneTrack> tracks = new HashMap<>();

        for (Map.Entry<String, JsonElement> boneEntry : bonesObject.entrySet()) {
            if (!boneEntry.getValue().isJsonObject()) {
                continue;
            }

            String boneName = boneEntry.getKey();
            JsonObject boneObject = boneEntry.getValue().getAsJsonObject();
            RigleKeyframeTrack rotationTrack = parseTrack(boneObject.get("rotation"), format);
            RigleKeyframeTrack positionTrack = parseTrack(boneObject.get("position"), format);
            tracks.put(boneName, new RigleBoneTrack(boneName, rotationTrack, positionTrack));
        }

        return tracks;
    }

    private static RigleKeyframeTrack parseTrack(JsonElement element, RigleAnimationFormat format) {
        if (element == null || element.isJsonNull()) {
            return RigleKeyframeTrack.empty();
        }

        if (element.isJsonArray()) {
            Vector3f constant = parseVectorElement(element);
            return new RigleKeyframeTrack(List.of(new RigleKeyframe(0.0F, constant, RigleInterpolationMode.LINEAR, RigleEasing.LINEAR)));
        }

        if (!element.isJsonObject()) {
            return RigleKeyframeTrack.empty();
        }

        JsonObject object = element.getAsJsonObject();

        if (object.has("vector")) {
            Vector3f constant = parseVectorElement(object.get("vector"));
            return new RigleKeyframeTrack(List.of(new RigleKeyframe(0.0F, constant, RigleInterpolationMode.LINEAR, RigleEasing.LINEAR)));
        }

        if (format == RigleAnimationFormat.GECKO_VECTOR && object.has("post")) {
            Vector3f constant = parseVectorElement(object.get("post"));
            return new RigleKeyframeTrack(List.of(new RigleKeyframe(0.0F, constant, RigleInterpolationMode.LINEAR, RigleEasing.LINEAR)));
        }

        List<RigleKeyframe> keyframes = new ArrayList<>();
        RigleInterpolationMode defaultInterpolation = parseInterpolation(object.get("lerp_mode"), object.get("interpolation"));

        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            float time;

            try {
                time = Float.parseFloat(entry.getKey());
            } catch (NumberFormatException ignored) {
                continue;
            }

            JsonElement valueElement = entry.getValue();
            Vector3f value = parseVectorElement(valueElement);
            RigleEasing easing = parseEasing(valueElement);
            RigleInterpolationMode interpolationMode = parseInterpolation(valueElement, defaultInterpolation);
            keyframes.add(new RigleKeyframe(time, value, interpolationMode, easing));
        }

        keyframes.sort(Comparator.comparingDouble(RigleKeyframe::timeSeconds));

        if (keyframes.isEmpty()) {
            return RigleKeyframeTrack.empty();
        }

        return new RigleKeyframeTrack(keyframes);
    }

    private static RigleEasing parseEasing(JsonElement element) {
        if (!element.isJsonObject()) {
            return RigleEasing.LINEAR;
        }

        JsonObject object = element.getAsJsonObject();

        String easingValue = null;

        if (object.has("easing_math")) {
            easingValue = object.get("easing_math").getAsString();
        } else if (object.has("math_easing")) {
            easingValue = object.get("math_easing").getAsString();
        } else if (object.has("easing")) {
            easingValue = object.get("easing").getAsString();
        }

        if (easingValue == null || easingValue.isBlank()) {
            return RigleEasing.LINEAR;
        }

        String unresolvedEasing = easingValue;

        return RigleEasing.tryParse(unresolvedEasing)
            .orElseGet(() -> {
                RigleMod.LOGGER.warn("Unknown easing '{}' in animation track, falling back to linear", unresolvedEasing);
                return RigleEasing.LINEAR;
            });
    }

    private static RigleInterpolationMode parseInterpolation(JsonElement primary, JsonElement secondary) {
        RigleInterpolationMode interpolation = parseInterpolation(primary);
        return interpolation == RigleInterpolationMode.LINEAR ? parseInterpolation(secondary) : interpolation;
    }

    private static RigleInterpolationMode parseInterpolation(JsonElement element, RigleInterpolationMode fallback) {
        if (element == null || element.isJsonNull()) {
            return fallback;
        }

        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            return RigleInterpolationMode.fromString(element.getAsString());
        }

        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();

            if (object.has("lerp_mode")) {
                return RigleInterpolationMode.fromString(object.get("lerp_mode").getAsString());
            }

            if (object.has("interpolation")) {
                return RigleInterpolationMode.fromString(object.get("interpolation").getAsString());
            }
        }

        return fallback;
    }

    private static RigleInterpolationMode parseInterpolation(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return RigleInterpolationMode.LINEAR;
        }

        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            return RigleInterpolationMode.fromString(element.getAsString());
        }

        if (!element.isJsonObject()) {
            return RigleInterpolationMode.LINEAR;
        }

        JsonObject object = element.getAsJsonObject();

        if (object.has("lerp_mode")) {
            return RigleInterpolationMode.fromString(object.get("lerp_mode").getAsString());
        }

        if (object.has("interpolation")) {
            return RigleInterpolationMode.fromString(object.get("interpolation").getAsString());
        }

        return RigleInterpolationMode.LINEAR;
    }

    private static Vector3f parseVectorElement(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return new Vector3f();
        }

        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();

            if (object.has("vector")) {
                return parseVectorArray(object.get("vector").getAsJsonArray());
            }

            if (object.has("post")) {
                JsonElement post = object.get("post");
                if (post.isJsonArray()) {
                    return parseVectorArray(post.getAsJsonArray());
                }

                if (post.isJsonObject() && post.getAsJsonObject().has("vector")) {
                    return parseVectorArray(post.getAsJsonObject().get("vector").getAsJsonArray());
                }
            }

            if (object.has("pre")) {
                JsonElement pre = object.get("pre");
                if (pre.isJsonArray()) {
                    return parseVectorArray(pre.getAsJsonArray());
                }
            }
        }

        if (element.isJsonArray()) {
            return parseVectorArray(element.getAsJsonArray());
        }

        return new Vector3f();
    }

    private static Vector3f parseVectorArray(JsonArray array) {
        float x = array.size() > 0 ? parseFloat(array.get(0), 0.0F) : 0.0F;
        float y = array.size() > 1 ? parseFloat(array.get(1), 0.0F) : 0.0F;
        float z = array.size() > 2 ? parseFloat(array.get(2), 0.0F) : 0.0F;
        return new Vector3f(x, y, z);
    }

    private static float parseFloat(JsonElement element, float fallback) {
        if (element == null || element.isJsonNull()) {
            return fallback;
        }

        try {
            return element.getAsFloat();
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static String sanitize(String animationName) {
        return animationName.toLowerCase(Locale.ROOT)
            .replace(' ', '_')
            .replace(':', '_')
            .replace('/', '_')
            .replace('\\', '_');
    }
}
