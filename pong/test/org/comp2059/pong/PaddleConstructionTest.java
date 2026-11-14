package org.comp2059.pong;

import java.awt.Rectangle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaddleConstructionTest {
    @Test
    void constructorSetsPositionAndSize() {
        Paddle paddle = new Paddle(12, 45, 20, 30);

        assertEquals(new Rectangle(20, 30, 12, 45), paddle.getBounds());
    }
}
