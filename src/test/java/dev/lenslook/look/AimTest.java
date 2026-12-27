package dev.lenslook.look;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AimTest {

    @Test
    void keepsTheYawStraightAboveTheTarget() {
        assertEquals(123f, Aim.at(new Vec3(0.2, 10, 0.1), Vec3.ZERO, 123f).yaw());
        assertEquals(90f, Aim.at(new Vec3(0, 10, 0), Vec3.ZERO, 123f).pitch());
    }

    /** Minecraft's own rotation-to-direction must point back at the target. */
    @Test
    void looksStraightAtTheTarget() {
        Random random = new Random(1);
        for (int i = 0; i < 1000; i++) {
            Vec3 eye = new Vec3(random.nextDouble(-50, 50), random.nextDouble(-50, 50), random.nextDouble(-50, 50));
            Vec3 target = new Vec3(random.nextDouble(-50, 50), random.nextDouble(-50, 50), random.nextDouble(-50, 50));
            Aim aim = Aim.at(eye, target, 0);
            Vec3 look = Vec3.directionFromRotation(aim.pitch(), aim.yaw());
            if (target.subtract(eye).horizontalDistance() < 0.5) continue;
            assertEquals(1.0, look.dot(target.subtract(eye).normalize()), 1e-4);
        }
    }
}
