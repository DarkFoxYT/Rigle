package net.itg.rigle.api.animation;

import org.joml.Vector3f;

public record RigleBonePose(Vector3f rotationDegrees, Vector3f position) {
    public RigleBonePose {
        rotationDegrees = new Vector3f(rotationDegrees);
        position = new Vector3f(position);
    }
}
