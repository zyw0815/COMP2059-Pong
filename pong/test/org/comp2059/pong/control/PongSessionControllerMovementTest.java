package org.comp2059.pong.control;

import java.util.concurrent.atomic.AtomicLong;
import org.comp2059.pong.GameSession.Control;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PongSessionControllerMovementTest {
    private final AtomicLong clock = new AtomicLong();
    private final PongSessionController game = new PongSessionController(790, 419, clock::get);

    @AfterEach
    void close() {
        game.close();
    }

    @Test
    @DisplayName("TC-016.7 Held input starts without a large jump or repeat delay")
    void startsWithoutJumpOrRepeatDelay() {
        game.start();
        assertTrue(game.press(Control.LEFT_DOWN));
        assertEquals(154, leftY(), "a key event must not apply the legacy 59-pixel step");
        advanceTo(10, 10);
        assertEquals(160, leftY());
        advanceTo(20, 10);
        assertEquals(166, leftY());
        advanceTo(100, 10);
        assertEquals(214, leftY(), "held movement must not wait 250 ms");
    }

    @Test
    @DisplayName("TC-016.8 Equal elapsed time gives equal travel across pulse intervals")
    void matchesDistanceAcrossPulseIntervals() {
        for (long interval : new long[]{5, 7, 10, 13, 20, 40}) {
            AtomicLong now = new AtomicLong();
            try (PongSessionController other = new PongSessionController(790, 419, now::get)) {
                other.start();
                other.press(Control.LEFT_DOWN);
                long time = 0;
                while (time < 200) {
                    time = Math.min(200, time + interval);
                    now.set(time * 1_000_000L);
                    other.pulse();
                }
                assertEquals(274, other.snapshot().getLeftPaddle().getY(),
                        "200 ms at 600 px/s with " + interval + " ms pulses");
            }
        }
    }

    @Test
    @DisplayName("TC-016.9 OS key repeats add neither jumps nor another waiting period")
    void ignoresRepeatedPresses() {
        game.start();
        game.press(Control.LEFT_DOWN);
        advanceTo(100, 10);
        assertEquals(214, leftY());
        assertFalse(game.press(Control.LEFT_DOWN));
        assertFalse(game.press(Control.LEFT_DOWN));
        assertEquals(214, leftY());
        advanceTo(200, 10);
        assertEquals(274, leftY());
    }

    @Test
    @DisplayName("TC-016.10 Opposite keys cancel only their own player's movement")
    void keepsPlayersIndependentWhenOpposed() {
        game.start();
        game.press(Control.LEFT_DOWN);
        game.press(Control.RIGHT_UP);
        advanceTo(100, 10);
        assertEquals(214, leftY());
        assertEquals(94, rightY());
        game.press(Control.LEFT_UP);
        advanceTo(200, 10);
        assertEquals(214, leftY());
        assertEquals(34, rightY());
        game.release(Control.LEFT_DOWN);
        advanceTo(300, 10);
        assertEquals(154, leftY());
        assertEquals(3, rightY());
        game.release(Control.LEFT_UP);
        game.release(Control.RIGHT_UP);
        advanceTo(400, 10);
        assertEquals(154, leftY());
        assertEquals(3, rightY());
    }

    @Test
    @DisplayName("TC-016.11 Focus cleanup discards held input and its elapsed-time backlog")
    void clearsMovementOnFocusLoss() {
        game.start();
        game.press(Control.LEFT_DOWN);
        advanceTo(100, 10);
        assertEquals(214, leftY());
        game.clearHeldControls();
        advanceTo(400, 10);
        assertEquals(214, leftY());
        game.press(Control.LEFT_DOWN);
        advanceTo(410, 10);
        assertEquals(220, leftY());
    }

    @Test
    @DisplayName("TC-016.12 Catch-up is bounded and a clamped paddle can reverse immediately")
    void boundsCatchUpAndReversesAtLimit() {
        game.start();
        game.press(Control.LEFT_DOWN);
        clock.set(500_000_000L);
        game.pulse();
        assertEquals(184, leftY(), "a resumed pulse advances at most 50 ms of input");
        game.reset();
        game.start();
        game.press(Control.LEFT_DOWN);
        advanceTo(1500, 10);
        assertEquals(306, leftY());
        game.release(Control.LEFT_DOWN);
        game.press(Control.LEFT_UP);
        advanceTo(1510, 10);
        assertEquals(300, leftY(), "outward motion must not be stored at the boundary");
    }

    private void advanceTo(long targetMillis, long intervalMillis) {
        long currentMillis = clock.get() / 1_000_000L;
        while (currentMillis < targetMillis) {
            currentMillis = Math.min(targetMillis, currentMillis + intervalMillis);
            clock.set(currentMillis * 1_000_000L);
            game.pulse();
        }
    }

    private int leftY() {
        return game.snapshot().getLeftPaddle().getY();
    }

    private int rightY() {
        return game.snapshot().getRightPaddle().getY();
    }
}
