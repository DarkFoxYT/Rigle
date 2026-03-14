package net.itg.rigle.api.animation;

import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

public enum RigleFirstPersonTarget {
    USE_ANIMATION_DEFAULT,
    RIGHT_ARM,
    LEFT_ARM,
    BOTH_ARMS,
    HELD_ITEM,
    ARMS_AND_ITEM;

    public boolean affectsArm(Arm arm) {
        return switch (this) {
            case USE_ANIMATION_DEFAULT -> true;
            case RIGHT_ARM -> arm == Arm.RIGHT;
            case LEFT_ARM -> arm == Arm.LEFT;
            case BOTH_ARMS, ARMS_AND_ITEM -> true;
            case HELD_ITEM -> false;
        };
    }

    public boolean affectsItem(Hand hand) {
        return switch (this) {
            case USE_ANIMATION_DEFAULT -> true;
            case RIGHT_ARM -> hand == Hand.MAIN_HAND;
            case LEFT_ARM -> hand == Hand.OFF_HAND;
            case BOTH_ARMS, HELD_ITEM, ARMS_AND_ITEM -> true;
        };
    }

    public boolean affectsHeldItem(Arm arm) {
        return switch (this) {
            case USE_ANIMATION_DEFAULT, HELD_ITEM, ARMS_AND_ITEM -> true;
            case RIGHT_ARM -> arm == Arm.RIGHT;
            case LEFT_ARM -> arm == Arm.LEFT;
            case BOTH_ARMS -> true;
        };
    }
}
