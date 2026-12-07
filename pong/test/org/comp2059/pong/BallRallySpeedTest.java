package org.comp2059.pong;

import java.awt.geom.Point2D;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.comp2059.pong.CollisionFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-012.4.10 Live rally speed and corner conservation")
class BallRallySpeedTest {
    @Test
    void serveUsesTheSlowerCandidateSpeed() {
        Ball ball = liveBall();
        assertEquals(Math.sqrt(18), speed(ball), 1e-9);
        assertTrue(speed(ball) * 100 < 600);
    }

    @Test
    void validPaddleReboundAddsOneSmallIncrement() {
        Ball ball = liveBall();
        ball.setLocation(20, 200);
        ball.setSpeed(-3, 0);
        tick(ball, leftPaddle());
        assertEquals(3.3, speed(ball), 1e-9);
        assertEquals(1, ball.getDirectionX());
    }

    @Test
    void wallReboundDoesNotChangeSpeed() {
        Ball ball = liveBall();
        ball.setLocation(395, 8);
        ball.setSpeed(0, -3);
        tick(ball);
        assertEquals(3, speed(ball), 1e-9);
        assertEquals(1, ball.getDirectionY());
    }

    @Test
    void cornerReboundDoesNotLoseMagnitudeThroughComponentClipping() {
        Ball ball = liveBall();
        ball.setLocation(21, 146);
        ball.setSpeed(-6, 6);
        tick(ball, leftPaddle());
        assertEquals(7.8, speed(ball), 1e-8,
                "reflection retains the total-speed cap, not separate clipped axes");
        assertTrue(velocity(ball).x > 0);
    }

    @Test
    void repeatedPaddleHitsCannotExceedTheTotalSpeedCap() {
        Ball ball = liveBall();
        for (int i = 0; i < 100; i++) {
            ball.setLocation(20, 200);
            ball.setSpeed(-8, 0);
            tick(ball, leftPaddle());
            assertEquals(7.8, speed(ball), 1e-9);
        }
    }

    @Test
    void separatingPaddleContactDoesNotAccelerate() {
        Ball ball = liveBall();
        ball.setLocation(20, 200);
        ball.setSpeed(3, 0);
        tick(ball, leftPaddle());
        assertEquals(3, speed(ball), 1e-9);
    }

    @Test
    void replacementServeRestoresInitialSpeed() {
        GameSession game = RallyObserverTest.game();
        game.ball().setLocation(20, 200);
        game.ball().setSpeed(-6, 0);
        tick(game.ball(), leftPaddle());
        assertTrue(speed(game.ball()) > Math.sqrt(18));
        RallyObserverTest.miss(game, true);
        assertEquals(Math.sqrt(18), speed(game.ball()), 1e-9);
    }

    @Test
    void totalSpeedLimitPreservesVelocityDirection() {
        Ball ball = liveBall();
        ball.setLocation(395, 209);
        ball.setSpeed(20, -20);
        tick(ball);
        assertEquals(7.8, speed(ball), 1e-9);
        assertEquals(1, ball.getDirectionX());
        assertEquals(-1, ball.getDirectionY());
        Point2D.Double velocity = velocity(ball);
        assertEquals(-velocity.y, velocity.x, 1e-9);
    }

    private static Ball liveBall() { return RallyObserverTest.game().ball(); }
    private static double speed(Ball ball) {
        Point2D.Double velocity = velocity(ball);
        return Math.hypot(velocity.x, velocity.y);
    }
}
