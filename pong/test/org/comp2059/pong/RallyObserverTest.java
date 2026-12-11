package org.comp2059.pong;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-012.4.5 One immutable completion notification per rally")
class RallyObserverTest {
    @Test
    void duplicateRegistrationDoesNotDuplicateCompletions() {
        GameSession game = game();
        List<RoundResult> events = new ArrayList<>();
        RoundObserver observer = events::add;
        assertTrue(game.addRoundObserver(observer));
        assertFalse(game.addRoundObserver(observer));
        assertTrue(events.isEmpty(), "registration is not a completed rally");
        miss(game, true);
        assertEquals(1, events.size());
        assertEquals(1, events.get(0).getLeftScore());
        assertEquals(395, game.snapshot().getBallX());
        game.advanceTick();
        game.snapshot();
        assertEquals(1, events.size());
    }

    @Test
    void winningPointPublishesOnceAndStopsFurtherScoring() {
        GameSession game = game();
        List<RoundResult> events = new ArrayList<>();
        game.addRoundObserver(events::add);
        for (int i = 0; i < 11; i++) miss(game, true);
        assertEquals(11, events.size());
        assertTrue(events.get(10).isGameComplete());
        game.ball().setLocation(782, 70);
        game.ball().setSpeed(6, 0);
        for (int i = 0; i < 20; i++) assertFalse(game.advanceTick());
        assertEquals(11, events.size());
        assertEquals(11, game.snapshot().getLeftScore());
        game.start();
        assertFalse(game.hold(GameSession.Control.LEFT_DOWN));
    }

    @Test
    void resetAndRemovalDoNotInventCompletions() {
        GameSession game = game();
        List<RoundResult> events = new ArrayList<>();
        RoundObserver observer = events::add;
        game.addRoundObserver(observer);
        game.reset(790, 419);
        assertTrue(events.isEmpty());
        miss(game, false);
        RoundResult saved = events.get(0);
        game.reset(790, 419);
        assertEquals(1, events.size());
        game.removeRoundObserver(observer);
        game.removeRoundObserver(observer);
        miss(game, true);
        assertEquals(1, events.size());
        assertEquals(0, saved.getLeftScore());
        assertEquals(1, saved.getRightScore());
    }

    @Test
    void subscriptionsCanCancelDuringNotification() {
        GameSession game = game();
        List<String> calls = new ArrayList<>();
        RoundObserver second = result -> calls.add("second");
        game.addRoundObserver(result -> {
            calls.add("first");
            game.removeRoundObserver(second);
        });
        game.addRoundObserver(second);
        game.addRoundObserver(result -> calls.add("third"));
        miss(game, false);
        assertEquals(java.util.Arrays.asList("first", "third"), calls);
        game.clearRoundObservers();
        miss(game, true);
        assertEquals(2, calls.size());
    }

    @Test
    void separateSessionsAndNullValidation() {
        GameSession game = game();
        GameSession other = game();
        List<RoundResult> calls = new ArrayList<>();
        game.addRoundObserver(calls::add);
        miss(other, true);
        assertTrue(calls.isEmpty());
        assertThrows(NullPointerException.class, () -> game.addRoundObserver(null));
    }

    static GameSession game() {
        GameSession game = new GameSession();
        game.reset(790, 419);
        return game;
    }

    static void miss(GameSession game, boolean leftScores) {
        game.ball().setLocation(leftScores ? 782 : 8, 70);
        game.ball().setSpeed(leftScores ? 6 : -6, 0);
        assertTrue(game.advanceTick());
    }
}
