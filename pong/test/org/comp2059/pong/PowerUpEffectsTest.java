package org.comp2059.pong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.comp2059.pong.PowerUpEffects.Type;
import static org.junit.jupiter.api.Assertions.*;

class PowerUpEffectsTest {
    private final PowerUpEffects effects = new PowerUpEffects();

    @ParameterizedTest
    @EnumSource(Type.class)
    @DisplayName("TC-012.7.1 Four pickups target the collector without immediately changing ball speed")
    void activatesOnlyTheSelectedChannel(Type type) {
        double expected = type == Type.GROW || type == Type.FAST ? 1.5 : .5;
        assertEquals(expected, type.getMultiplier(), "confirmed stronger pickup scale");
        effects.activate(0, type);
        assertEquals(1, effects.paddleMultiplier(1));
        assertNull(effects.snapshot().getShotType(1));
        if (type.isPaddle()) {
            assertEquals(type.getMultiplier(), effects.paddleMultiplier(0));
            assertEquals(type, effects.snapshot().getSizeType(0));
            assertNull(effects.snapshot().getShotType(0));
        } else {
            assertEquals(1, effects.paddleMultiplier(0));
            assertEquals(type, effects.snapshot().getShotType(0));
            assertEquals(6_000_000_000L, effects.snapshot().getShotRemainingNanos(0));
        }
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"FAST", "SLOW"})
    @DisplayName("TC-012.7.1 A speed charge affects exactly the next hit by its owner")
    void consumesAShotOnce(Type type) {
        effects.activate(1, type);
        assertEquals(1, effects.takeShotMultiplier(0));
        assertEquals(type, effects.snapshot().getShotType(1));
        assertEquals(type.getMultiplier(), effects.takeShotMultiplier(1));
        assertEquals(1, effects.takeShotMultiplier(1));
        assertNull(effects.snapshot().getShotType(1));
    }

    @Test
    @DisplayName("TC-012.7.2 Size effects expire at six active seconds, not before")
    void expiresSizeAtTheExactDeadline() {
        effects.activate(0, Type.GROW);
        effects.advance(5_999_999_999L);
        assertEquals(1.5, effects.paddleMultiplier(0));
        assertEquals(1, effects.snapshot().getSizeRemainingNanos(0));
        effects.advance(1);
        assertEquals(1, effects.paddleMultiplier(0));
        assertNull(effects.snapshot().getSizeType(0));
    }

    @Test
    @DisplayName("TC-012.7.2 An unused speed charge expires without changing the ball")
    void expiresAnUnusedCharge() {
        effects.activate(0, Type.SLOW);
        effects.advance(5_999_999_999L);
        assertEquals(Type.SLOW, effects.snapshot().getShotType(0));
        effects.advance(1);
        assertEquals(1, effects.takeShotMultiplier(0));
    }

    @Test
    @DisplayName("TC-012.7.2 Repeating a type refreshes duration without stacking its scale")
    void refreshesWithoutStacking() {
        effects.activate(0, Type.GROW);
        effects.advance(5_000_000_000L);
        effects.activate(0, Type.GROW);
        effects.advance(5_000_000_000L);
        assertEquals(1.5, effects.paddleMultiplier(0));
        effects.advance(1_000_000_000L);
        assertEquals(1, effects.paddleMultiplier(0));
    }

    @Test
    @DisplayName("TC-012.7.2 Opposite effects replace only their own channel")
    void replacesOppositesWithoutLosingOtherEffects() {
        effects.activate(0, Type.GROW);
        effects.activate(0, Type.FAST);
        effects.activate(1, Type.GROW);
        effects.activate(0, Type.SHRINK);
        effects.activate(0, Type.SLOW);
        assertEquals(.5, effects.paddleMultiplier(0));
        assertEquals(1.5, effects.paddleMultiplier(1));
        assertEquals(.5, effects.takeShotMultiplier(0));
    }

    @Test
    @DisplayName("TC-012.7.4 Clearing a rally or retired game restores both sides")
    void clearsAllFourChannelsIdempotently() {
        effects.activate(0, Type.GROW);
        effects.activate(1, Type.SHRINK);
        effects.activate(0, Type.FAST);
        effects.activate(1, Type.SLOW);
        effects.clear();
        effects.clear();
        for (int side = 0; side < 2; side++) {
            assertEquals(1, effects.paddleMultiplier(side));
            assertEquals(1, effects.takeShotMultiplier(side));
            assertNull(effects.snapshot().getSizeType(side));
            assertNull(effects.snapshot().getShotType(side));
            assertEquals(0, effects.snapshot().getSizeRemainingNanos(side));
        }
    }

    @Test
    void snapshotsStayIndependentOfLaterExpiryAndPickups() {
        effects.activate(0, Type.FAST);
        PowerUpEffects.Snapshot saved = effects.snapshot();
        effects.advance(Long.MAX_VALUE);
        effects.activate(0, Type.GROW);
        assertEquals(Type.FAST, saved.getShotType(0));
        assertEquals(6_000_000_000L, saved.getShotRemainingNanos(0));
        assertNull(saved.getSizeType(0));
        assertNull(effects.snapshot().getShotType(0));
    }

    @Test
    void rejectsInvalidInputWithoutChangingActiveState() {
        effects.activate(0, Type.GROW);
        assertThrows(IllegalArgumentException.class, () -> effects.advance(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> effects.activate(2, Type.FAST));
        assertThrows(IndexOutOfBoundsException.class, () -> effects.takeShotMultiplier(-1));
        assertThrows(NullPointerException.class, () -> effects.activate(0, null));
        effects.advance(0);
        assertEquals(1.5, effects.paddleMultiplier(0));
    }
}
