package org.comp2059.pong;

import java.awt.Rectangle;
import java.util.List;
import org.comp2059.pong.ImpactHistory.Impact;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-018.31 Resolved contact evidence for visual feedback")
class ImpactHistoryTest {
    @Test
    void historyIsBoundedImmutableAndNeverReusesClearedIds() {
        ImpactHistory history = new ImpactHistory();
        for (int contact = 0; contact < 100; contact++) history.addContact(contact, 20);
        List<Impact> before = history.snapshot();
        assertEquals(32, before.size());
        assertEquals(69, before.get(0).sequence);
        assertEquals(100, before.get(31).sequence);
        history.clear();
        history.addContact(200, 40);
        assertEquals(101, history.snapshot().get(0).sequence);
        assertEquals(32, before.size());
    }

    @Test
    void actualWallReboundPublishesItsSurfacePointWithoutChangingScoring() {
        GameSession game = freshGame();
        Ball ball = game.ball();
        int top = game.snapshot().getPlayfield().getTop();
        ball.setLocation(200, top + ball.getRadius() + 1);
        ball.setSpeed(0, -6);
        assertFalse(game.advanceTick());
        List<Impact> contacts = game.snapshot().getImpacts();
        assertEquals(1, contacts.size());
        assertEquals(top, contacts.get(0).y, .0001);
        assertEquals(ImpactHistory.Kind.WALL, contacts.get(0).kind);
        assertTrue(ball.velocityY() > 0);
        assertEquals(0, game.snapshot().getLeftScore());
    }

    @Test
    void approachingPaddlePublishesThePaddleFace() {
        GameSession game = freshGame();
        Ball ball = game.ball();
        Rectangle paddle = game.paddle(0).getBounds();
        ball.setLocation(paddle.x + paddle.width + ball.getRadius() + 1, paddle.y + paddle.height / 2);
        ball.setSpeed(-6, 0);
        assertFalse(game.advanceTick());
        List<Impact> contacts = game.snapshot().getImpacts();
        assertEquals(1, contacts.size());
        assertEquals(paddle.x + paddle.width, contacts.get(0).x, .0001);
        assertEquals(ImpactHistory.Kind.PADDLE, contacts.get(0).kind);
        assertTrue(ball.velocityX() > 0);
    }

    @Test
    void departingPaddleOverlapDoesNotInventAnImpact() {
        GameSession game = freshGame();
        Ball ball = game.ball();
        Rectangle paddle = game.paddle(0).getBounds();
        ball.setLocation(paddle.x + paddle.width + ball.getRadius() - 1, paddle.y + paddle.height / 2);
        ball.setSpeed(6, 0);
        game.advanceTick();
        assertTrue(game.snapshot().getImpacts().isEmpty());
        assertTrue(ball.velocityX() > 0);
    }

    private static GameSession freshGame() {
        GameSession game = new GameSession();
        game.reset(790, 419);
        game.start();
        return game;
    }
}
