package org.comp2059.pong.control;

import java.util.concurrent.atomic.AtomicLong;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import org.comp2059.pong.ScoreObserver;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.GameSession.Control;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PongGameFlowTest {
    @Test
    @DisplayName("TC-017.2 A replacement owns fresh score subscriptions")
    void replacementRejectsRetiredScoreSubscriptions() {
        try (PongGameFlow flow = new PongGameFlow(790, 419)) {
            PongSessionController old = flow.openGame();
            List<String> events = new ArrayList<>();
            ScoreObserver observer = (left, right) -> events.add(left + ":" + right);
            assertTrue(old.addScoreObserver(observer));
            assertFalse(old.addScoreObserver(observer));
            PongSessionController fresh = flow.openGame();
            fresh.reset();
            assertEquals(Collections.singletonList("0:0"), events);
            assertThrows(IllegalStateException.class, () -> old.addScoreObserver(observer));
            old.removeScoreObserver(observer);
            assertTrue(fresh.addScoreObserver(observer));
            fresh.reset();
            assertEquals(Arrays.asList("0:0", "0:0", "0:0"), events);
        }
    }

    @Test
    @DisplayName("TC-011.1 Leaving during a serve closes the old session and new play starts clean")
    void leaveDuringServeStartsCleanGame() {
        AtomicLong clock = new AtomicLong();
        try (PongGameFlow flow = new PongGameFlow(790, 419, clock::get)) {
            PongSessionController old = flow.openGame();
            old.start();
            pulse(old, clock, 3000);
            old.press(Control.LEFT_UP);
            old.press(Control.RIGHT_UP);
            for (long time = 3010; time <= 3350; time += 10) {
                pulse(old, clock, time);
            }
            old.clearHeldControls();
            for (long time = 3360; time <= 10000 && old.snapshot().getLeftScore() + old.snapshot().getRightScore() == 0; time += 10) {
                pulse(old, clock, time);
            }
            assertTrue(old.isWaitingForServe(), "the old session must have a pending serve");
            assertEquals(1, old.snapshot().getLeftScore() + old.snapshot().getRightScore(),
                    "this is a post-point wait, not the opening countdown");
            old.press(Control.LEFT_DOWN);
            flow.leaveGame();
            GameSession.Snapshot stopped = old.snapshot();
            clock.addAndGet(2_000_000_000L);
            old.pulse();
            assertFalse(old.isRunning());
            assertFalse(old.isWaitingForServe());
            assertEquals(stopped.getBallX(), old.snapshot().getBallX());
            assertEquals(stopped.getLeftPaddle().getY(), old.snapshot().getLeftPaddle().getY());
            assertThrows(IllegalStateException.class, old::start);
            PongSessionController fresh = flow.openGame();
            assertEquals(0, fresh.snapshot().getLeftScore() + fresh.snapshot().getRightScore());
            assertEquals(395, fresh.snapshot().getBallX());
            assertEquals(209, fresh.snapshot().getBallY());
            fresh.start();
            int initialY = fresh.snapshot().getLeftPaddle().getY();
            clock.addAndGet(300_000_000L);
            fresh.pulse();
            assertEquals(initialY, fresh.snapshot().getLeftPaddle().getY(), "old input must not reach the new game");
            assertFalse(fresh.press(Control.LEFT_DOWN), "opening input is locked");
            clock.addAndGet(2_700_000_000L);
            fresh.pulse();
            assertTrue(fresh.press(Control.LEFT_DOWN));
            clock.addAndGet(10_000_000L);
            fresh.pulse();
            assertTrue(fresh.snapshot().getLeftPaddle().getY() > initialY);
        }
    }

    @Test
    @DisplayName("TC-011.2 Replacing a game disposes the previous controller")
    void replacementDisposesPreviousGame() {
        AtomicLong clock = new AtomicLong();
        try (PongGameFlow flow = new PongGameFlow(790, 419, clock::get)) {
            PongSessionController old = flow.openGame();
            old.start();
            pulse(old, clock, 3000);
            old.press(Control.RIGHT_DOWN);
            clock.set(3_010_000_000L);
            old.pulse();
            assertEquals(160, old.snapshot().getRightPaddle().getY());
            PongSessionController fresh = flow.openGame();
            assertNotSame(old, fresh);
            assertFalse(old.isRunning());
            assertFalse(old.press(Control.LEFT_UP));
            assertThrows(IllegalStateException.class, old::reset);
            assertFalse(fresh.isRunning());
            assertEquals(154, fresh.snapshot().getRightPaddle().getY());
        }
    }

    @Test
    @DisplayName("TC-011.3 Closing the application flow is final and idempotent")
    void closePreventsReopening() {
        PongGameFlow flow = new PongGameFlow(790, 419);
        PongSessionController game = flow.openGame();
        game.start();
        flow.close();
        flow.close();
        flow.leaveGame();
        assertFalse(game.isRunning());
        assertFalse(game.press(Control.LEFT_UP));
        assertThrows(IllegalStateException.class, flow::openGame);
    }

    private void pulse(PongSessionController game, AtomicLong clock, long millis) {
        clock.set(millis * 1_000_000L);
        game.pulse();
    }
}
