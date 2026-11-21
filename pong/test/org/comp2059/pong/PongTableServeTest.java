package org.comp2059.pong;

import java.awt.Point;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PongTableServeTest {
    @Test
    void firstServeMovesSixPixelsOnBothAxes() throws Exception {
        AtomicReference<Point> displacement = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            Runnable restoreBall = saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
            Runnable restorePaddle = saveStatics(Paddle.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
            try {
                PongTable table = new PongTable();
                table.setSize(790, 419);
                table.resetGame();

                Ball ball = table.getBall();
                Point before = ball.getLocation();
                ball.move();
                Point after = ball.getLocation();
                displacement.set(new Point(after.x - before.x, after.y - before.y));
            } finally {
                restorePaddle.run();
                restoreBall.run();
            }
        });

        Point step = displacement.get();
        assertAll(
                () -> assertEquals(6, Math.abs(step.x), "horizontal serve step"),
                () -> assertEquals(6, Math.abs(step.y), "vertical serve step")
        );
    }
}
