package org.comp2059.pong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.comp2059.pong.CollisionFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class GameSessionCollisionTest {
    @Test
    @DisplayName("TC-006.14 Left face tangency results in one rebound")
    void reboundsOnceAtLeftFace() {
        withSession(21, 200, -6, 2, fixture -> assertFaceRebound(14, fixture, 0, 1));
    }

    @Test
    @DisplayName("TC-006.15 Right face tangency results in one rebound")
    void reboundsOnceAtRightFace() {
        withSession(769, 200, 6, -2, fixture -> assertFaceRebound(15, fixture, 1, -1));
    }

    @Test
    @DisplayName("TC-006.26 Record displacement during a wall rebound tick")
    void recordsDisplacementAfterWallRebound() {
        withSession(100, 9, 3, -4, fixture -> {
            recordTick(26, fixture);
            assertBallRemainsInPlay(fixture);
            assertFalse(fixture.ball.collidesWithBoundaryHorizontal(), "top-wall contact should be cleared");
            assertEquals(1, fixture.ball.getDirectionY(), "outgoing vertical direction");
        });
    }

    @Test
    @DisplayName("TC-006.27 Record displacement during a paddle rebound tick")
    void recordsDisplacementAfterPaddleRebound() {
        withSession(20, 200, -6, 2, fixture -> {
            recordTick(27, fixture);
            assertBallRemainsInPlay(fixture);
            assertFalse(fixture.ball.collidesWithPaddle(fixture.paddle(0)), "paddle contact should be cleared");
            assertEquals(1, fixture.ball.getDirectionX(), "outgoing horizontal direction");
        });
    }

    @Test
    @DisplayName("TC-006.28 Clear the top wall and left paddle in one tick")
    void resolvesTopWallAndLeftPaddleContact() {
        withSession(20, 8, -3, -4, fixture -> {
            Paddle paddle = fixture.paddle(0);
            paddle.setLocation(5, 3);
            assertCombinedContactClears(28, fixture, paddle, 1);
        });
    }

    @Test
    @DisplayName("TC-006.29 Clear the bottom wall and right paddle in one tick")
    void resolvesBottomWallAndRightPaddleContact() {
        withSession(770, 411, 3, 4, fixture -> {
            Paddle paddle = fixture.paddle(1);
            paddle.setLocation(775, 306);
            assertCombinedContactClears(29, fixture, paddle, -1);
        });
    }

    @Test
    @DisplayName("TC-006.30 Left paddle contact takes priority over scoring")
    void leftPaddleHitDoesNotScore() {
        withSession(8, 200, -6, 0, fixture -> {
            fixture.paddle(0).setLocation(5, 154);
            assertPaddleHitTakesPriority(30, fixture, 0, 1);
        });
    }

    @Test
    @DisplayName("TC-006.31 Right paddle contact clears the scoring line")
    void rightPaddleHitClearingLineDoesNotScore() {
        withSession(786, 200, 6, 0, fixture -> {
            fixture.paddle(1).setLocation(790, 154);
            assertPaddleHitTakesPriority(31, fixture, 1, -1);
        });
    }

    @Test
    @DisplayName("TC-006.32 Right paddle contact keeps the ball in play near the scoring line")
    void rightPaddleHitNearScoringLineDoesNotScore() {
        withSession(788, 200, 6, 0, fixture -> {
            fixture.paddle(1).setLocation(790, 154);
            assertPaddleHitTakesPriority(32, fixture, 1, -1);
        });
    }

    @Test
    @DisplayName("TC-006.33 An aligned shot reaches the default right paddle before scoring")
    void alignedBallCanReachDefaultRightPaddle() {
        withSession(764, 188, 6, 6, true, fixture -> {
            printObservation(33, "default right paddle: " + fixture.paddle(1).getBounds());
            assertReboundsBeforeScoring(33, fixture, 4, -1);
        });
    }

    @Test
    @DisplayName("TC-006.34 Detect a corner crossing between two clear samples")
    void detectsCornerCrossingWithinSpeedLimit() {
        withSession(22, 149, -6, -6, fixture -> {
            Paddle paddle = fixture.paddle(0);
            // At its closest approach the centre is (4, -4) relative to the corner.
            // The first radius-6 contact is sqrt(2) pixels earlier on each axis.
            double normalX = (4 + Math.sqrt(2)) / 6;
            double normalY = (-4 + Math.sqrt(2)) / 6;
            fixture.tick();
            String first = fixture.describe();
            fixture.tick();
            printObservation(34, "corner trajectory: " + first + " -> " + fixture.describe());

            assertBallRemainsInPlay(fixture);
            Point2D.Double outgoing = velocity(fixture.ball);
            Point centre = fixture.ball.getLocation();
            double outwardSpeed = outgoing.x * normalX + outgoing.y * normalY;
            double outwardPosition = (centre.x - paddle.getMaxX()) * normalX
                    + (centre.y - paddle.getMinY()) * normalY;
            // getLocation() truncates the centre to whole pixels.
            assertAll(
                    () -> assertTrue(outwardSpeed >= 0 && outgoing.distanceSq(0, 0) > 0,
                            "the ball should move away from or along the contact surface: " + fixture.describe()),
                    () -> assertTrue(outwardPosition >= 6 - Math.sqrt(2),
                            "the ball should stay on the field side of the contact plane: " + fixture.describe())
            );
        });
    }

    @Test
    @DisplayName("TC-006.35 An overspeed ball cannot skip the left paddle and score")
    void overspeedBallReboundsBeforeScoring() {
        withSession(30, 200, -40, 0, fixture -> assertReboundsBeforeScoring(35, fixture, 12, 1));
    }

    @Test
    @DisplayName("TC-006.36 Record top-wall contact reached during a tick")
    void resolvesTopContactReachedDuringTick() {
        withSession(100, 13, 3, -6, fixture -> assertWallCrossingResolves(36, fixture, 1));
    }

    @Test
    @DisplayName("TC-006.37 Record bottom-wall contact reached during a tick")
    void resolvesBottomContactReachedDuringTick() {
        withSession(100, 406, 3, 6, fixture -> assertWallCrossingResolves(37, fixture, -1));
    }

    @ParameterizedTest(name = "TC-006.38 {0}")
    @CsvSource({
            "Top wall and left line, 10, 9, -6, -6, 0, 1",
            "Top wall and right line, 780, 9, 6, -6, 1, 0",
            "Bottom wall and left line, 10, 410, -6, 6, 0, 1",
            "Bottom wall and right line, 780, 410, 6, 6, 1, 0"
    })
    void awardsOnePointWhenWallReboundReachesScoringLine(
            String scenario, int x, int y, int dx, int dy, int leftScore, int rightScore) {
        withSession(x, y, dx, dy, fixture -> {
            assertTrue(fixture.ball.collidesWithBoundaryHorizontal(), "ball starts in wall contact");
            assertFalse(fixture.ball.collidesWithBoundaryVertical(), "ball starts clear of the scoring line");
            assertFalse(fixture.ball.collidesWithPaddle(fixture.paddle(0)), "ball starts clear of the left paddle");
            assertFalse(fixture.ball.collidesWithPaddle(fixture.paddle(1)), "ball starts clear of the right paddle");

            fixture.tick();
            String crossingTick = fixture.describe();
            assertBallRemainsInPlay(fixture);
            assertTrue(fixture.ball.collidesWithBoundaryVertical(), "the crossing tick reaches the scoring line");

            fixture.tick();
            Ball replacement = fixture.game.ball();
            printObservation(38, scenario + ", crossing tick: " + crossingTick
                    + ", scoring tick two: " + fixture.describe());
            assertAll(
                    () -> assertNotSame(fixture.ball, replacement, "the missed ball should be replaced"),
                    () -> assertEquals(leftScore, fixture.game.leftScore(), "left score after the miss"),
                    () -> assertEquals(rightScore, fixture.game.rightScore(), "right score after the miss")
            );

            fixture.tick();
            assertAll(
                    () -> assertSame(replacement, fixture.game.ball(), "one ball replacement"),
                    () -> assertEquals(leftScore, fixture.game.leftScore(), "no additional left point"),
                    () -> assertEquals(rightScore, fixture.game.rightScore(), "no additional right point")
            );
        });
    }

    @Test
    @Timeout(2)
    @DisplayName("TC-006.39 Wall and paddle-corner contact does not stop play")
    void continuesAfterWallAndPaddleCornerContact() {
        withSession(19, 9, -6, -6, fixture -> {
            Paddle paddle = fixture.paddle(0);
            paddle.setLocation(5, 11);
            assertTrue(fixture.ball.collidesWithBoundaryHorizontal(), "initial wall contact");
            assertTrue(fixture.ball.collidesWithPaddle(paddle), "initial paddle-corner overlap");

            List<String> path = new ArrayList<>();
            path.add(fixture.describe());
            Point beforeTick = fixture.ball.getLocation();
            for (int tick = 0; tick < 6; tick++) {
                beforeTick = fixture.ball.getLocation();
                fixture.tick();
                path.add(fixture.describe());
                assertBallRemainsInPlay(fixture);
            }
            printObservation(39, "ball trajectory: " + String.join(" -> ", path));
            assertNotEquals(beforeTick, fixture.ball.getLocation(), "the ball still moves on tick six");
            assertNotEquals(new Point2D.Double(), velocity(fixture.ball), "the ball keeps a non-zero velocity");
            assertFalse(fixture.ball.collidesWithPaddle(paddle), "the ball clears the paddle corner");
        });
    }

    private static void assertFaceRebound(int caseNumber, SessionFixture fixture, int paddle, int direction) {
        boolean contactAtStart = fixture.ball.collidesWithPaddle(fixture.paddle(paddle));
        fixture.tick();
        String first = fixture.describe();
        int firstDirection = fixture.ball.getDirectionX();
        fixture.tick();
        int secondDirection = fixture.ball.getDirectionX();
        Point secondPosition = fixture.ball.getLocation();

        printObservation(caseNumber, "face tangency, initial contact: " + contactAtStart
                + ", tick one: " + first + ", tick two: " + fixture.describe());
        assertBallRemainsInPlay(fixture);
        assertFalse(fixture.ball.collidesWithPaddle(fixture.paddle(paddle)), "paddle contact should be cleared");
        assertTrue(firstDirection == -direction || firstDirection == direction, "horizontal motion on tick one");
        assertEquals(direction, secondDirection, "outgoing horizontal direction by tick two");

        fixture.tick();
        assertBallRemainsInPlay(fixture);
        assertEquals(direction, fixture.ball.getDirectionX(), "the next tick should not reverse again");
        assertTrue(direction * (fixture.ball.getLocation().x - secondPosition.x) > 0,
                "the ball should continue moving into the field");
    }

    private static void recordTick(int caseNumber, SessionFixture fixture) {
        Point before = fixture.ball.getLocation();
        Point2D.Double incoming = velocity(fixture.ball);
        fixture.tick();
        Point after = fixture.ball.getLocation();

        printObservation(caseNumber, "collision tick, before " + before + ", velocity " + incoming
                + ", after " + fixture.describe() + ", displacement " + new Point(after.x - before.x, after.y - before.y));
    }

    private static void assertCombinedContactClears(
            int caseNumber, SessionFixture fixture, Paddle paddle, int direction) {
        assertTrue(fixture.ball.collidesWithBoundaryHorizontal(), "initial wall overlap");
        assertTrue(fixture.ball.collidesWithPaddle(paddle), "initial paddle overlap");

        recordTick(caseNumber, fixture);
        assertBallRemainsInPlay(fixture);
        assertAll(
                () -> assertFalse(fixture.ball.collidesWithBoundaryHorizontal(), "wall overlap cleared"),
                () -> assertFalse(fixture.ball.collidesWithPaddle(paddle), "paddle overlap cleared"),
                () -> assertEquals(direction, fixture.ball.getDirectionX(), "outgoing horizontal direction"),
                () -> assertEquals(direction, fixture.ball.getDirectionY(), "outgoing vertical direction")
        );
    }

    private static void assertPaddleHitTakesPriority(
            int caseNumber, SessionFixture fixture, int paddle, int direction) {
        assertTrue(fixture.ball.collidesWithBoundaryVertical(), "ball overlaps the scoring line");
        assertTrue(fixture.ball.collidesWithPaddle(fixture.paddle(paddle)), "ball overlaps the paddle");

        recordTick(caseNumber, fixture);
        assertBallRemainsInPlay(fixture);
        assertEquals(direction, fixture.ball.getDirectionX(), "outgoing horizontal direction");
    }

    private static void assertReboundsBeforeScoring(
            int caseNumber, SessionFixture fixture, int ticks, int direction) {
        List<String> path = new ArrayList<>();
        path.add(fixture.describe());
        for (int tick = 0; tick < ticks; tick++) {
            fixture.tick();
            path.add(fixture.describe());
            if (fixture.game.ball() != fixture.ball || fixture.ball.getDirectionX() == direction
                    || fixture.game.leftScore() != 0 || fixture.game.rightScore() != 0) {
                break;
            }
        }
        printObservation(caseNumber, "ball trajectory: " + String.join(" -> ", path));
        assertBallRemainsInPlay(fixture);
        assertEquals(direction, fixture.ball.getDirectionX(), "outgoing horizontal direction: " + fixture.describe());
    }

    private static void assertWallCrossingResolves(int caseNumber, SessionFixture fixture, int direction) {
        assertFalse(fixture.ball.collidesWithBoundaryHorizontal(), "ball starts clear of the wall");
        fixture.tick();
        String first = fixture.describe();
        boolean overlap = fixture.ball.collidesWithBoundaryHorizontal();
        fixture.tick();

        printObservation(caseNumber, "wall crossing, first tick: " + first + ", overlap: " + overlap
                + ", second tick: " + fixture.describe());
        assertBallRemainsInPlay(fixture);
        assertFalse(fixture.ball.collidesWithBoundaryHorizontal(), "wall overlap cleared");
        assertEquals(direction, fixture.ball.getDirectionY(), "outgoing vertical direction");
    }

    private static void assertBallRemainsInPlay(SessionFixture fixture) {
        String state = fixture.describe();
        assertAll(
                () -> assertSame(fixture.ball, fixture.game.ball(), "original ball stays in play: " + state),
                () -> assertEquals(0, fixture.game.leftScore(), "left score: " + state),
                () -> assertEquals(0, fixture.game.rightScore(), "right score: " + state)
        );
    }

    private static void withSession(int x, int y, int dx, int dy, Consumer<SessionFixture> check) {
        withSession(x, y, dx, dy, false, check);
    }

    private static void withSession(
            int x, int y, int dx, int dy, boolean keepResetPaddles, Consumer<SessionFixture> check) {
        SessionFixture fixture = new SessionFixture(x, y, dx, dy);
        if (!keepResetPaddles) {
            fixture.paddle(0).setLocation(5, 150);
            fixture.paddle(1).setLocation(775, 150);
        }
        check.accept(fixture);
    }

    private static final class SessionFixture {
        private final GameSession game = new GameSession();
        private final Ball ball;

        SessionFixture(int x, int y, int dx, int dy) {
            game.reset(790, 419);

            ball = game.ball();
            ball.setLocation(x, y);
            ball.setSpeed(dx, dy);
        }

        Paddle paddle(int index) {
            return game.paddle(index);
        }

        void tick() {
            game.advanceTick();
        }

        String describe() {
            Ball current = game.ball();
            String state = current.getLocation() + ", velocity " + velocity(current) + ", score "
                    + game.leftScore() + ":" + game.rightScore();
            if (current != ball) {
                state += ", original ball replaced at " + ball.getLocation() + ", velocity " + velocity(ball);
            }
            return state;
        }
    }
}
