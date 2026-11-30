package org.comp2059.pong.control;

import java.util.concurrent.atomic.AtomicLong;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.GameSession.Control;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PongSessionControllerTest {
    private final AtomicLong nanos = new AtomicLong();
    private final PongSessionController game = new PongSessionController(790, 419, nanos::get);

    @AfterEach
    void close() {
        game.close();
    }

    @Test
    @DisplayName("TC-016.1 Rendering snapshots and sessions remain independent")
    void keepsRenderingStateReadOnlyAndSessionsIndependent() {
        GameSession.Snapshot saved = game.snapshot();
        try (PongSessionController second = new PongSessionController(400, 200, nanos::get)) {
            game.start();
            assertTrue(game.press(Control.LEFT_DOWN));
            assertTrue(game.press(Control.RIGHT_UP));
            assertAll(
                    () -> assertEquals(213, game.snapshot().getLeftPaddle().getY()),
                    () -> assertEquals(95, game.snapshot().getRightPaddle().getY()),
                    () -> assertEquals(154, saved.getLeftPaddle().getY()),
                    () -> assertEquals(395, saved.getBallX()),
                    () -> assertEquals(209, saved.getBallY()),
                    () -> assertEquals(6, saved.getBallRadius()),
                    () -> assertEquals(3, saved.getPlayfield().getLeft()),
                    () -> assertEquals(787, saved.getPlayfield().getRight()),
                    () -> assertEquals(0, saved.getLeftScore()),
                    () -> assertEquals(0, saved.getRightScore())
            );
            second.start();
            second.press(Control.LEFT_DOWN);
            second.reset();
            assertEquals(213, game.snapshot().getLeftPaddle().getY());
            assertEquals(787, game.snapshot().getPlayfield().getRight());
        }
    }

    @Test
    @DisplayName("TC-016.2 Ball ticks and held-input repeats keep separate deadlines")
    void respectsBallAndInputDeadlines() {
        game.start();
        at(9);
        assertBallAtCentre();
        at(10);
        assertEquals(6, Math.abs(game.snapshot().getBallX() - 395));
        assertEquals(6, Math.abs(game.snapshot().getBallY() - 209));
        assertTrue(game.press(Control.LEFT_DOWN));
        assertEquals(213, game.snapshot().getLeftPaddle().getY());
        at(259);
        assertFalse(game.press(Control.LEFT_DOWN), "OS repeat is ignored");
        assertEquals(213, game.snapshot().getLeftPaddle().getY());
        at(260);
        assertEquals(272, game.snapshot().getLeftPaddle().getY());
        at(299);
        assertEquals(272, game.snapshot().getLeftPaddle().getY());
        at(300);
        assertEquals(306, game.snapshot().getLeftPaddle().getY(), "movement clamps at the lower bound");
        game.release(Control.LEFT_DOWN);
        assertTrue(game.press(Control.LEFT_UP));
        assertEquals(247, game.snapshot().getLeftPaddle().getY());
        game.clearHeldControls();
        at(600);
        assertEquals(247, game.snapshot().getLeftPaddle().getY(), "focus cleanup stops movement away from a boundary");
    }

    @Test
    @DisplayName("TC-016.3 Paddles repeat while the replacement waits the full 1500 ms")
    void keepsInputActiveDuringTheFullServeWait() {
        long pointTime = reachFirstPoint();
        assertTrue(game.isWaitingForServe());
        assertBallAtCentre();
        game.press(Control.LEFT_DOWN);
        int afterPress = game.snapshot().getLeftPaddle().getY();
        at(pointTime + 250);
        assertTrue(game.snapshot().getLeftPaddle().getY() > afterPress);
        assertBallAtCentre();
        at(pointTime + 1499);
        assertBallAtCentre();
        assertTrue(game.isWaitingForServe());
        at(pointTime + 1500);
        assertFalse(game.isWaitingForServe());
        assertEquals(6, Math.abs(game.snapshot().getBallX() - 395));
        assertEquals(6, Math.abs(game.snapshot().getBallY() - 209));
        assertEquals(1, totalScore());
    }

    @Test
    @DisplayName("TC-016.4 Reset and close cancel pending advancement and input")
    void resetAndCloseCancelPendingWork() {
        long pointTime = reachFirstPoint();
        game.reset();
        at(pointTime + 2000);
        assertBallAtCentre();
        assertEquals(0, totalScore());
        assertFalse(game.isRunning());
        assertFalse(game.isWaitingForServe());
        assertFalse(game.press(Control.LEFT_DOWN));
        game.start();
        at(pointTime + 2010);
        assertEquals(6, Math.abs(game.snapshot().getBallX() - 395));
        game.press(Control.RIGHT_DOWN);
        game.close();
        GameSession.Snapshot stopped = game.snapshot();
        at(pointTime + 7000);
        assertAll(
                () -> assertEquals(stopped.getBallX(), game.snapshot().getBallX()),
                () -> assertEquals(stopped.getBallY(), game.snapshot().getBallY()),
                () -> assertEquals(stopped.getRightPaddle().getY(), game.snapshot().getRightPaddle().getY()),
                () -> assertFalse(game.press(Control.LEFT_UP)),
                () -> assertFalse(game.isRunning()),
                () -> assertThrows(IllegalStateException.class, game::start)
        );
    }

    private long reachFirstPoint() {
        game.start();
        game.press(Control.LEFT_UP);
        game.press(Control.RIGHT_UP);
        at(250);
        at(290);
        game.release(Control.LEFT_UP);
        game.release(Control.RIGHT_UP);
        for (long time = 300; time <= 3000; time += 10) {
            at(time);
            if (totalScore() == 1) {
                return time;
            }
        }
        fail("a normal diagonal serve should miss the paddles moved to the top");
        return -1;
    }

    private void at(long millis) {
        nanos.set(millis * 1_000_000L);
        game.pulse();
    }

    private void assertBallAtCentre() {
        assertEquals(395, game.snapshot().getBallX());
        assertEquals(209, game.snapshot().getBallY());
    }

    private int totalScore() {
        return game.snapshot().getLeftScore() + game.snapshot().getRightScore();
    }
}
