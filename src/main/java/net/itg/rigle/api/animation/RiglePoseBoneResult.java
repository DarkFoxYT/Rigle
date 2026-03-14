package net.itg.rigle.api.animation;

import org.joml.Vector3f;

public final class RiglePoseBoneResult {
    private final Vector3f rotationSum = new Vector3f();
    private final Vector3f positionSum = new Vector3f();
    private float totalWeight;
    private float overrideWeight;

    public void accumulate(Vector3f rotationDegrees, Vector3f position, float weight, boolean overrideVanilla) {
        if (weight <= 0.0F) {
            return;
        }

        this.rotationSum.add(new Vector3f(rotationDegrees).mul(weight));
        this.positionSum.add(new Vector3f(position).mul(weight));
        this.totalWeight += weight;

        if (overrideVanilla) {
            this.overrideWeight += weight;
        }
    }

    public float totalWeight() {
        return this.totalWeight;
    }

    public float overrideRatio() {
        if (this.totalWeight <= 0.0F) {
            return 0.0F;
        }

        return this.overrideWeight / this.totalWeight;
    }

    public Vector3f averageRotationDegrees() {
        if (this.totalWeight <= 0.0F) {
            return new Vector3f();
        }

        return new Vector3f(this.rotationSum).mul(1.0F / this.totalWeight);
    }

    public Vector3f averagePosition() {
        if (this.totalWeight <= 0.0F) {
            return new Vector3f();
        }

        return new Vector3f(this.positionSum).mul(1.0F / this.totalWeight);
    }
}
