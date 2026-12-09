package org.comp2059.pong;

import java.lang.reflect.Field;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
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
        assertEquals(4.95, game.snapshot().getBallVelocityX(), 1e-9);
        assertNull(game.snapshot().getEffects().getShotType(0));
        game.advanceTick();
        assertEquals(4.95, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void slowsAReboundAfterItsNormalAcceleration() throws Exception {
        effects().activate(0, Type.SLOW);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
        assertEquals(1.65, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    @DisplayName("TC-012.7.3 One fast flight can reach 1.5 times the ordinary 780 px/s ceiling")
    void limitsTheChargedFlightToOneAndAHalfTimesTheOrdinaryCap() throws Exception {
        effects().activate(0, Type.FAST);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-12, 0);
        game.advanceTick();
        assertEquals(11.7, game.snapshot().getBallVelocityX(), 1e-9);
        game.advanceTick();
        assertEquals(11.7, game.snapshot().getBallVelocityX(), 1e-9, "later ticks keep the flight boost");
    }

    @Test
    @DisplayName("TC-012.7.3 The opponent return removes fast boost before ordinary rebound acceleration")
    void restoresOrdinarySpeedOnTheOpponentsReturn() throws Exception {
        fastLeftHit(3);
        assertEquals(4.95, game.snapshot().getBallVelocityX(), 1e-9);
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(-3.6, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    @DisplayName("TC-012.7.3 A fast flight keeps its overspeed through wall bounces")
    void preservesFastFlightThroughWallContact() throws Exception {
        effects().activate(0, Type.FAST);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-6, -6);
        game.advanceTick();
        assertEquals(11.7, Math.hypot(game.snapshot().getBallVelocityX(),
                game.snapshot().getBallVelocityY()), 1e-9);
        game.ball().setLocation(395, 10);
        game.advanceTick();
        assertTrue(game.snapshot().getBallVelocityY() > 0);
        assertEquals(11.7, Math.hypot(game.snapshot().getBallVelocityX(),
                game.snapshot().getBallVelocityY()), 1e-9);
    }

    @Test
    void opposingFastChargesReplaceInsteadOfCompoundingTheFlightBoost() throws Exception {
        effects().activate(1, Type.FAST);
        fastLeftHit(3);
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(-5.4, game.snapshot().getBallVelocityX(), 1e-9);
        game.ball().setLocation(22, 209);
        game.advanceTick();
        assertEquals(3.9, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void anOpposingSlowChargeAppliesAfterRestoringOrdinarySpeed() throws Exception {
        effects().activate(1, Type.SLOW);
        fastLeftHit(3);
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(-1.8, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void clearsTheFastFlightAtAPoint() throws Exception {
        fastLeftHit(12);
        game.ball().setLocation(782, 70);
        assertTrue(game.advanceTick());
        assertEquals(3, Math.abs(game.snapshot().getBallVelocityX()));
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-12, 0);
        game.advanceTick();
        assertEquals(7.8, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void clearsTheFastFlightOnStopAndReset() throws Exception {
        fastLeftHit(3);
        game.stop();
        assertEquals(3.3, game.snapshot().getBallVelocityX(), 1e-9);
        game.reset(790, 419);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-12, 0);
        game.advanceTick();
        assertEquals(7.8, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    @DisplayName("TC-012.7.3 The opponent return removes a slow flight before ordinary acceleration")
    void restoresOrdinarySpeedAfterASlowFlight() throws Exception {
        slowLeftHit();
        assertEquals(1.65, game.snapshot().getBallVelocityX(), 1e-9);
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(-3.6, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void preservesSlowFlightThroughWallsButNotTheOpponentReturn() throws Exception {
        effects().activate(0, Type.SLOW);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-6, -6);
        game.advanceTick();
        assertEquals(3.9, Math.hypot(game.snapshot().getBallVelocityX(),
                game.snapshot().getBallVelocityY()), 1e-9);
        game.ball().setLocation(395, 10);
        game.advanceTick();
        assertTrue(game.snapshot().getBallVelocityY() > 0);
        assertEquals(3.9, Math.hypot(game.snapshot().getBallVelocityX(),
                game.snapshot().getBallVelocityY()), 1e-9);
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(7.8, Math.hypot(game.snapshot().getBallVelocityX(),
                game.snapshot().getBallVelocityY()), 1e-9);
    }

    @Test
    void opposingSlowChargesDoNotCompoundTheFlightMultiplier() throws Exception {
        effects().activate(1, Type.SLOW);
        slowLeftHit();
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(-1.8, game.snapshot().getBallVelocityX(), 1e-9);
        game.ball().setLocation(22, 209);
        game.advanceTick();
        assertEquals(3.9, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void anOpposingFastChargeReplacesTheSlowFlight() throws Exception {
        effects().activate(1, Type.FAST);
        slowLeftHit();
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(-5.4, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @Test
    void clearsSlowFlightOnStopResetAndPoint() throws Exception {
        slowLeftHit();
        game.stop();
        assertEquals(3.3, game.snapshot().getBallVelocityX(), 1e-9);
        game.reset(790, 419);
        slowLeftHit();
        game.ball().setLocation(782, 70);
        assertTrue(game.advanceTick());
        assertEquals(3, Math.abs(game.snapshot().getBallVelocityX()));
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-12, 0);
        game.advanceTick();
        assertEquals(7.8, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"FAST", "SLOW"})
    @DisplayName("TC-018.41 Classic flight expires at six active seconds without extra acceleration")
    void flightExpires(Type type) throws Exception {
        effects().activate(0, type);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
        for (int tick = 0; tick < 599; tick++) {
            game.ball().setLocation(395, 209);
            game.advanceTick();
        }
        assertEquals(3.3 * type.getMultiplier(), game.snapshot().getBallVelocityX(), 1e-9);
        assertEquals(type.getMultiplier(), game.snapshot().getBallFlightMultiplier());
        game.ball().setLocation(395, 209);
        game.advanceTick();
        assertEquals(3.3, game.snapshot().getBallVelocityX(), 1e-9);
        assertEquals(1, game.snapshot().getBallFlightMultiplier());
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(-3.6, game.snapshot().getBallVelocityX(), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"FAST", "SLOW"})
    @DisplayName("TC-018.44 Active ball feedback is immutable, separate from charges and cleared by returns or stop")
    void capturesActiveFlightForPresentation(Type type) throws Exception {
        effects().activate(0, type);
        GameSession.Snapshot charged = game.snapshot();
        assertEquals(1, charged.getBallFlightMultiplier());
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
        GameSession.Snapshot flight = game.snapshot();
        assertEquals(type.getMultiplier(), flight.getBallFlightMultiplier());
        assertNull(flight.getEffects().getShotType(0));
        game.ball().setLocation(768, 209);
        game.advanceTick();
        assertEquals(1, game.snapshot().getBallFlightMultiplier());
        assertEquals(type.getMultiplier(), flight.getBallFlightMultiplier());
        assertEquals(1, charged.getBallFlightMultiplier());
        effects().activate(0, type);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
        game.stop();
        assertEquals(1, game.snapshot().getBallFlightMultiplier());
    }

    private void slowLeftHit() throws Exception {
        effects().activate(0, Type.SLOW);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-3, 0);
        game.advanceTick();
    }

    private void fastLeftHit(int incomingSpeed) throws Exception {
        effects().activate(0, Type.FAST);
        game.ball().setLocation(22, 209);
        game.ball().setSpeed(-incomingSpeed, 0);
        game.advanceTick();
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
        assertEquals(165, game.snapshot().getLeftPaddle().getHeight());
        assertTrue(game.snapshot().getLeftPaddle().getY() + 165 <= 416);
        game.advanceTick();
        assertEquals(110, game.snapshot().getLeftPaddle().getHeight());
        effects().activate(0, Type.SHRINK);
        game.advanceTick();
        assertEquals(55, game.snapshot().getLeftPaddle().getHeight());
        effects().activate(0, Type.SHRINK);
        game.advanceTick();
        assertEquals(55, game.snapshot().getLeftPaddle().getHeight());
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
        assertEquals(165, saved.getLeftPaddle().getHeight());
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
            assertEquals(55, game.snapshot().getLeftPaddle().getHeight());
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
