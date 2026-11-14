package org.comp2059.pong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaddleMovementTest {
    private Paddle paddle;

    @BeforeEach
    void setUp() {
        Paddle.setTableBounds(0, 400, 20, 300);
        paddle = new Paddle(12, 45, 40, 100);
    }

    @Test
    void movesByRequestedDistanceWithinBounds() {
        paddle.move(15);

        assertEquals(115, paddle.getBounds().y);
    }

    @Test
    void clampsTopEdgeAtUpperBoundary() {
        paddle.move(-100);

        assertEquals(20, paddle.getBounds().y);
    }

    @Test
    void clampsBottomEdgeAtLowerBoundary() {
        paddle.move(200);

        assertEquals(255, paddle.getBounds().y);
    }
}
