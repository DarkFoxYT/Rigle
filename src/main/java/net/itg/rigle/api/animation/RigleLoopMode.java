package net.itg.rigle.api.animation;

public enum RigleLoopMode {
    USE_ANIMATION_DEFAULT,
    PLAY_ONCE,
    LOOP,
    HOLD_LAST_FRAME;

    public boolean isLooping() {
        return this == LOOP;
    }

    public boolean holdsLastFrame() {
        return this == HOLD_LAST_FRAME;
    }
}
