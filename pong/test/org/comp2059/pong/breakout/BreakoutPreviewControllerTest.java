package org.comp2059.pong.breakout;

import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;
import org.comp2059.pong.breakout.BreakoutSnapshot.Pickup;
import org.comp2059.pong.breakout.BreakoutSnapshot.Projectile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class BreakoutPreviewControllerTest {
    @Test void coreSlideUsesRealCoreAndOnlyTheVisibleModelAdvances() {
        try (BreakoutPreviewController demo = new BreakoutPreviewController(false, true)) {
            assertEquals(3, demo.snapshot().phase); assertTrue(demo.snapshot().bricks.isEmpty());
            assertEquals(BreakoutSession.CORE_HEALTH, demo.snapshot().bossHealth);
            demo.setVisible(true); demo.pulse(0); demo.pulse(20_000_000);
            assertTrue(demo.snapshot().activeNanos > 0);
            demo.setVisible(false); long active = demo.snapshot().activeNanos;
            double x = demo.snapshot().ball.x; demo.pulse(50_000_000_000L);
            assertEquals(active, demo.snapshot().activeNanos); assertEquals(x, demo.snapshot().ball.x);
            demo.setVisible(true); demo.pulse(60_000_000_000L);
            assertEquals(active, demo.snapshot().activeNanos, "showing cannot catch up hidden time");
        }
    }
    @Test void shieldModesHaveThePlayableFormationAndCooperativePaddles() {
        try (BreakoutPreviewController solo = new BreakoutPreviewController(false, false);
             BreakoutPreviewController coop = new BreakoutPreviewController(true, false)) {
            assertEquals(24, solo.snapshot().bricks.size()); assertEquals(1, solo.snapshot().paddles.size());
            assertEquals(2, coop.snapshot().paddles.size());
            assertEquals(30, coop.snapshot().paddles.get(0).x); assertEquals(80, coop.snapshot().paddles.get(1).x);
            coop.close(); assertEquals(BreakoutSession.State.CLOSED, coop.snapshot().state);
        }
    }
    @Test void autopilotDodgesWarningAndApproachingBulletButDoesNotChaseItems() {
        try (BreakoutSession game = new BreakoutSession(false, true, 3)) {
            Body paddle = game.snapshot().paddles.get(0); double ballTarget = BreakoutSession.HEIGHT / 2.0;
            game.pickups.add(new Pickup(new Body(200, 60, 24, 24), Type.GROW));
            assertEquals(ballTarget, BreakoutPreviewController.target(game.snapshot(), paddle, ballTarget),
                    "an off-path useful item is not a movement target");
            game.warningY = ballTarget;
            assertTrue(Math.abs(BreakoutPreviewController.target(game.snapshot(), paddle, ballTarget) - ballTarget)
                    >= paddle.height / 2 + 17, "the paddle clears the warning lane");
            game.warningY = Double.NaN;
            game.hazards.add(new Projectile(new Body(180, ballTarget - 6, 16, 12), -1));
            assertTrue(Math.abs(BreakoutPreviewController.target(game.snapshot(), paddle, ballTarget) - ballTarget)
                    >= paddle.height / 2 + 17, "the paddle clears an approaching bullet");
            game.hazards.clear();
            game.hazards.add(new Projectile(new Body(180, ballTarget - 6, 16, 12), 1));
            assertEquals(ballTarget, BreakoutPreviewController.target(game.snapshot(), paddle, ballTarget),
                    "a projectile travelling away does not displace ball tracking");
        }
    }
    @Test void actualPickupHasAStableCollectionSequence() {
        try (BreakoutSession game = new BreakoutSession(false, true)) {
            game.state = BreakoutSession.State.PLAYING;
            game.pickups.add(new Pickup(new Body(35, 197, 24, 24), Type.GROW));
            game.advance(10_000_000L, 0, 0);
            BreakoutSnapshot collected = game.snapshot();
            assertEquals(1, collected.pickupSequence); assertEquals(Type.GROW, collected.effects.getSizeType(0));
            game.advance(10_000_000L, 0, 0); assertEquals(1, game.snapshot().pickupSequence);
            assertEquals(1, collected.pickupSequence, "published collection evidence is immutable");
        }
    }
    @ParameterizedTest
    @CsvSource({"false,false", "true,false", "false,true"})
    void liveEncounterDemonstrationsUseActualPaddleMotion(boolean cooperative, boolean core) throws Exception {
        try (BreakoutPreviewController preview = new BreakoutPreviewController(cooperative, core)) {
            preview.setVisible(true); preview.pulse(0);
            java.lang.reflect.Field field = BreakoutPreviewController.class.getDeclaredField("game");
            field.setAccessible(true);
            BreakoutSession game = (BreakoutSession) field.get(preview);
            game.x = 47; game.y = 180; game.vx = -420; game.vy = 0;
            preview.pulse(10_000_000L);
            double offset = (180 - game.paddleY[0]) / 54;
            double stationaryVertical = Math.max(-.85, Math.min(.85, offset * .85)) * 420;
            assertTrue(game.vx > 0);
            assertTrue(game.vy < stationaryVertical, "chase movement adds upward carry to the geometric rebound");
        }
    }

}
