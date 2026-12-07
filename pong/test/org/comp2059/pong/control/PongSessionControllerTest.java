package org.comp2059.pong.control;

import java.util.concurrent.atomic.AtomicLong;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.GameSession.Control;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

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
            at(3000);
            assertTrue(game.press(Control.LEFT_DOWN));
            assertTrue(game.press(Control.RIGHT_UP));
            at(3010);
            assertAll(
                    () -> assertEquals(160, game.snapshot().getLeftPaddle().getY()),
                    () -> assertEquals(148, game.snapshot().getRightPaddle().getY()),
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
            assertEquals(160, game.snapshot().getLeftPaddle().getY());
            assertEquals(787, game.snapshot().getPlayfield().getRight());
        }
    }

    @Test
    @DisplayName("TC-016.2 Ball ticks and continuous held input keep their separate timing")
    void respectsBallAndInputDeadlines() {
        game.start();
        at(2999);
        assertBallAtCentre();
        at(3000);
        assertEquals(3, Math.abs(game.snapshot().getBallX() - 395));
        assertEquals(3, Math.abs(game.snapshot().getBallY() - 209));
        assertTrue(game.press(Control.LEFT_DOWN));
        assertEquals(154, game.snapshot().getLeftPaddle().getY());
        for (long time = 20; time <= 110; time += 10) {
            at(time + 2990);
        }
        assertFalse(game.press(Control.LEFT_DOWN), "OS repeat is ignored");
        assertEquals(214, game.snapshot().getLeftPaddle().getY());
        at(3110);
        assertEquals(220, game.snapshot().getLeftPaddle().getY());
        game.release(Control.LEFT_DOWN);
        assertTrue(game.press(Control.LEFT_UP));
        at(3120);
        assertEquals(214, game.snapshot().getLeftPaddle().getY());
        game.clearHeldControls();
        at(3590);
        assertEquals(214, game.snapshot().getLeftPaddle().getY(), "focus cleanup stops movement away from a boundary");
    }

    @Test
    @DisplayName("TC-016.3 Paddles repeat while the replacement waits the full 3000 ms")
    void keepsInputActiveDuringTheFullServeWait() {
        long pointTime = reachFirstPoint();
        assertTrue(game.isWaitingForServe());
        assertBallAtCentre();
        game.press(Control.LEFT_DOWN);
        int afterPress = game.snapshot().getLeftPaddle().getY();
        at(pointTime + 250);
        assertTrue(game.snapshot().getLeftPaddle().getY() > afterPress);
        assertBallAtCentre();
        at(pointTime + GameSession.SERVE_DELAY_MILLIS - 1);
        assertBallAtCentre();
        assertTrue(game.isWaitingForServe());
        at(pointTime + GameSession.SERVE_DELAY_MILLIS);
        assertFalse(game.isWaitingForServe());
        assertEquals(3, Math.abs(game.snapshot().getBallX() - 395));
        assertEquals(3, Math.abs(game.snapshot().getBallY() - 209));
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
        assertBallAtCentre();
        at(pointTime + 5000);
        assertEquals(3, Math.abs(game.snapshot().getBallX() - 395));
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

    @Test
    @DisplayName("TC-007.29 Start cannot bypass a pending serve")
    void repeatedStartPreservesPendingServe() {
        long point = reachFirstPoint();
        GameSession.Snapshot waiting = game.snapshot();
        game.start();
        at(point + GameSession.SERVE_DELAY_MILLIS - 1);
        assertTrue(game.isWaitingForServe());
        assertBallAtCentre();
        assertEquals(waiting.getLeftScore(), game.snapshot().getLeftScore());
        assertEquals(waiting.getRightScore(), game.snapshot().getRightScore());
        at(point + GameSession.SERVE_DELAY_MILLIS);
        assertFalse(game.isWaitingForServe());
        assertEquals(1, totalScore());
    }

    @Test
    @DisplayName("TC-007.27 / TC-007.28 Reset cancels an old serve and restart schedules a fresh wait")
    void restartAfterPendingServeSchedulesFreshPoint() {
        long point = reachFirstPoint();
        game.reset();
        at(point + 2000);
        assertBallAtCentre();
        assertEquals(0, totalScore());
        assertFalse(game.isWaitingForServe());
        long nextPoint = reachFirstPoint();
        assertTrue(nextPoint > point + 2000);
        assertEquals(1, totalScore());
        at(nextPoint + GameSession.SERVE_DELAY_MILLIS - 1);
        assertBallAtCentre();
        assertTrue(game.isWaitingForServe());
        at(nextPoint + GameSession.SERVE_DELAY_MILLIS);
        assertFalse(game.isWaitingForServe());
    }

    @ParameterizedTest(name = "TC-010.9 / TC-015.4 Closing a second controller clears {0} locally")
    @EnumSource(Control.class)
    void closingSecondControllerPreservesFirst(Control control) {
        try (PongSessionController second = new PongSessionController(400, 200, nanos::get)) {
            game.start();
            second.start();
            at(3000);
            second.pulse();
            game.press(Control.LEFT_DOWN);
            second.press(control);
            at(3010);
            second.pulse();
            second.close();
            GameSession.Snapshot stopped = second.snapshot();
            GameSession.Snapshot running = game.snapshot();
            at(3020);
            second.pulse();
            assertTrue(game.isRunning());
            assertEquals(running.getLeftPaddle().getY() + 6, game.snapshot().getLeftPaddle().getY());
            assertFalse(second.isRunning());
            assertFalse(second.press(control));
            assertFalse(second.isWaitingForServe());
            assertEquals(stopped.getBallX(), second.snapshot().getBallX());
            assertEquals(stopped.getBallY(), second.snapshot().getBallY());
            assertEquals(stopped.getLeftPaddle().getY(), second.snapshot().getLeftPaddle().getY());
            assertEquals(stopped.getRightPaddle().getY(), second.snapshot().getRightPaddle().getY());
        }
    }

    private long reachFirstPoint() {
        long start = nanos.get() / 1_000_000L;
        game.start();
        at(start + 3000);
        game.press(Control.LEFT_UP);
        game.press(Control.RIGHT_UP);
        for (long time = 3010; time <= 3350; time += 10) {
            at(start + time);
        }
        game.release(Control.LEFT_UP);
        game.release(Control.RIGHT_UP);
        for (long time = 3360; time <= 8000; time += 10) {
            at(start + time);
            if (totalScore() == 1) {
                return start + time;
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
