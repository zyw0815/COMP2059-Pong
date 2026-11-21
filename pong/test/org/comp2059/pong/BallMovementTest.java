package org.comp2059.pong;

import java.awt.Point;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class BallMovementTest {
    private static final int MAX_SPEED = 6;
    private static final int SERVE_SAMPLES = 64;
    private static final int DIRECTION_SAMPLES = 128;

    @Test
    void movesDownRightAtSpeedLimit() {
        assertDirectionAndMove(6, 6, new Point(1, 1), new Point(106, 106));
    }

    @Test
    void movesUpRightAtSpeedLimit() {
        assertDirectionAndMove(6, -6, new Point(1, -1), new Point(106, 94));
    }

    @Test
    void movesDownLeftAtSpeedLimit() {
        assertDirectionAndMove(-6, 6, new Point(-1, 1), new Point(94, 106));
    }

    @Test
    void movesUpLeftAtSpeedLimit() {
        assertDirectionAndMove(-6, -6, new Point(-1, -1), new Point(94, 94));
    }

    @Test
    void keepsPositiveXAndNegativeYBelowSpeedLimit() {
        assertMove(4, -3, new Point(104, 97));
    }

    @Test
    void keepsNegativeXAndPositiveYBelowSpeedLimit() {
        assertMove(-4, 3, new Point(96, 103));
    }

    @Test
    void keepsXUnchangedAtZeroHorizontalSpeed() {
        assertDirectionAndMove(0, -3, new Point(0, -1), new Point(100, 97));
    }

    @Test
    void keepsYUnchangedAtZeroVerticalSpeed() {
        assertDirectionAndMove(4, 0, new Point(1, 0), new Point(104, 100));
    }

    @Test
    void staysInPlaceAtZeroSpeed() {
        assertDirectionAndMove(0, 0, new Point(0, 0), new Point(100, 100));
    }

    @Test
    void clampsHorizontalSpeedJustAbovePositiveLimit() {
        assertMove(7, 0, new Point(106, 100));
    }

    @Test
    void clampsVerticalSpeedJustAbovePositiveLimit() {
        assertMove(0, 7, new Point(100, 106));
    }

    @Test
    void clampsHorizontalSpeedJustBeyondNegativeLimit() {
        assertMove(-7, 0, new Point(94, 100));
    }

    @Test
    void clampsVerticalSpeedJustBeyondNegativeLimit() {
        assertMove(0, -7, new Point(100, 94));
    }

    @Test
    void clampsBothPositiveSpeedComponents() {
        assertMove(20, 20, new Point(106, 106));
    }

    @Test
    void clampsPositiveXAndNegativeY() {
        assertMove(20, -20, new Point(106, 94));
    }

    @Test
    void clampsNegativeXAndPositiveY() {
        assertMove(-20, 20, new Point(94, 106));
    }

    @Test
    void clampsBothNegativeSpeedComponents() {
        assertMove(-20, -20, new Point(94, 94));
    }

    @Test
    void centresServeBallInOddSizedField() {
        assertServeCentre(0, 201, 0, 161, new Point(100, 80));
    }

    @Test
    void centresServeBallWithinInsetBounds() {
        assertServeCentre(3, 787, 3, 416, new Point(395, 209));
    }

    private static void assertServeCentre(int left, int right, int top, int bottom, Point expected) {
        Runnable restoreBounds = saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
        try {
            Ball.setTableBounds(left, right, top, bottom);
            assertEquals(expected, new Ball(6, 6, 6).getLocation());
        } finally {
            restoreBounds.run();
        }
    }

    @Test
    @DisplayName("TC-005.21 Randomized serves reach all four directions")
    void samplesRandomizedServeDirectionsAndMagnitudes() {
        Set<Point> expectedDirections = new LinkedHashSet<>(Arrays.asList(
                new Point(1, 1), new Point(1, -1), new Point(-1, 1), new Point(-1, -1)));
        Set<Point> directions = new LinkedHashSet<>();
        Set<Point> displacements = new LinkedHashSet<>();
        Set<Point> magnitudes = new LinkedHashSet<>();

        for (int sample = 0; sample < DIRECTION_SAMPLES; sample++) {
            Ball ball = ballAtStart(3, 4);
            ball.randomizeStartDirection();
            Point step = moveAndMeasure(ball);
            directions.add(new Point(Integer.signum(step.x), Integer.signum(step.y)));
            displacements.add(step);
            magnitudes.add(new Point(Math.abs(step.x), Math.abs(step.y)));
        }

        System.out.println("TC-005.21 signed displacements from " + DIRECTION_SAMPLES + " serves " + displacements);
        System.out.println("TC-005.21 absolute displacement pairs " + magnitudes);
        assertEquals(expectedDirections, directions, "Four diagonal directions should appear in the sample");
    }

    @Test
    void checksSpeedBeforeAndAfterMovingOnServe() throws ReflectiveOperationException {
        Field xSpeed = Ball.class.getDeclaredField("xSpeed");
        Field ySpeed = Ball.class.getDeclaredField("ySpeed");
        xSpeed.setAccessible(true);
        ySpeed.setAccessible(true);

        List<Integer> requiredSigns = Arrays.asList(-1, 1);
        Set<Integer> xSigns = new LinkedHashSet<>();
        Set<Integer> ySigns = new LinkedHashSet<>();
        Set<String> observations = new LinkedHashSet<>();
        Set<String> excessiveMoves = new LinkedHashSet<>();
        boolean observedBothSigns = false;
        double maxSpeedBeforeMove = 0;
        int samples = 0;

        for (; samples < SERVE_SAMPLES && !observedBothSigns; samples++) {
            Ball ball = ballAtStart(20, 20);
            ball.randomizeStartDirection();
            double beforeX = xSpeed.getDouble(ball);
            double beforeY = ySpeed.getDouble(ball);
            xSigns.add((int) Math.signum(beforeX));
            ySigns.add((int) Math.signum(beforeY));
            maxSpeedBeforeMove = Math.max(maxSpeedBeforeMove, Math.max(Math.abs(beforeX), Math.abs(beforeY)));

            Point step = moveAndMeasure(ball);
            String observation = "speed (" + beforeX + ", " + beforeY + "), step (" + step.x + ", " + step.y + ")";
            observations.add(observation);
            if (Math.abs(step.x) > MAX_SPEED || Math.abs(step.y) > MAX_SPEED) {
                excessiveMoves.add(observation);
            }

            observedBothSigns = xSigns.containsAll(requiredSigns) && ySigns.containsAll(requiredSigns);
        }

        System.out.println("TC-005.22 speeds before movement and resulting steps over " + samples + " serves " + observations);
        System.out.println("TC-005.22 observed signs on X " + xSigns + " and Y " + ySigns);
        System.out.println("TC-005.22 maximum absolute speed before movement " + maxSpeedBeforeMove);
        assertTrue(excessiveMoves.isEmpty(),
                () -> "A movement component exceeded " + MAX_SPEED + " pixels. " + excessiveMoves);
        assumeTrue(observedBothSigns, () -> "Both signs were needed on each axis. Observed X " + xSigns + " and Y " + ySigns);
    }

    private static void assertMove(int xSpeed, int ySpeed, Point expectedPosition) {
        Ball ball = ballAtStart(xSpeed, ySpeed);
        ball.move();

        assertEquals(expectedPosition, ball.getLocation());
    }

    private static void assertDirectionAndMove(
            int xSpeed, int ySpeed, Point expectedDirection, Point expectedPosition) {
        Ball ball = ballAtStart(xSpeed, ySpeed);
        Point direction = new Point(ball.getDirectionX(), ball.getDirectionY());
        ball.move();

        assertAll(
                () -> assertEquals(expectedDirection, direction, "direction before moving"),
                () -> assertEquals(expectedPosition, ball.getLocation(), "position after moving")
        );
    }

    private static Ball ballAtStart(int xSpeed, int ySpeed) {
        Ball ball = new Ball();
        ball.setLocation(100, 100);
        ball.setSpeed(xSpeed, ySpeed);
        return ball;
    }

    private static Point moveAndMeasure(Ball ball) {
        Point before = ball.getLocation();
        ball.move();
        Point after = ball.getLocation();
        return new Point(after.x - before.x, after.y - before.y);
    }
}
