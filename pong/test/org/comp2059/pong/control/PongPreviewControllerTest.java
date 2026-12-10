package org.comp2059.pong.control;

import java.lang.reflect.Field;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.comp2059.pong.Ball;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PowerUpEffects;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.PowerUpField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class PongPreviewControllerTest {
    private final AtomicLong now = new AtomicLong();

    @Test
    @DisplayName("TC-012.8.2 The home preview changes actual variants at twenty-second boundaries")
    void rotatesAtTheExactDeadline() {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            preview.start();
            now.set(19_999_999_999L);
            preview.pulse();
            assertFalse(preview.snapshot().getOptions().hasPowerUps());
            preview.start();
            now.incrementAndGet();
            preview.pulse();
            assertTrue(preview.snapshot().getOptions().hasPowerUps(), "a repeated start does not postpone rotation");
            now.set(40_000_000_000L);
            preview.pulse();
            assertFalse(preview.snapshot().getOptions().hasPowerUps());
            assertTrue(preview.isRunning());
        }
    }

    @Test
    @DisplayName("TC-012.8.2 Hidden preview variants freeze instead of consuming effect lifetime")
    void preservesPausedVariantState() throws Exception {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            preview.start();
            now.set(20_000_000_000L);
            preview.pulse();
            PongSessionController items = (PongSessionController) read(preview, "game");
            GameSession model = (GameSession) read(items, "session");
            PowerUpEffects effects = (PowerUpEffects) read(model, "effects");
            // Isolate paused-time accounting from random scoring and pickup replacement.
            Ball ball = (Ball) read(model, "ball");
            ball.setLocation(395, 209);
            ball.setSpeed(0, 0);
            set(read(model, "items"), "untilSpawn", Long.MAX_VALUE);
            for (int i = 0; i < 1999; i++) tick(preview);
            assertFalse(items.isWaitingForServe(), "the fixture is an active rally, not a serve wait");
            effects.activate(0, Type.GROW);
            now.set(40_000_000_000L);
            preview.pulse();
            long remaining = items.snapshot().getEffects().getSizeRemainingNanos(0);
            now.set(59_999_999_999L);
            preview.pulse();
            assertEquals(remaining, items.snapshot().getEffects().getSizeRemainingNanos(0));
            assertEquals(Boolean.TRUE, read(items, "paused"));
            now.incrementAndGet();
            preview.pulse();
            assertSame(items, read(preview, "game"));
            assertEquals(remaining - 10_000_000L, preview.snapshot().getEffects().getSizeRemainingNanos(0),
                    "only the first visible tick after resuming consumes time");
            assertEquals(Boolean.FALSE, read(items, "paused"));
        }
    }

    @Test
    @DisplayName("TC-012.8.2 The tracking-only demo applies incidental pickups and real next-hit charges")
    void usesTheCompletePickupAndReboundRules() throws Exception {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            preview.start();
            now.set(20_000_000_000L);
            preview.pulse();
            PongSessionController active = (PongSessionController) read(preview, "game");
            GameSession model = (GameSession) read(active, "session");
            Ball ball = (Ball) read(model, "ball");
            ball.setSpeed(0, 0);
            PowerUpField field = (PowerUpField) read(model, "items");
            ((Random) read(field, "random")).setSeed(1);
            Field delay = PowerUpField.class.getDeclaredField("untilSpawn");
            delay.setAccessible(true);
            delay.setLong(field, 0);
            tick(preview);
            assertEquals(Type.FAST, preview.snapshot().getItem().getType());
            set(field, "y", 209.0); // An incidental catch on the chase path, not deliberate item steering.
            for (int i = 0; i < 330; i++) tick(preview);
            assertNull(preview.snapshot().getItem());
            int owner = preview.snapshot().getEffects().getShotType(0) == Type.FAST ? 0 : 1;
            assertEquals(Type.FAST, preview.snapshot().getEffects().getShotType(owner));
            assertEquals(0, preview.snapshot().getBallVelocityX(), "pickup did not change velocity");
            GameSession.PaddleState paddle = owner == 0 ? model.snapshot().getLeftPaddle()
                    : model.snapshot().getRightPaddle();
            ball.setLocation(owner == 0 ? 22 : 768, paddle.getY() + paddle.getHeight() / 2);
            ball.setSpeed(owner == 0 ? -3 : 3, 0);
            tick(preview);
            assertEquals(4.95, Math.abs(preview.snapshot().getBallVelocityX()), 1e-9);
            assertNull(preview.snapshot().getEffects().getShotType(owner));
        }
    }

    @Test
    @DisplayName("TC-019.15 The tracking-only preview can incidentally collect a debuff")
    void allowsAnIncidentalMovingDebuff() throws Exception {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            preview.start();
            now.set(20_000_000_000L);
            preview.pulse();
            GameSession model = (GameSession) read(read(preview, "game"), "session");
            ((Ball) read(model, "ball")).setSpeed(0, 0);
            Object items = read(model, "items");
            set(items, "type", Type.SLOW);
            set(items, "x", 650.0);
            set(items, "y", 209.0);
            set(items, "side", 1);
            for (int i = 0; i < 150; i++) tick(preview);
            assertNull(preview.snapshot().getItem(), "the item crossed the whole paddle lane");
            assertEquals(Type.SLOW, preview.snapshot().getEffects().getShotType(1), "the demo follows the ball instead of avoiding items");
        }
    }

    private static void set(Object owner, String name, Object value) throws Exception {
        Field field = PowerUpField.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(owner, value);
    }

    @Test
    @DisplayName("TC-012.8.3 Closing a home page retires both variants and all their effects")
    void closesBothOwnedGames() throws Exception {
        PongPreviewController preview = new PongPreviewController(790, 419, now::get);
        preview.start();
        now.set(20_000_000_000L);
        preview.pulse();
        PongSessionController[] variants = {(PongSessionController) read(preview, "plain"),
                (PongSessionController) read(preview, "powered")};
        preview.close();
        preview.close();
        assertFalse(preview.isRunning());
        assertThrows(IllegalStateException.class, preview::start);
        for (PongSessionController variant : variants) {
            assertFalse(variant.isRunning());
            assertThrows(IllegalStateException.class, variant::start);
            assertNull(variant.snapshot().getItem());
            assertNull(variant.snapshot().getEffects().getShotType(0));
        }
        preview.pulse();
    }

    @Test
    @DisplayName("TC-019.15 Manual choice resets the deadline and encounter illustrations freeze Classic")
    void manualSelectionAndHiddenCourtPreserveTheVisibleClock() {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            preview.start(); preview.selectVariant(true);
            now.set(10_000_000L); preview.pulse();
            long active = preview.snapshot().getActiveNanos();
            preview.setVisible(false); now.set(20_000_000_000L); preview.pulse();
            assertEquals(active, preview.snapshot().getActiveNanos());
            preview.selectVariant(false); assertFalse(preview.isRunning());
            preview.setVisible(true); assertTrue(preview.isRunning());
            now.set(39_999_999_999L); preview.pulse();
            assertFalse(preview.snapshot().getOptions().hasPowerUps());
            now.incrementAndGet(); preview.pulse();
            assertTrue(preview.snapshot().getOptions().hasPowerUps());
        }
    }

    @Test void offPathUsefulItemsDoNotChangeTracking() throws Exception {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            preview.start(); preview.selectVariant(true);
            GameSession model = (GameSession) read(read(preview, "game"), "session");
            ((Ball) read(model, "ball")).setSpeed(0, 0);
            Object items = read(model, "items"); set(items, "type", Type.GROW);
            set(items, "x", 650.0); set(items, "y", 70.0); set(items, "side", 1);
            int initial = preview.snapshot().getRightPaddle().getY();
            for (int i = 0; i < 100; i++) tick(preview);
            assertEquals(initial, preview.snapshot().getRightPaddle().getY());
            assertNull(preview.snapshot().getEffects().getSizeType(1));
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("TC-019.18 Both live Classic demonstrations use actual paddle-motion deflection")
    void liveDemonstrationsUseMovingPaddleResponse(boolean powered) throws Exception {
        try (PongPreviewController preview = new PongPreviewController(790, 419, now::get)) {
            preview.start(); preview.selectVariant(powered);
            GameSession model = (GameSession) read(read(preview, "game"), "session");
            Ball ball = (Ball) read(model, "ball");
            ball.setLocation(80, 180); ball.setSpeed(-3, 0); tick(preview);
            ball.setLocation(22, 180); ball.setSpeed(-3, 0); tick(preview);
            assertTrue(preview.snapshot().getBallVelocityX() > 0);
            assertEquals(-1.5, preview.snapshot().getBallVelocityY(), 1e-9,
                    "the chasing paddle carries the initially horizontal ball upward");
        }
    }

    private void tick(PongPreviewController preview) { now.addAndGet(10_000_000L); preview.pulse(); }

    private static Object read(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
