package dev.lenslook.look;

import net.minecraft.util.Mth;

/** Turns a view gradually, slowing down as it arrives. Looks the same at any frame rate. */
final class SmoothTurn {
    /** Higher is slower and softer. */
    private static final double SOFTNESS_SECONDS = 0.15;
    private static final double MAX_DEGREES_PER_SECOND = 300;

    private SmoothTurn() {}

    /** The view after turning from one aim towards another for a short time, the short way round. */
    static Aim step(Aim from, Aim to, double seconds) {
        double yaw = Mth.wrapDegrees(to.yaw() - from.yaw());
        double pitch = to.pitch() - from.pitch();
        double left = Math.hypot(yaw, pitch);
        if (left == 0) return from;
        double turn = Math.min(left * (1 - Math.exp(-seconds / SOFTNESS_SECONDS)), MAX_DEGREES_PER_SECOND * seconds);
        return new Aim((float) (from.yaw() + yaw * turn / left), (float) (from.pitch() + pitch * turn / left));
    }
}
