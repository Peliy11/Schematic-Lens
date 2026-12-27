package dev.lenslook.look;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Turns the player's view a little every frame, the same way moving the mouse does. */
final class ViewTurner {
    private static final double LONGEST_FRAME_SECONDS = 0.05;
    /** The game turns the view this many degrees per unit of mouse movement. */
    private static final double DEGREES_PER_MOUSE_UNIT = 0.15;
    private long lastFrame;

    void turnTowards(Minecraft client, BlockPos block) {
        LocalPlayer player = client.player;
        Vec3 eye = player.getEyePosition(client.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        Aim now = new Aim(player.getYRot(), player.getXRot());
        Aim next = SmoothTurn.step(now, Aim.at(eye, Vec3.atCenterOf(block), now.yaw()), secondsSinceLastFrame());
        player.turn((next.yaw() - now.yaw()) / DEGREES_PER_MOUSE_UNIT,
                (next.pitch() - now.pitch()) / DEGREES_PER_MOUSE_UNIT);
    }

    /** Capped, so the view doesn't jump after a freeze or when switched on. */
    private double secondsSinceLastFrame() {
        long now = System.nanoTime();
        double seconds = (now - lastFrame) / 1e9;
        lastFrame = now;
        return Math.min(seconds, LONGEST_FRAME_SECONDS);
    }
}
