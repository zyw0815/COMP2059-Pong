package org.comp2059.pong.control;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.RoundResult;
import org.comp2059.pong.RoundObserver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PongSessionCountdownTest {
    private final AtomicLong now = new AtomicLong();
    private final PongSessionController game = new PongSessionController(790, 419, now::get);

    @AfterEach void close() { game.close(); }

    @Test
    @DisplayName("TC-012.4.6 Opening ball waits the complete three seconds")
    void openingWaitAndRepeatedStart() {
        game.start();
        assertTrue(game.isWaitingForServe());
        assertEquals(3, game.getServeCountdown());
        at(2999);
        assertCentre();
        assertEquals(1, game.getServeCountdown());
        game.start();
        at(3000);
        assertFalse(game.isWaitingForServe());
        assertNotEquals(395, game.snapshot().getBallX());
    }

    @Test
    @DisplayName("TC-012.4.6/11 Opening locks paddles and ignores early controls")
    void openingLocksPaddlesUntilFreshInput() {
        game.start();
        for (GameSession.Control control : GameSession.Control.values()) {
            assertFalse(game.press(control));
        }
        at(2999);
        assertCentre();
        assertEquals(154, game.snapshot().getLeftPaddle().getY());
        assertEquals(154, game.snapshot().getRightPaddle().getY());
        at(3000);
        assertFalse(game.isWaitingForServe());
        at(3010);
        assertEquals(154, game.snapshot().getLeftPaddle().getY(), "early input cannot carry into play");
        assertEquals(154, game.snapshot().getRightPaddle().getY());
        assertTrue(game.press(GameSession.Control.LEFT_DOWN));
        assertTrue(game.press(GameSession.Control.RIGHT_UP));
        at(3020);
        assertEquals(160, game.snapshot().getLeftPaddle().getY());
        assertEquals(148, game.snapshot().getRightPaddle().getY());
        game.reset();
        game.start();
        assertFalse(game.press(GameSession.Control.LEFT_DOWN));
        at(6019);
        assertCentre();
        assertEquals(154, game.snapshot().getLeftPaddle().getY());
        at(6020);
        assertTrue(game.press(GameSession.Control.LEFT_DOWN));
    }

    @Test
    @DisplayName("TC-012.4.7 SCORE and the post-point deadline share three seconds")
    void pointWaitUsesOneInterval() {
        long point = reachPoint();
        at(point + 2999);
        assertCentre();
        assertTrue(game.isWaitingForServe());
        at(point + 3000);
        assertFalse(game.isWaitingForServe());
        assertNotEquals(395, game.snapshot().getBallX());
    }

    @Test
    @DisplayName("TC-012.4.8 Delayed SCORE withdrawal holds the ball beyond its deadline")
    void presentationMustWithdrawBeforeServe() {
        long[] token = {-1};
        game.addRoundObserver(result -> token[0] = game.holdServeForPresentation());
        long point = reachPoint();
        assertFalse(game.completeServePresentation(token[0]));
        at(point + 5000);
        assertCentre();
        assertEquals(0, game.getServeCountdown());
        assertTrue(game.isWaitingForServe());
        assertFalse(game.completeServePresentation(token[0] - 1));
        assertTrue(game.completeServePresentation(token[0]));
        game.pulse();
        assertFalse(game.isWaitingForServe());
        assertTrue(Math.abs(game.snapshot().getBallX() - 395) <= 6,
                "a delayed serve must not catch up five ticks in one frame");
    }

    @Test
    @DisplayName("TC-012.4.9 Reset invalidates old presentation tokens")
    void resetCancelsOldPresentation() {
        game.start();
        long oldToken = game.holdServeForPresentation();
        game.reset();
        at(6000);
        assertCentre();
        assertFalse(game.isRunning());
        game.start();
        long token = game.holdServeForPresentation();
        at(9000);
        assertFalse(game.completeServePresentation(oldToken));
        assertCentre();
        assertTrue(game.completeServePresentation(token));
        game.pulse();
        assertNotEquals(395, game.snapshot().getBallX());
    }

    @Test
    @DisplayName("TC-012.4.9 Closing detaches result observers and ignores stale acknowledgements")
    void closeIsFinal() throws Exception {
        List<RoundResult> results = new ArrayList<>();
        game.addRoundObserver(results::add);
        game.start();
        long token = game.holdServeForPresentation();
        GameSession model = model();
        game.close();
        at(10000);
        assertFalse(game.completeServePresentation(token));
        assertCentre();
        assertFalse(game.isWaitingForServe());
        forceMiss(model, true);
        assertTrue(results.isEmpty());
        assertThrows(IllegalStateException.class, () -> game.addRoundObserver(results::add));
    }

    @Test
    @DisplayName("TC-012.4.3/4 A default match ends after one game and restarts cleanly")
    void singleGameMatchRequiresFreshRestart() throws Exception {
        GameSession model = model();
        assertEquals(0, game.snapshot().getGameWinner());
        assertNull(game.snapshot().getLastResult());
        for (int winner = 1; winner <= 2; winner++) {
            game.start();
            for (int i = 0; i < 11; i++) forceMiss(model, winner == 1);
            GameSession.Snapshot completed = game.snapshot();
            RoundResult result = completed.getLastResult();
            assertNotNull(result);
            assertFalse(game.isRunning());
            assertEquals(winner, completed.getGameWinner());
            assertEquals(winner == 1 ? 11 : 0, completed.getLeftScore());
            assertEquals(winner == 2 ? 11 : 0, completed.getRightScore());
            assertTrue(result.isGameComplete());
            assertEquals(11, result.getRoundNumber());
            game.start();
            assertFalse(game.isRunning(), "Start cannot restart a finished game");
            game.reset();
            game.start();
            assertEquals(0, game.snapshot().getLeftScore());
            assertEquals(0, game.snapshot().getRightScore());
            assertEquals(0, game.snapshot().getGameWinner());
            assertNull(game.snapshot().getLastResult());
            assertEquals(winner, completed.getGameWinner(), "captured completion stays immutable");
            assertTrue(result.isGameComplete());
            assertEquals(3, game.getServeCountdown());
        }
    }

    @Test
    @DisplayName("TC-012.4.9 The isolated home demonstration restarts after single-game completion")
    void previewContinuesWithoutHumanResultActions() throws Exception {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            Field field = PongPreviewController.class.getDeclaredField("game");
            field.setAccessible(true);
            PongSessionController demo = (PongSessionController) field.get(preview);
            field = PongSessionController.class.getDeclaredField("session");
            field.setAccessible(true);
            GameSession model = (GameSession) field.get(demo);
            preview.start();
            for (int gameNumber = 0; gameNumber < 2; gameNumber++) {
                for (int point = 0; point < 11; point++) forceMiss(model, true);
                assertFalse(demo.isRunning());
                preview.pulse();
                assertTrue(preview.isRunning());
                assertEquals(0, preview.snapshot().getLeftScore());
            }
            assertEquals(0, preview.snapshot().getRightScore());
            assertEquals(0, preview.snapshot().getGameWinner(), "completed demo games restart cleanly");
            assertNull(preview.snapshot().getLastResult());
            assertEquals(0, game.snapshot().getLeftScore(), "preview cannot change playable state");
        }
    }

    @Test
    @DisplayName("TC-012.4.5 Controller subscriptions are unique and can be detached")
    void controllerPublishesOnlyToCurrentSubscribers() throws Exception {
        List<RoundResult> results = new ArrayList<>();
        RoundObserver observer = results::add;
        assertTrue(game.addRoundObserver(observer));
        assertFalse(game.addRoundObserver(observer));
        forceMiss(model(), true);
        assertEquals(1, results.size());
        game.removeRoundObserver(observer);
        forceMiss(model(), false);
        assertEquals(1, results.size());
    }

    @Test
    @DisplayName("TC-012.4.13 Menu pause preserves the remaining opening countdown")
    void menuPauseFreezesOpeningDeadline() {
        game.start();
        at(1000);
        game.pause();
        game.pause();
        at(11000);
        assertCentre();
        assertEquals(2, game.getServeCountdown());
        assertFalse(game.press(GameSession.Control.LEFT_DOWN));
        game.resume();
        at(12999);
        assertCentre();
        at(13000);
        assertFalse(game.isWaitingForServe());
        assertNotEquals(395, game.snapshot().getBallX());
    }

    @Test
    @DisplayName("TC-012.4.13 Pausing active play clears input and prevents catch-up")
    void menuPauseStopsBallAndDiscardsHeldInput() {
        game.start();
        at(3000);
        game.press(GameSession.Control.LEFT_DOWN);
        at(3010);
        game.pause();
        int ballX = game.snapshot().getBallX();
        int paddleY = game.snapshot().getLeftPaddle().getY();
        at(20000);
        assertEquals(ballX, game.snapshot().getBallX());
        assertEquals(paddleY, game.snapshot().getLeftPaddle().getY());
        game.resume();
        game.resume();
        game.pulse();
        assertEquals(ballX, game.snapshot().getBallX(), "paused time must not become overdue ticks");
        at(20010);
        assertEquals(paddleY, game.snapshot().getLeftPaddle().getY(), "resume requires a new press");
        assertNotEquals(ballX, game.snapshot().getBallX());
    }

    @Test
    @DisplayName("TC-012.4.13 SCORE pause keeps both its deadline and presentation gate")
    void menuPausePreservesPointWait() {
        long[] token = {-1};
        game.addRoundObserver(result -> token[0] = game.holdServeForPresentation());
        long point = reachPoint();
        at(point + 1000);
        game.pause();
        at(point + 11000);
        assertEquals(2, game.getServeCountdown());
        assertFalse(game.completeServePresentation(token[0]));
        game.resume();
        at(point + 12999);
        assertFalse(game.completeServePresentation(token[0]));
        assertCentre();
        at(point + 13000);
        assertCentre();
        assertTrue(game.completeServePresentation(token[0]));
        game.pulse();
        assertFalse(game.isWaitingForServe());
    }

    @Test
    @DisplayName("TC-012.4.13 Reset and close cancel paused-session timing")
    void resetAndCloseCancelMenuPause() {
        game.start();
        game.pause();
        at(10000);
        game.reset();
        game.start();
        at(12999);
        assertCentre();
        at(13000);
        assertNotEquals(395, game.snapshot().getBallX());
        game.pause();
        game.close();
        assertThrows(IllegalStateException.class, game::resume);
        assertThrows(IllegalStateException.class, game::pause);
    }

    private long reachPoint() {
        game.start();
        at(3000);
        game.press(GameSession.Control.LEFT_UP);
        game.press(GameSession.Control.RIGHT_UP);
        for (long millis = 3010; millis <= 10000; millis += 10) {
            at(millis);
            if (millis == 3350) game.clearHeldControls();
            if (game.snapshot().getLeftScore() + game.snapshot().getRightScore() == 1) return millis;
        }
        throw new AssertionError("The serve must miss paddles positioned at the top");
    }

    private GameSession model() throws Exception {
        Field field = PongSessionController.class.getDeclaredField("session");
        field.setAccessible(true);
        return (GameSession) field.get(game);
    }

    private static void forceMiss(GameSession model, boolean left) throws Exception {
        Field field = GameSession.class.getDeclaredField("ball");
        field.setAccessible(true);
        org.comp2059.pong.Ball ball = (org.comp2059.pong.Ball) field.get(model);
        ball.setLocation(left ? 782 : 8, 70);
        ball.setSpeed(left ? 6 : -6, 0);
        assertTrue(model.advanceTick());
    }

    private void at(long millis) { now.set(millis * 1_000_000); game.pulse(); }
    private void assertCentre() {
        assertEquals(395, game.snapshot().getBallX());
        assertEquals(209, game.snapshot().getBallY());
    }
}
