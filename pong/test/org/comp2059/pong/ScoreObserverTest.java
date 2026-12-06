package org.comp2059.pong;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-017.2 Score subscriptions and completed updates")
class ScoreObserverTest {
    private final GameSession game = new GameSession();

    @Test
    void registersOnceAndPublishesCompletedPointAndReset() {
        game.reset(790, 419);
        List<String> events = new ArrayList<>();
        ScoreObserver observer = (left, right) -> {
            GameSession.Snapshot state = game.snapshot();
            assertEquals(left, state.getLeftScore());
            assertEquals(right, state.getRightScore());
            assertEquals(395, state.getBallX(), "replacement is ready before publication");
            assertEquals(209, state.getBallY());
            events.add(left + ":" + right);
        };
        assertTrue(game.addScoreObserver(observer));
        assertFalse(game.addScoreObserver(observer));
        miss(782, 6);
        miss(8, -6);
        game.reset(790, 419);
        assertEquals(Arrays.asList("0:0", "1:0", "1:1", "0:0"), events);
    }

    @Test
    void ordinaryMovementDoesNotPublishScores() {
        game.reset(790, 419);
        List<String> events = new ArrayList<>();
        game.addScoreObserver((left, right) -> events.add(left + ":" + right));
        game.start();
        game.hold(GameSession.Control.LEFT_DOWN);
        game.advanceHeldControls(10_000_000);
        assertFalse(game.advanceTick());
        game.snapshot();
        game.stop();
        assertEquals(Collections.singletonList("0:0"), events);
    }

    @Test
    void removalAndDisposalStopUpdates() {
        game.reset(790, 419);
        List<String> events = new ArrayList<>();
        ScoreObserver observer = (left, right) -> events.add(left + ":" + right);
        game.addScoreObserver(observer);
        game.removeScoreObserver(observer);
        game.removeScoreObserver(observer);
        game.reset(790, 419);
        assertEquals(Collections.singletonList("0:0"), events);
        game.addScoreObserver(observer);
        game.clearScoreObservers();
        game.clearScoreObservers();
        miss(782, 6);
        assertEquals(Arrays.asList("0:0", "0:0"), events);
    }

    @Test
    void cancellationDuringNotificationPreservesOrder() {
        game.reset(790, 419);
        List<String> events = new ArrayList<>();
        ScoreObserver second = (left, right) -> events.add("second");
        game.addScoreObserver((left, right) -> {
            events.add("first");
            if (left > 0) {
                game.removeScoreObserver(second);
            }
        });
        game.addScoreObserver(second);
        game.addScoreObserver((left, right) -> events.add("third"));
        events.clear();
        miss(782, 6);
        assertEquals(Arrays.asList("first", "third"), events);
    }

    @Test
    void sessionsKeepSubscriptionsIndependent() {
        GameSession other = new GameSession();
        game.reset(790, 419);
        other.reset(600, 300);
        List<String> events = new ArrayList<>();
        game.addScoreObserver((left, right) -> events.add(left + ":" + right));
        other.reset(400, 250);
        game.clearScoreObservers();
        other.addScoreObserver((left, right) -> events.add("other"));
        miss(782, 6);
        assertEquals(Arrays.asList("0:0", "other"), events);
    }

    @Test
    void rejectsNullObserver() {
        assertThrows(NullPointerException.class, () -> game.addScoreObserver(null));
    }

    private void miss(int x, int dx) {
        game.ball().setLocation(x, 70);
        game.ball().setSpeed(dx, 0);
        assertTrue(game.advanceTick());
    }
}
