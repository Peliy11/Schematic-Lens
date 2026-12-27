package dev.lenslook.look;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmoothTurnTest {

    private static Aim turn(Aim from, Aim to, double seconds, int fps) {
        for (int i = 0; i < seconds * fps; i++) from = SmoothTurn.step(from, to, 1.0 / fps);
        return from;
    }

    @Test
    void turnsTheShortWayAndArrives() {
        Aim end = turn(new Aim(170, 0), new Aim(-170, 45), 2, 60);
        assertEquals(190, end.yaw(), 0.1);
        assertEquals(45, end.pitch(), 0.1);
    }

    @Test
    void neverJumpsOrOvershoots() {
        Aim view = new Aim(0, 0);
        for (int i = 0; i < 300; i++) {
            Aim next = SmoothTurn.step(view, new Aim(179, 0), 1.0 / 60);
            assertTrue(next.yaw() >= view.yaw() && next.yaw() <= 179.001, "overshot");
            assertTrue(next.yaw() - view.yaw() <= 5.001, "jumped");
            view = next;
        }
    }

    @Test
    void looksTheSameAtAnyFrameRate() {
        Aim slow = turn(new Aim(0, 0), new Aim(120, 30), 0.5, 30);
        Aim fast = turn(new Aim(0, 0), new Aim(120, 30), 0.5, 240);
        assertEquals(slow.yaw(), fast.yaw(), 3);
    }
}
