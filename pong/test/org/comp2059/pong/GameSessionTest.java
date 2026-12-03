package org.comp2059.pong;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import org.comp2059.pong.GameSession.Control;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.comp2059.pong.CollisionFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {
    private static final int MISS_Y = 70;
    private static final int LEFT_MISS_X = 8;
    private static final int RIGHT_MISS_X = 782;
    private final GameSession game = new GameSession();

    @BeforeEach
    void setUp() {
        game.reset(790, 419);
    }

    @ParameterizedTest(name = "TC-007.{0} Cross the {1} scoring line between ticks")
    @CsvSource({"1, left, 10, -6, 4, 0:1", "2, right, 780, 6, 786, 1:0"})
    void scoresOnTickAfterCrossing(int caseNumber, String side, int x, int dx, int afterX, String expectedScore) {
        Ball incoming = placeBall(x, dx);
        controlledTick();
        assertAll(
                () -> assertSame(incoming, game.ball(), "first tick keeps the original ball"),
                () -> assertEquals(new Point(afterX, MISS_Y), incoming.getLocation(), "first tick position"),
                () -> assertEquals("0:0", score(), "first tick score")
        );
        controlledTick();
        assertScored(expectedScore, incoming, "TC-007." + caseNumber + " " + side + " crossing");
    }

    @ParameterizedTest(name = "TC-007.{0} {1}")
    @CsvSource({
            "3, Left tangency, 9, -6, 0:1",
            "4, Right tangency, 781, 6, 1:0",
            "5, One pixel across the left line, 8, -6, 0:1",
            "6, One pixel across the right line, 782, 6, 1:0",
            "7, Whole ball beyond the left line, -4, -6, 0:1",
            "8, Whole ball beyond the right line, 794, 6, 1:0",
            "9, Left miss with inward velocity, -4, 6, 0:1",
            "10, Right miss with inward velocity, 794, -6, 1:0",
            "11, Left miss with zero velocity, -4, 0, 0:1",
            "12, Right miss with zero velocity, 794, 0, 1:0"
    })
    void awardsPointToOpponentOfMiss(int caseNumber, String scenario, int x, int dx, String expectedScore) {
        Ball incoming = placeBall(x, dx);
        controlledTick();
        assertScored(expectedScore, incoming, "TC-007." + caseNumber + " " + scenario);
    }

    @Test
    @DisplayName("TC-007.13 Add two points to the left player's score")
    void accumulatesLeftScore() {
        scoreMiss(RIGHT_MISS_X, 6, "1:0");
        scoreMiss(RIGHT_MISS_X, 6, "2:0");
    }

    @Test
    @DisplayName("TC-007.14 Add two points to the right player's score")
    void accumulatesRightScore() {
        scoreMiss(LEFT_MISS_X, -6, "0:1");
        scoreMiss(LEFT_MISS_X, -6, "0:2");
    }

    @Test
    @DisplayName("TC-007.15 Preserve the other player's score on alternating misses")
    void accumulatesScoresIndependently() {
        scoreAlternatingPoints();
    }

    @Test
    @DisplayName("TC-007.16 Count one point across subsequent ticks")
    void doesNotCountSameMissTwice() {
        scoreMiss(RIGHT_MISS_X, 6, "1:0");
        Ball replacement = game.ball();
        for (int tick = 1; tick <= 3; tick++) {
            controlledTick();
            assertSame(replacement, game.ball(), "active ball after tick " + tick);
            assertEquals("1:0", score(), "score after tick " + tick);
        }
    }

    @Test
    @DisplayName("TC-007.18 Replace the scored ball with a fresh serve ball")
    void createsBallWithNormalServeSpeed() {
        scoreMiss(RIGHT_MISS_X, 6, "1:0");
        Ball replacement = game.ball();
        Point2D.Double speed = velocity(replacement);
        assertAll(
                () -> assertEquals(12, replacement.getAsRectangle().width, "diameter"),
                () -> assertEquals(12, replacement.getAsRectangle().height, "diameter"),
                () -> assertEquals(6.0, Math.abs(speed.x), "horizontal speed"),
                () -> assertEquals(6.0, Math.abs(speed.y), "vertical speed")
        );
    }

    @Test
    @DisplayName("TC-007.19 Preserve both paddles after a point")
    void keepsPaddlePositionsAndEnabledStates() {
        Paddle left = paddle(0);
        Paddle right = paddle(1);
        left.move(12);
        right.move(-12);
        right.setEnabled(false);
        Rectangle beforeLeft = left.getBounds();
        Rectangle beforeRight = right.getBounds();
        scoreMiss(RIGHT_MISS_X, 6, "1:0");
        assertAll(
                () -> assertEquals(beforeLeft, paddle(0).getBounds(), "left bounds"),
                () -> assertEquals(beforeRight, paddle(1).getBounds(), "right bounds"),
                () -> assertTrue((Boolean) read(Paddle.class, paddle(0), "enabled"), "left enabled"),
                () -> assertFalse((Boolean) read(Paddle.class, paddle(1), "enabled"), "right disabled")
        );
    }

    @Test
    @DisplayName("TC-007.20 Keep the replacement ball centred at the end of the scoring tick")
    void keepsReplacementCentredInScoringTick() {
        Point launch = game.ball().getLocation();
        scoreMiss(RIGHT_MISS_X, 6, "1:0");
        assertEquals(launch, game.ball().getLocation(), "replacement ball starts at the launch centre");
    }

    @Test
    @DisplayName("TC-007.23 / TC-007.24 Reset clears scores and restores the initial layout")
    void resetRestoresScoresBallAndPaddles() {
        GameSession.Snapshot initial = game.snapshot();
        Ball previous = game.ball();
        paddle(0).move(12);
        paddle(1).move(-12);
        scoreAlternatingPoints();
        game.reset(790, 419);
        assertAll(
                () -> assertEquals("0:0", score()),
                () -> assertNotSame(previous, game.ball()),
                () -> assertEquals(new Point(initial.getBallX(), initial.getBallY()), game.ball().getLocation()),
                () -> assertEquals(initial.getLeftPaddle().getY(), paddle(0).getY()),
                () -> assertEquals(initial.getRightPaddle().getY(), paddle(1).getY()),
                () -> assertFalse(game.hold(Control.LEFT_DOWN), "reset disables input until Start")
        );
    }

    @ParameterizedTest(name = "TC-007.25 Reset clears {0}")
    @EnumSource(Control.class)
    void resetClearsEveryHeldDirection(Control control) {
        game.start();
        assertTrue(game.hold(control));
        assertTrue(game.isHeld(control));
        game.reset(790, 419);
        for (Control direction : Control.values()) {
            assertFalse(game.isHeld(direction));
        }
        assertFalse(game.hold(control));
        game.start();
        game.advanceHeldControls(10_000_000L);
        assertEquals(154, paddle(0).getY());
        assertEquals(154, paddle(1).getY());
        assertTrue(game.hold(control), "a fresh press is accepted after restart");
    }

    @Test
    @DisplayName("TC-007.30 The laid-out session starts with valid geometry and zero scores")
    void initializesPlayableLayout() {
        assertAll(
                () -> assertEquals(new Point(395, 209), game.ball().getLocation()),
                () -> assertEquals(6, game.ball().getRadius()),
                () -> assertFalse(game.ball().collidesWithBoundaryHorizontal()),
                () -> assertFalse(game.ball().collidesWithBoundaryVertical()),
                () -> assertEquals(new Rectangle(5, 154, 10, 110), paddle(0).getBounds()),
                () -> assertEquals(new Rectangle(775, 154, 10, 110), paddle(1).getBounds()),
                () -> assertEquals("0:0", score())
        );
    }

    @Test
    @DisplayName("TC-005.22 First session serve advances six pixels on both axes")
    void firstServeMovesSixPixelsOnBothAxes() {
        Point before = game.ball().getLocation();
        assertFalse(game.advanceTick());
        Point after = game.ball().getLocation();
        assertEquals(6, Math.abs(after.x - before.x));
        assertEquals(6, Math.abs(after.y - before.y));
    }

    @Test
    @DisplayName("TC-015.1 A second session reset preserves the first session's ball and bounds")
    void resettingSecondSessionPreservesFirst() {
        Ball first = game.ball();
        Point before = first.getLocation();
        GameSession second = new GameSession();
        second.reset(400, 200);
        assertSame(first, game.ball());
        assertEquals(new Point(395, 209), before);
        assertEquals(before, first.getLocation());
        assertFalse(first.collidesWithBoundaryHorizontal());
        assertFalse(first.collidesWithBoundaryVertical());
        assertEquals(787, game.snapshot().getPlayfield().getRight());
        assertEquals(397, second.snapshot().getPlayfield().getRight());
    }

    @Test
    @DisplayName("TC-015.2 Continuous input moves only its owning session")
    void inputStaysLocalToEachSession() {
        GameSession second = new GameSession();
        second.reset(400, 200);
        game.start();
        second.start();
        int secondY = second.paddle(0).getY();
        second.hold(Control.LEFT_DOWN);
        second.advanceHeldControls(10_000_000L);
        assertEquals(secondY + 6, second.paddle(0).getY());
        assertEquals(154, paddle(0).getY());
        assertEquals(154, paddle(1).getY());
        assertEquals(secondY, second.paddle(1).getY());
        game.hold(Control.LEFT_DOWN);
        game.advanceHeldControls(10_000_000L);
        assertEquals(160, paddle(0).getY());
        assertEquals(154, paddle(1).getY());
        assertEquals(secondY + 6, second.paddle(0).getY());
        assertEquals(secondY, second.paddle(1).getY());
    }

    @Test
    @DisplayName("TC-015.3 Scoring and reset stay local to each session")
    void scoresAndResetStayLocalToEachSession() {
        GameSession second = new GameSession();
        second.reset(400, 200);
        scoreMiss(LEFT_MISS_X, -6, "0:1");
        second.ball().setLocation(392, 20);
        second.ball().setSpeed(6, 0);
        assertTrue(second.advanceTick());
        assertEquals(1, second.leftScore());
        assertEquals(0, second.rightScore());
        assertEquals("0:1", score());
        Ball first = game.ball();
        Point before = first.getLocation();
        second.reset(400, 200);
        assertEquals(0, second.leftScore() + second.rightScore());
        assertEquals("0:1", score());
        assertSame(first, game.ball());
        assertEquals(before, first.getLocation());
    }

    private void scoreAlternatingPoints() {
        scoreMiss(RIGHT_MISS_X, 6, "1:0");
        scoreMiss(LEFT_MISS_X, -6, "1:1");
        scoreMiss(RIGHT_MISS_X, 6, "2:1");
    }

    private void scoreMiss(int x, int dx, String expectedScore) {
        Ball incoming = placeBall(x, dx);
        controlledTick();
        assertScored(expectedScore, incoming);
    }

    private Ball placeBall(int x, int dx) {
        Ball incoming = game.ball();
        incoming.setLocation(x, MISS_Y);
        incoming.setSpeed(dx, 0);
        return incoming;
    }

    private void controlledTick() {
        game.advanceTick();
    }

    private void assertScored(String expectedScore, Ball incoming) {
        assertScored(expectedScore, incoming, "Scoring tick");
    }

    private void assertScored(String expectedScore, Ball incoming, String scenario) {
        assertAll(scenario,
                () -> assertEquals(expectedScore, score()),
                () -> assertNotSame(incoming, game.ball())
        );
    }

    private String score() {
        return game.leftScore() + ":" + game.rightScore();
    }

    private Paddle paddle(int index) {
        return game.paddle(index);
    }
}
