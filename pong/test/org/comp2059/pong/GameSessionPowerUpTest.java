package org.comp2059.pong;

import java.lang.reflect.Field;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.comp2059.pong.PowerUpEffects.Type;
import static org.junit.jupiter.api.Assertions.*;

class GameSessionPowerUpTest {
    private final GameSession game = create(true);

    @Test
    @DisplayName("TC-012.7.1 Collecting a speed item arms the paddle without touching velocity")
    void armsWithoutChangingVelocity() throws Exception {
        game.ball().setSpeed(3, 0);
        effects().activate(0, Type.FAST);
        game.advanceTick();
        assertEquals(3, game.snapshot().getBallVelocityX());
        assertEquals(Type.FAST, game.snapshot().getEffects().getShotType(0));
    }

    @Test
    @DisplayName("TC-012.7.3 A charged hit applies normal acceleration before its one-shot multiplier")
    void appliesTheChargeOnlyOnTheOwnersValidHit() throws Exception {
        effects().activate(0, Type.FAST);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
        assertEquals(4.125, game.snapshot().getBallVelocityX(), 1e-9);
        assertNull(game.snapshot().getEffects().getShotType(0));
        game.advanceTick();
        assertEquals(4.125, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void slowsAReboundAfterItsNormalAcceleration() throws Exception {
        effects().activate(0, Type.SLOW);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
        assertEquals(2.475, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void keepsTheAcceptedMagnitudeCap() throws Exception {
        effects().activate(0, Type.FAST);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-7, 0);
        game.advanceTick();
        assertEquals(7.8, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void wallHitsDoNotConsumePaddleCharges() throws Exception {
        effects().activate(0, Type.FAST);
        game.ball().setLocation(395, 11);
        game.ball().setSpeed(3, -3);
        game.advanceTick();
        assertEquals(Type.FAST, game.snapshot().getEffects().getShotType(0));
        assertTrue(game.snapshot().getBallVelocityY() > 0);
    }

    @Test
    @DisplayName("TC-012.7.3 Length uses original dimensions and restores at expiry within bounds")
    void resizesAndRestoresWithinThePlayfield() throws Exception {
        game.ball().setSpeed(0, 0);
        game.paddle(0).setLocation(5, 306);
        effects().activate(0, Type.GROW);
        for (int i = 0; i < 599; i++) game.advanceTick();
        assertEquals(138, game.snapshot().getLeftPaddle().getHeight());
        assertTrue(game.snapshot().getLeftPaddle().getY() + 138 <= 416);
        game.advanceTick();
        assertEquals(110, game.snapshot().getLeftPaddle().getHeight());
        effects().activate(0, Type.SHRINK);
        game.advanceTick();
        assertEquals(83, game.snapshot().getLeftPaddle().getHeight());
        effects().activate(0, Type.SHRINK);
        game.advanceTick();
        assertEquals(83, game.snapshot().getLeftPaddle().getHeight());
    }

    @Test
    @DisplayName("TC-012.7.4 Scoring clears effects and restores default paddles and serve speed")
    void clearsEverythingAtAPoint() throws Exception {
        effects().activate(0, Type.GROW);
        effects().activate(1, Type.FAST);
        game.ball().setLocation(782, 70);
        game.ball().setSpeed(6, 0);
        assertTrue(game.advanceTick());
        assertEquals(110, game.snapshot().getLeftPaddle().getHeight());
        assertNull(game.snapshot().getEffects().getShotType(1));
        assertNull(game.snapshot().getItem());
        assertEquals(3, Math.abs(game.snapshot().getBallVelocityX()));
    }

    @Test
    void stopsAndResetsWithoutLeavingChargesOrDimensionsBehind() throws Exception {
        effects().activate(0, Type.GROW);
        effects().activate(1, Type.SLOW);
        game.advanceTick();
        GameSession.Snapshot saved = game.snapshot();
        game.stop();
        assertEquals(110, game.snapshot().getLeftPaddle().getHeight());
        assertNull(game.snapshot().getEffects().getShotType(1));
        game.reset(790, 419);
        assertNull(game.snapshot().getItem());
        assertEquals(138, saved.getLeftPaddle().getHeight());
        assertEquals(Type.SLOW, saved.getEffects().getShotType(1));
    }

    @Test
    @DisplayName("TC-012.7.5 An item appears on the centre line and is caught only once")
    void spawnsMovesAndCollectsOneItem() {
        GameSession seeded = new GameSession(new PongOptions(PongOptions.Mode.LOCAL,
                PongOptions.Difficulty.EASY, true), new CentreRandom());
        seeded.reset(790, 419);
        seeded.ball().setSpeed(0, 0);
        for (int i = 0; i < 499; i++) seeded.advanceTick();
        assertNull(seeded.snapshot().getItem());
        seeded.advanceTick();
        assertEquals(395, seeded.snapshot().getItem().getX());
        assertEquals(209, seeded.snapshot().getItem().getY());
        for (int i = 0; i < 310; i++) seeded.advanceTick();
        assertNull(seeded.snapshot().getItem());
        assertEquals(Type.GROW, seeded.snapshot().getEffects().getSizeType(1));
        assertNull(seeded.snapshot().getEffects().getSizeType(0));
        assertTrue(seeded.snapshot().getEffects().getSizeRemainingNanos(1) < 6_000_000_000L);
    }

    @Test
    void disabledItemsNeverSpawn() {
        GameSession local = create(false);
        local.ball().setSpeed(0, 0);
        for (int i = 0; i < 2000; i++) local.advanceTick();
        assertNull(local.snapshot().getItem());
    }

    @Test
    void aDifferentPaddleCannotConsumeTheOwnersCharge() throws Exception {
        effects().activate(0, Type.FAST);
        game.ball().setLocation(768, 209);
        game.ball().setSpeed(3, 0);
        game.advanceTick();
        assertEquals(-3.3, game.snapshot().getBallVelocityX(), 1e-9);
        assertEquals(Type.FAST, game.snapshot().getEffects().getShotType(0));
    }

    @Test
    void expiryBeforeAContactPreventsALateChargedHit() throws Exception {
        game.ball().setSpeed(0, 0);
        effects().activate(0, Type.FAST);
        for (int i = 0; i < 599; i++) game.advanceTick();
        assertEquals(Type.FAST, game.snapshot().getEffects().getShotType(0));
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
        assertEquals(3.3, game.snapshot().getBallVelocityX(), 1e-9);
        assertNull(game.snapshot().getEffects().getShotType(0));
    }

    @Test
    void aMissedPickupLeavesTheFieldWithoutActivatingAnEffect() {
        GameSession seeded = new GameSession(new PongOptions(PongOptions.Mode.LOCAL,
                PongOptions.Difficulty.EASY, true), new MissRandom());
        seeded.reset(790, 419);
        seeded.ball().setSpeed(0, 0);
        for (int i = 0; i < 500; i++) seeded.advanceTick();
        assertNotNull(seeded.snapshot().getItem());
        assertEquals(15, seeded.snapshot().getItem().getY());
        for (int i = 0; i < 350; i++) seeded.advanceTick();
        assertNull(seeded.snapshot().getItem());
        assertNull(seeded.snapshot().getEffects().getSizeType(0));
        assertNull(seeded.snapshot().getEffects().getSizeType(1));
    }

    private static final class MissRandom extends Random {
        private static final long serialVersionUID = 1L;
        @Override public int nextInt(int bound) { return 0; }
        @Override public boolean nextBoolean() { return false; }
    }

    @Test
    @DisplayName("TC-012.7.3 Repeated shrink and restoration cannot accumulate pixel drift")
    void restoresTheCentreWithoutRepeatedRoundingDrift() throws Exception {
        game.ball().setSpeed(0, 0);
        int original = game.snapshot().getLeftPaddle().getY();
        for (int i = 0; i < 6; i++) {
            effects().activate(0, Type.SHRINK);
            game.advanceTick();
            assertEquals(83, game.snapshot().getLeftPaddle().getHeight());
            effects().advance(PowerUpEffects.DURATION_NANOS);
            game.advanceTick();
            assertEquals(original, game.snapshot().getLeftPaddle().getY(), "restoration must not creep down");
        }
    }

    @Test
    void retainsLegalMovementWhileRestoringTheLogicalCentre() throws Exception {
        game.ball().setSpeed(0, 0);
        game.start();
        effects().activate(0, Type.SHRINK);
        game.advanceTick();
        game.hold(GameSession.Control.LEFT_DOWN);
        game.advanceHeldControls(50_000_000L);
        effects().advance(PowerUpEffects.DURATION_NANOS);
        game.advanceTick();
        assertEquals(184, game.snapshot().getLeftPaddle().getY());
        assertEquals(110, game.snapshot().getLeftPaddle().getHeight());
    }

    private PowerUpEffects effects() throws Exception {
        Field field = GameSession.class.getDeclaredField("effects");
        field.setAccessible(true);
        return (PowerUpEffects) field.get(game);
    }

    private static GameSession create(boolean items) {
        GameSession game = new GameSession(new PongOptions(PongOptions.Mode.LOCAL,
                PongOptions.Difficulty.EASY, items));
        game.reset(790, 419);
        return game;
    }

    private static final class CentreRandom extends Random {
        private static final long serialVersionUID = 1L;
        @Override public int nextInt(int bound) { return bound == 3001 || bound == 4 ? 0 : (bound - 1) / 2; }
        @Override public boolean nextBoolean() { return true; }
    }
}
