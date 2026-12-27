package dev.lenslook.look;

import net.minecraft.world.phys.Vec3;

/** A view direction in degrees. */
record Aim(float yaw, float pitch) {
    private static final double STRAIGHT_UP_OR_DOWN = 0.5;

    /** Looks from one point at another. Almost straight up or down any yaw will do, so {@code currentYaw} is kept. */
    static Aim at(Vec3 eye, Vec3 target, float currentYaw) {
        Vec3 d = target.subtract(eye);
        double flat = d.horizontalDistance();
        double yaw = flat < STRAIGHT_UP_OR_DOWN ? currentYaw : Math.toDegrees(Math.atan2(-d.x, d.z));
        return new Aim((float) yaw, (float) -Math.toDegrees(Math.atan2(d.y, flat)));
    }
}
