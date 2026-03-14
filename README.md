# Rigle

Rigle is a Fabric 1.21.1 player animation library for the vanilla player model.

It is built for modders who want to:

- load normal Blockbench player animation JSON files
- load first-person animation JSON files through the same API
- load GeckoLib-style vector animation JSON files for future geo compatibility
- play animations on real players at runtime with priorities, looping, queueing, and blending
- add extra animated player render layers through the same per-player animation state

## What Rigle guarantees

- Third-person and first-person are separate channels.
- A third-person animation does not get sampled by the first-person pipeline.
- A first-person animation does not get sampled by the third-person player model pipeline.
- Non-looping animations fade out and hand control back to vanilla once they finish.
- If `blockVanillaAnimations(true)` is enabled, vanilla player motion is smoothly damped while the Rigle animation is active, then smoothly restored during blend-out.

## Included examples

Built-in example animations are loaded automatically:

- `rigle:test_third_person`
- `rigle:test_first_person`
- `rigle:test_vector_geo`
- `rigle:walkone`

`rigle:walkone` is also wired to an example condition:

- while the local player is walking, it plays in third-person
- when movement stops, it fades out
- it loops while movement continues
- it blocks vanilla third-person locomotion while active

## Add Rigle to another Fabric project

If Rigle is in a nearby folder and you want the easiest local setup, use it as a Gradle subproject.

`settings.gradle`

```gradle
include(":rigle")
project(":rigle").projectDir = file("../Rigle")
```

`build.gradle`

```gradle
dependencies {
    modImplementation project(":rigle")
}
```

`fabric.mod.json`

```json
{
  "depends": {
    "fabricloader": ">=0.18.4",
    "fabric-api": "*",
    "minecraft": "1.21.1",
    "rigle": "*"
  }
}
```

If you prefer jars instead, build Rigle first and depend on the jar from `build/libs`.

## Core API

Main entry points:

- `net.itg.rigle.api.RigleApi`
- `net.itg.rigle.client.api.RigleClientApi`

Key runtime types:

- `RigleAnimation`
- `RiglePlaySettings`
- `RiglePlayRequest`
- `RigleAnimationState`
- `RiglePlayerAnimationComponent`

## Registering animations

Load and register an animation from your own mod resources:

```java
Identifier animationId = Identifier.of("examplemod", "wave");

try (InputStream stream = ExampleClientMod.class.getResourceAsStream("/assets/examplemod/animations/wave.animation.json")) {
    RigleApi.loadAndRegister(
        animationId,
        stream,
        RigleAnimationFormat.AUTO,
        RigleAnimationCategory.THIRD_PERSON
    );
}
```

Supported formats:

- normal Blockbench player JSON
- dedicated first-person JSON
- GeckoLib-style vector JSON

Rigle safely ignores unsupported bones and falls back cleanly when fields are missing or malformed.

## Playing animations

Play a third-person animation:

```java
RiglePlaySettings settings = RiglePlaySettings.builder(RigleAnimationCategory.THIRD_PERSON)
    .blendInSeconds(0.15F)
    .blendOutSeconds(0.2F)
    .priority(10)
    .queueIfBlocked(false)
    .blockVanillaAnimations(true)
    .build();

RigleApi.play(player, new RiglePlayRequest(Identifier.of("examplemod", "wave"), settings));
```

Play a first-person animation:

```java
RiglePlaySettings settings = RiglePlaySettings.builder(RigleAnimationCategory.FIRST_PERSON)
    .firstPersonTarget(RigleFirstPersonTarget.RIGHT_ARM)
    .blendInSeconds(0.08F)
    .blendOutSeconds(0.08F)
    .build();

RigleApi.play(player, new RiglePlayRequest(Identifier.of("examplemod", "inspect_item"), settings));
```

Stop by category:

```java
RigleApi.stop(player, RigleAnimationCategory.THIRD_PERSON);
```

Stop one animation:

```java
RigleApi.stop(player, Identifier.of("examplemod", "wave"), RigleAnimationCategory.THIRD_PERSON);
```

Query current state:

```java
boolean playing = RigleApi.isPlaying(player, Identifier.of("examplemod", "wave"), RigleAnimationCategory.THIRD_PERSON);
List<RigleAnimationState> states = RigleApi.snapshot(player);
```

## Category rules

Use `RigleAnimationCategory.THIRD_PERSON` for player model animation.

Use `RigleAnimationCategory.FIRST_PERSON` for first-person arm and held-item animation.

