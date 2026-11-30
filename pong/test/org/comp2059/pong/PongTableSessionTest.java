package org.comp2059.pong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.awt.Point;
import java.util.concurrent.atomic.AtomicReference;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class PongTableSessionTest {
    @Test
    @DisplayName("TC-015.1 Resetting a second table preserves the first table's bounds")
    void resettingSecondTablePreservesFirstTableBounds() throws Exception {
        AtomicReference<BallObservation> before = new AtomicReference<>();
        AtomicReference<BallObservation> after = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            Runnable restoreBall = saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
            Runnable restorePaddle = saveStatics(Paddle.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
            try {
                PongTable first = new PongTable();
                first.setSize(790, 419);
                first.resetGame();
                before.set(new BallObservation(first.getBall()));

                PongTable second = new PongTable();
                second.setSize(400, 200);
                second.resetGame();
                after.set(new BallObservation(first.getBall()));
            } finally {
                restorePaddle.run();
                restoreBall.run();
            }
        });

        BallObservation beforeReset = before.get();
        BallObservation afterReset = after.get();
        assertAll(
                () -> assertEquals(new Point(395, 209), beforeReset.position, "first ball's starting position"),
                () -> assertFalse(beforeReset.touchesWall, "first ball touches a wall before the second reset"),
                () -> assertFalse(beforeReset.touchesScoringLine, "first ball touches a scoring line before the second reset"),
                () -> assertSame(beforeReset.ball, afterReset.ball, "the second reset replaces the first ball"),
                () -> assertEquals(beforeReset.position, afterReset.position, "the second reset moves the first ball"),
                () -> assertFalse(afterReset.touchesWall, "first ball touches a wall after the second reset"),
                () -> assertFalse(afterReset.touchesScoringLine, "first ball touches a scoring line after the second reset")
        );
    }

    private static final class BallObservation {
        private final Ball ball;
        private final Point position;
        private final boolean touchesWall;
        private final boolean touchesScoringLine;

        private BallObservation(Ball ball) {
            this.ball = ball;
            position = ball.getLocation();
            touchesWall = ball.collidesWithBoundaryHorizontal();
            touchesScoringLine = ball.collidesWithBoundaryVertical();
        }
    }
}
