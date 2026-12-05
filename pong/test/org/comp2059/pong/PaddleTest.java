package org.comp2059.pong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

class PaddleTest {
    private Paddle paddle;

    @BeforeEach
    void setUp() {
        paddle = paddleIn(new PlayfieldBounds(0, 400, 20, 300), 45, 100);
    }

    @Test
    void constructorSetsPositionAndSize() {
        Paddle constructed = new Paddle(12, 45, 20, 30);
        assertEquals(new Rectangle(20, 30, 12, 45), constructed.getBounds());
    }

    @Test
    void movesByRequestedDistanceWithinBounds() {
        paddle.move(15);

        assertEquals(new Rectangle(40, 115, 12, 45), paddle.getBounds());
    }

    @Test
    void clampsTopEdgeAtUpperBoundary() {
        paddle.move(-100);

        assertEquals(20, paddle.getBounds().y);
    }

    @Test
    void clampsBottomEdgeAtLowerBoundary() {
        paddle.move(200);

        Rectangle bounds = paddle.getBounds();
        assertEquals(255, bounds.y);
        assertEquals(300, bounds.y + bounds.height);
    }

    @Test
    void movesUpByRequestedDistanceWithinBounds() {
        paddle.move(-15);

        assertEquals(new Rectangle(40, 85, 12, 45), paddle.getBounds());
    }

    @Test
    void reachesUpperBoundaryExactly() {
        paddle.move(-80);

        assertEquals(20, paddle.getBounds().y);
    }

    @Test
    void reachesLowerBoundaryExactly() {
        paddle.move(155);

        Rectangle bounds = paddle.getBounds();
        assertEquals(255, bounds.y);
        assertEquals(300, bounds.y + bounds.height);
    }

    @Test
    void staysAtUpperBoundaryWhenMovedFurtherUp() {
        paddle.setLocation(40, 20);

        paddle.move(-15);
        assertEquals(20, paddle.getBounds().y);

        paddle.move(-15);
        assertEquals(20, paddle.getBounds().y);
    }

    @Test
    void staysAtLowerBoundaryWhenMovedFurtherDown() {
        paddle.setLocation(40, 255);

        paddle.move(15);
        assertEquals(255, paddle.getBounds().y);

        paddle.move(15);
        assertEquals(255, paddle.getBounds().y);
    }

    @Test
    void staysInPlaceWhenDisabled() {
        Rectangle initialBounds = paddle.getBounds();
        paddle.setEnabled(false);
        paddle.move(15);

        assertEquals(initialBounds, paddle.getBounds());
    }

    @Test
    void staysInPlaceWhenPaddleExactlyFitsBounds() {
        paddle.setPlayfieldBounds(new PlayfieldBounds(0, 400, 20, 65));
        paddle.setLocation(40, 20);
        Rectangle expected = new Rectangle(40, 20, 12, 45);

        paddle.move(-15);
        assertEquals(expected, paddle.getBounds());

        paddle.move(15);
        assertEquals(expected, paddle.getBounds());
    }

    @Test
    void clampsBothDirectionsWithOversizedPaddle() {
        paddle.setPlayfieldBounds(new PlayfieldBounds(0, 400, 20, 60));
        paddle.setLocation(40, 20);
        paddle.move(15);

        Rectangle expected = new Rectangle(40, 20, 12, 45);
        assertEquals(expected, paddle.getBounds(), "oversized paddle after moving down");

        paddle.move(-15);
        assertEquals(expected, paddle.getBounds(), "oversized paddle after moving up");

        paddle.move(15);
        assertEquals(expected, paddle.getBounds(), "oversized paddle after another move down");
    }

    @Test
    void movesInRequestedDirectionWhenShortTableHasRoom() {
        PlayfieldBounds playfield = new PlayfieldBounds(0, 400, 20, 26);
        Paddle upwardPaddle = paddleIn(playfield, 4, 21);
        Paddle downwardPaddle = paddleIn(playfield, 4, 21);

        upwardPaddle.move(-1);
        downwardPaddle.move(1);

        assertAll(
                () -> assertEquals(new Rectangle(40, 20, 12, 4), upwardPaddle.getBounds(), "bounds after moving up"),
                () -> assertEquals(new Rectangle(40, 22, 12, 4), downwardPaddle.getBounds(), "bounds after moving down")
        );
    }

    private static Paddle paddleIn(PlayfieldBounds playfield, int height, int y) {
        Paddle paddle = new Paddle(12, height, 40, y);
        paddle.setPlayfieldBounds(playfield);
        return paddle;
    }
}