Use `RigleAnimationCategory.BOTH` only when you intentionally want the same animation concept to run in both channels and the animation is authored for both. If you want strict separation, register and play them with distinct categories.

## Blocking vanilla motion

Use:

```java
.blockVanillaAnimations(true)
```

This tells Rigle to smoothly damp vanilla player limb motion while the animation is active. That is the right setting for authored walk cycles, emotes, custom attacks, or any animation that should fully own the body while it plays.

If you want to blend with vanilla walking, swinging, or head motion instead, leave it off.

## Automatic conditions

Rigle can evaluate client-side conditions every tick.

Register one:

```java
RigleClientApi.registerCondition(new MyCondition());
```

A condition returns:

- when an animation should play
- what `RiglePlayRequest` to use
- whether it should stop automatically when false
- whether play/stop should be synced back to the server

The built-in `rigle:walkone` movement example lives in:

- `src/main/java/net/ITG/rigle/client/condition/RigleWalkAnimationCondition.java`

## Extra render layers

Register extra animated player layers:

```java
RigleClientApi.registerExtraRenderLayer((renderer, context) -> new MyFeatureLayer(renderer));
```

These layers share the same per-player animation state, so they can react to the same controller state as the player model.

## Commands

Rigle includes a test command:

- `/rigle list`
- `/rigle state`
- `/rigle play rigle:test_third_person`
- `/rigle play rigle:test_first_person first_person`
- `/rigle stop`
- `/rigle play targets <players> rigle:test_third_person`

## JSON bone mapping

Minimum supported bone names:

- `Head`
- `Waist`
- `Right Arm`
- `Left Arm`
- `Right Leg`
- `Left Leg`

Unknown bones are ignored safely.

## Easing support

Rigle accepts named easings and math-expression easings.

Named easings currently supported:

- `linear`
- `ease`
- `ease_in`, `ease_out`, `ease_in_out`
- `sine_in`, `sine_out`, `sine_in_out`
- `quad_in`, `quad_out`, `quad_in_out`
- `cubic_in`, `cubic_out`, `cubic_in_out`
- `quart_in`, `quart_out`, `quart_in_out`
- `quint_in`, `quint_out`, `quint_in_out`
- `expo_in`, `expo_out`, `expo_in_out`
- `circ_in`, `circ_out`, `circ_in_out`
- `back_in`, `back_out`, `back_in_out`
- `elastic_in`, `elastic_out`, `elastic_in_out`
- `bounce_in`, `bounce_out`, `bounce_in_out`
- `smoothstep`
- `smootherstep`

Math easings can be written in the JSON with `easing`, `easing_math`, or `math_easing`.

Examples:

```json
{
  "0.5": {
    "vector": [0, 0, 45],
    "easing": "sine_in_out"
  }
}
```

```json
{
  "0.5": {
    "vector": [0, 0, 45],
    "easing_math": "sin((t*pi)/2)"
  }
}
```

```json
{
  "0.5": {
    "vector": [0, 0, 45],
    "easing_math": "1-(1-t)^3"
  }
}
```

Math easing rules:

- variable names: `t` or `x`
- constants: `pi`, `e`
- operators: `+`, `-`, `*`, `/`, `^`
- grouping: `(...)`
- functions: `sin`, `cos`, `tan`, `asin`, `acos`, `atan`, `sqrt`, `cbrt`, `abs`, `floor`, `ceil`, `round`, `log`, `log10`, `exp`, `pow`, `min`, `max`, `clamp`, `lerp`

Rigle clamps easing output into the `0..1` range after evaluation.

## Networking

Rigle already includes packets for:

- play animation
- stop animation
- sync current top animation state

Client-side conditions can optionally request synced play/stop so other players can see the same animation state.

## Where to look in the source

Useful files:

- `src/main/java/net/ITG/rigle/api/RigleApi.java`
- `src/main/java/net/ITG/rigle/client/api/RigleClientApi.java`
- `src/main/java/net/ITG/rigle/loader/RigleAnimationFileLoader.java`
- `src/main/java/net/ITG/rigle/api/animation/RigleAnimationController.java`
- `src/main/java/net/ITG/rigle/render/RigleModelPoseApplier.java`
- `src/main/java/net/ITG/rigle/render/RigleFirstPersonAnimator.java`
- `src/main/java/net/ITG/rigle/client/condition/RigleWalkAnimationCondition.java`

## Current status

Rigle builds successfully with Gradle and the client reaches world startup in dev after the latest fixes. If you change resources or conditions, restart the client so the built-in registration path runs again cleanly.
