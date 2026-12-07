package org.comp2059.pong.control;

import java.util.concurrent.atomic.AtomicLong;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.GameSession.Snapshot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PongSessionControllerMovementTest {
    // Isolate movement timing; the dedicated countdown suite covers the opening lock.
    private final AtomicLong clock = new AtomicLong();
    private final PongSessionController game = new PongSessionController(790, 419, clock::get, 0);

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
        advanceTo(10);
        assertEquals(160, leftY());
        advanceTo(20);
        assertEquals(166, leftY());
        advanceTo(100);
        assertEquals(214, leftY(), "held movement must not wait 250 ms");
    }

    @Test
    @DisplayName("TC-016.8 Equal elapsed time gives equal travel across pulse intervals")
    void matchesDistanceAcrossPulseIntervals() {
        for (long interval : new long[]{5, 7, 10, 13, 20, 40}) {
            AtomicLong now = new AtomicLong();
            try (PongSessionController other = new PongSessionController(790, 419, now::get, 0)) {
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
        advanceTo(100);
        assertEquals(214, leftY());
        assertFalse(game.press(Control.LEFT_DOWN));
        assertFalse(game.press(Control.LEFT_DOWN));
        assertEquals(214, leftY());
        advanceTo(200);
        assertEquals(274, leftY());
    }

    @Test
    @DisplayName("TC-016.10 Opposite keys cancel only their own player's movement")
    void keepsPlayersIndependentWhenOpposed() {
        game.start();
        game.press(Control.LEFT_DOWN);
        game.press(Control.RIGHT_UP);
        advanceTo(100);
        assertEquals(214, leftY());
        assertEquals(94, rightY());
        game.press(Control.LEFT_UP);
        advanceTo(200);
        assertEquals(214, leftY());
        assertEquals(34, rightY());
        game.release(Control.LEFT_DOWN);
        advanceTo(300);
        assertEquals(154, leftY());
        assertEquals(3, rightY());
        game.release(Control.LEFT_UP);
        game.release(Control.RIGHT_UP);
        advanceTo(400);
        assertEquals(154, leftY());
        assertEquals(3, rightY());
        game.reset();
        game.start();
        game.press(Control.RIGHT_UP);
        game.press(Control.RIGHT_DOWN);
        game.press(Control.LEFT_UP);
        advanceTo(500);
        assertEquals(154, rightY(), "right opposites cancel independently");
        assertEquals(94, leftY());
        game.release(Control.RIGHT_UP);
        game.release(Control.LEFT_UP);
        advanceTo(600);
        assertEquals(214, rightY(), "releasing one opposite resumes the other");
        assertEquals(94, leftY());
    }

    @Test
    @DisplayName("TC-016.11 Focus cleanup discards held input and its elapsed-time backlog")
    void clearsMovementOnFocusLoss() {
        game.start();
        game.press(Control.LEFT_DOWN);
        game.press(Control.RIGHT_UP);
        advanceTo(100);
        assertEquals(214, leftY());
        assertEquals(94, rightY());
        game.clearHeldControls();
        advanceTo(400);
        assertEquals(214, leftY());
        assertEquals(94, rightY());
        game.press(Control.LEFT_DOWN);
        advanceTo(410);
        assertEquals(220, leftY());
        assertEquals(94, rightY());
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
        advanceTo(1500);
        assertEquals(306, leftY());
        game.release(Control.LEFT_DOWN);
        game.press(Control.LEFT_UP);
        advanceTo(1510);
        assertEquals(300, leftY(), "outward motion must not be stored at the boundary");
    }

    @ParameterizedTest(name = "TC-008.4 / TC-009.13 {0} is local and gated by Start")
    @EnumSource(Control.class)
    void gatesEachDirectionAndMovesOnlyItsPaddle(Control control) {
        assertFalse(game.press(control));
        advanceTo(10);
        assertEquals(154, leftY());
        assertEquals(154, rightY());
        game.start();
        Snapshot before = game.snapshot();
        assertTrue(game.press(control));
        assertEquals(154, leftY(), "a press records state without a jump");
        assertEquals(154, rightY());
        advanceTo(20);
        boolean leftControl = control == Control.LEFT_UP || control == Control.LEFT_DOWN;
        int moved = control == Control.LEFT_UP || control == Control.RIGHT_UP ? 148 : 160;
        int left = leftControl ? moved : 154;
        int right = leftControl ? 154 : moved;
        assertEquals(left, leftY());
        assertEquals(right, rightY());
        Snapshot after = game.snapshot();
        assertAll(
                () -> assertEquals(before.getLeftPaddle().getX(), after.getLeftPaddle().getX()),
                () -> assertEquals(before.getRightPaddle().getX(), after.getRightPaddle().getX()),
                () -> assertEquals(before.getLeftPaddle().getWidth(), after.getLeftPaddle().getWidth()),
                () -> assertEquals(before.getLeftPaddle().getHeight(), after.getLeftPaddle().getHeight()),
                () -> assertEquals(before.getRightPaddle().getWidth(), after.getRightPaddle().getWidth()),
                () -> assertEquals(before.getRightPaddle().getHeight(), after.getRightPaddle().getHeight())
        );
        game.release(control);
        advanceTo(30);
        assertEquals(left, leftY());
        assertEquals(right, rightY());
        game.reset();
        assertFalse(game.press(control));
        advanceTo(40);
        assertEquals(154, leftY());
        assertEquals(154, rightY());
    }

    @ParameterizedTest(name = "TC-009.10 / TC-009.15 {0} remains independent of {1}")
    @CsvSource({"LEFT_UP, RIGHT_UP, -1, -1", "LEFT_UP, RIGHT_DOWN, -1, 1",
            "LEFT_DOWN, RIGHT_UP, 1, -1", "LEFT_DOWN, RIGHT_DOWN, 1, 1"})
    void releasingOtherPlayerPreservesHeldMovement(Control left, Control right, int dyLeft, int dyRight) {
        game.start();
        game.press(left);
        game.press(right);
        assertEquals(154, leftY(), "a second player press adds no immediate movement");
        assertEquals(154, rightY());
        advanceTo(10);
        assertEquals(154 + 6 * dyLeft, leftY());
        assertEquals(154 + 6 * dyRight, rightY());
        assertFalse(game.press(right), "an OS repeat is not a fresh press");
        assertEquals(154 + 6 * dyLeft, leftY(), "right repeat adds no left movement");
        assertEquals(154 + 6 * dyRight, rightY());
        game.release(right);
        advanceTo(20);
        assertEquals(154 + 12 * dyLeft, leftY());
        assertEquals(154 + 6 * dyRight, rightY());
    }

    private void advanceTo(long targetMillis) {
        long currentMillis = clock.get() / 1_000_000L;
        while (currentMillis < targetMillis) {
            currentMillis = Math.min(targetMillis, currentMillis + 10);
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
