package org.comp2059.pong;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.RADIUS;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.ballAt;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.leftPaddle;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.rightPaddle;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.printObservation;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.velocity;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BallCollisionTest {
    private Runnable restoreBounds;

    @BeforeEach
    void setFieldBounds() {
        restoreBounds = saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
        Ball.setTableBounds(3, 787, 3, 416);
    }

    @AfterEach
    void restoreFieldBounds() {
        restoreBounds.run();
    }

    @Test
    @DisplayName("TC-006.1 No contact one pixel below the top wall")
    void leavesBallUnchangedBeforeTopWall() {
        assertWallClear(10, -4);
    }

    @Test
    @DisplayName("TC-006.2 No contact one pixel above the bottom wall")
    void leavesBallUnchangedBeforeBottomWall() {
        assertWallClear(409, 4);
    }

    @Test
    @DisplayName("TC-006.3 Rebound at exact top-wall contact")
    void reflectsAtTopWall() {
        assertWallRebound(9, -4);
    }

    @Test
    @DisplayName("TC-006.4 Rebound at exact bottom-wall contact")
    void reflectsAtBottomWall() {
        assertWallRebound(410, 4);
    }

    @Test
    @DisplayName("TC-006.5 Top-wall overlap separates once")
    void resolvesTopWallOverlapOnce() {
        assertWallOverlapClearsOnce(7, -4);
    }

    @Test
    @DisplayName("TC-006.6 Bottom-wall overlap separates once")
    void resolvesBottomWallOverlapOnce() {
        assertWallOverlapClearsOnce(412, 4);
    }

    @Test
    @DisplayName("TC-006.11 Left paddle reflects the approaching ball")
    void reflectsFromLeftPaddleFront() {
        Ball ball = ballAt(20, 200, -6, 2);
        assertFrontRebound(ball, leftPaddle(), 6, 2);
    }

    @Test
    @DisplayName("TC-006.12 In-bounds right paddle reflects the approaching ball")
    void reflectsFromRightPaddleFront() {
        Ball ball = ballAt(770, 200, 6, -2);
        assertFrontRebound(ball, rightPaddle(), -6, -2);
    }

    @Test
    @DisplayName("TC-006.13 No early rebound one pixel before the paddle face")
    void leavesBallUnchangedBeforePaddle() {
        assertPaddleMiss(22, 200, -6, 0);
    }

    @Test
    @DisplayName("TC-006.16 No rebound when the ball clears the top of the paddle")
    void clearsTopOfPaddle() {
        assertPaddleMiss(20, 143, -6, 0);
    }

    @Test
    @DisplayName("TC-006.17 No rebound when the ball clears the bottom of the paddle")
    void clearsBottomOfPaddle() {
        assertPaddleMiss(20, 267, -6, 0);
    }

    @Test
    @DisplayName("TC-006.18 Observe the exit from a vertical top-face contact")
    void observesTopFaceContact() {
        observeShortFaceContact(18, 145, 4);
    }

    @Test
    @DisplayName("TC-006.19 Observe the exit from a vertical bottom-face contact")
    void observesBottomFaceContact() {
        observeShortFaceContact(19, 265, -4);
    }

    @Test
    @DisplayName("TC-006.20 Circle overlaps the paddle corner")
    void detectsTruePaddleCornerContact() {
        Paddle paddle = leftPaddle();
        Ball ball = ballAt(19, 146, -3, 4);

        assertTrue(ball.collidesWithPaddle(paddle), "the ball overlaps the corner");
        ball.collisionPaddle(paddle);

        printObservation(20, "after corner contact: " + ball.getLocation() + ", velocity " + velocity(ball));
        assertFalse(ball.collidesWithPaddle(paddle), "the ball should separate from the corner");
    }

    @Test
    @DisplayName("TC-006.21 Circle clears the corner despite bounding-square overlap")
    void avoidsFalseCornerRebound() {
        assertPaddleMiss(20, 145, -4, -4);
    }

    @Test
    @DisplayName("TC-006.22 Ball already moving away from the left paddle is not reversed")
    void preservesMotionAwayFromLeftPaddle() {
        assertSeparatingBallKeepsDirection(ballAt(20, 200, 6, 0), leftPaddle(), 1);
    }

    @Test
    @DisplayName("TC-006.23 Ball already moving away from the right paddle is not reversed")
    void preservesMotionAwayFromRightPaddle() {
        assertSeparatingBallKeepsDirection(ballAt(770, 200, -6, 0), rightPaddle(), -1);
    }

    @Test
    @DisplayName("TC-006.24 Deep paddle overlap separates on the field side")
    void resolvesDeepPaddleOverlapOnce() {
        Paddle paddle = leftPaddle();
        Ball ball = ballAt(10, 200, -3, 1);
        assertTrue(ball.collidesWithPaddle(paddle), "the ball starts inside the paddle");

        ball.collisionPaddle(paddle);
        Point separated = ball.getLocation();
        printObservation(24, "horizontal separation: " + (separated.x - 10) + " pixels");
        assertTrue(separated.x >= paddle.getMaxX() + RADIUS, "separated on the field side: " + separated);
        assertFalse(ball.collidesWithPaddle(paddle), "deep overlap cleared");
        Point2D.Double separationVelocity = velocity(ball);
        assertEquals(1, ball.getDirectionX(), "the ball leaves towards the field");

        ball.collisionPaddle(paddle);
        assertAll(
                () -> assertEquals(separated, ball.getLocation(), "the second check should not move the ball"),
                () -> assertEquals(separationVelocity, velocity(ball), "the second check should preserve velocity")
        );
    }

    private static void assertWallClear(int y, int dy) {
        Ball ball = ballAt(100, y, 3, dy);
        boolean contact = ball.collidesWithBoundaryHorizontal();

        ball.collisionBoundaryHorizontal();

        assertAll(
                () -> assertFalse(contact, "pre-move wall contact"),
                () -> assertEquals(new Point(100, y), ball.getLocation(), "centre"),
                () -> assertEquals(new Point2D.Double(3, dy), velocity(ball), "velocity")
        );
    }

    private static void assertWallRebound(int y, int dy) {
        Ball ball = ballAt(100, y, 3, dy);
        assertTrue(ball.collidesWithBoundaryHorizontal(), "wall contact is expected");
        ball.collisionBoundaryHorizontal();

        assertAll(
                () -> assertFalse(ball.collidesWithBoundaryHorizontal(), "the ball should clear the wall"),
                () -> assertEquals(new Point2D.Double(3, -dy), velocity(ball), "reflected velocity")
        );
    }

    private static void assertWallOverlapClearsOnce(int y, int dy) {
        Ball ball = ballAt(100, y, 3, dy);
        assertTrue(ball.collidesWithBoundaryHorizontal(), "wall overlap is expected");
        ball.collisionBoundaryHorizontal();
        Point centre = ball.getLocation();
        Point2D.Double reflectedVelocity = velocity(ball);
        assertFalse(ball.collidesWithBoundaryHorizontal(), "first check should resolve the overlap");
        assertEquals(new Point2D.Double(3, -dy), reflectedVelocity, "reflected velocity");

        ball.collisionBoundaryHorizontal();

        assertAll(
                () -> assertEquals(centre, ball.getLocation(), "second check must not move the ball"),
                () -> assertEquals(reflectedVelocity, velocity(ball), "second check must not reverse the ball")
        );
    }

    private static void assertFrontRebound(Ball ball, Paddle paddle, int dx, int dy) {
        assertTrue(ball.collidesWithPaddle(paddle), "paddle contact is expected");
        ball.collisionPaddle(paddle);

        assertAll(
                () -> assertFalse(ball.collidesWithPaddle(paddle), "the ball should clear the paddle"),
                () -> assertEquals(new Point2D.Double(dx, dy), velocity(ball), "reflected velocity")
        );
    }

    private static void assertPaddleMiss(int x, int y, int dx, int dy) {
        Paddle paddle = leftPaddle();
        Ball ball = ballAt(x, y, dx, dy);
        boolean contact = ball.collidesWithPaddle(paddle);
        ball.collisionPaddle(paddle);

        assertAll(
                () -> assertFalse(contact, "the circle clears the paddle"),
                () -> assertEquals(new Point(x, y), ball.getLocation(), "centre"),
                () -> assertEquals(new Point2D.Double(dx, dy), velocity(ball), "velocity")
        );
    }

    private static void observeShortFaceContact(int caseNumber, int y, int dy) {
        Paddle paddle = leftPaddle();
        Ball ball = ballAt(10, y, 0, dy);
        assertTrue(ball.collidesWithPaddle(paddle), "the ball starts in contact with a short face");
        ball.collisionPaddle(paddle);
        Point centre = ball.getLocation();
        boolean oppositeFaceReached = dy > 0 ? centre.y >= paddle.getMaxY() : centre.y <= paddle.getMinY();

        printObservation(caseNumber, "after short-face contact: " + centre + ", velocity " + velocity(ball)
                + ", reached opposite face: " + oppositeFaceReached);
        assertFalse(ball.collidesWithPaddle(paddle), "the ball should leave the contact");
    }

    private static void assertSeparatingBallKeepsDirection(Ball ball, Paddle paddle, int direction) {
        assertTrue(ball.collidesWithPaddle(paddle), "the ball starts overlapping the paddle");
        ball.collisionPaddle(paddle);
        assertEquals(direction, ball.getDirectionX(), "direction after separation at " + ball.getLocation());

        ball.move();
        assertFalse(ball.collidesWithPaddle(paddle), "the ball clears the paddle moving into the field");
        int x = ball.getLocation().x;
        assertTrue(direction > 0 ? x >= paddle.getMaxX() + RADIUS : x <= paddle.getMinX() - RADIUS,
                "the ball clears the paddle on the field side");
    }

    static final class CollisionFixtures {
        static final int RADIUS = 6;

        private CollisionFixtures() {
        }

        static Ball ballAt(int x, int y, int dx, int dy) {
            Ball ball = new Ball(RADIUS, dx, dy);
            ball.setLocation(x, y);
            return ball;
        }

        static Paddle leftPaddle() {
            return new Paddle(10, 110, 5, 150);
        }

        static Paddle rightPaddle() {
            return new Paddle(10, 110, 775, 150);
        }

        static Point2D.Double velocity(Ball ball) {
            return new Point2D.Double(
                    (Double) read(Ball.class, ball, "xSpeed"),
                    (Double) read(Ball.class, ball, "ySpeed")
            );
        }

        static void printObservation(int caseNumber, String observation) {
            System.out.println("TC-006." + caseNumber + " " + observation);
        }

        static Runnable saveStatics(Class<?> owner, String... names) {
            Map<Field, Object> saved = new LinkedHashMap<>();
            for (String name : names) {
                Field field = field(owner, name);
                saved.put(field, read(field, null));
            }
            return () -> saved.forEach(CollisionFixtures::writeStatic);
        }

        static Object read(Class<?> owner, Object object, String name) {
            return read(field(owner, name), object);
        }

        static void setActiveTable(PongTable table) {
            writeStatic(field(GameFrame.class, "myGame"), table);
        }

        private static Field field(Class<?> owner, String name) {
            try {
                Field field = owner.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot access " + owner.getSimpleName() + "." + name, e);
            }
        }

        private static Object read(Field field, Object object) {
            try {
                return field.get(object);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot read " + field, e);
            }
        }

        private static void writeStatic(Field field, Object value) {
            try {
                field.set(null, value);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot write " + field, e);
            }
        }
    }
}
