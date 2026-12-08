package org.comp2059.pong.control;

import java.lang.reflect.Field;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.comp2059.pong.Ball;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.PongOptions.Difficulty;
import org.comp2059.pong.PowerUpEffects;
import org.comp2059.pong.PowerUpField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.junit.jupiter.api.Assertions.*;

class ComputerOpponentTest {
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("TC-012.5.2 A delayed observation cannot influence movement before its deadline")
    void delaysTheFirstDecision(Difficulty difficulty) throws Exception {
        assertEquals(120, difficulty.getReactionMillis());
        assertEquals(600, difficulty.getPaddleSpeed());
        GameSession game = model(difficulty);
        ball(game).setLocation(395, 80);
        ball(game).setSpeed(3, -3);
        ComputerOpponent computer = new ComputerOpponent(game, new FixedRandom(.5));
        computer.update(0, false);
        computer.update(difficulty.getReactionMillis() * 1_000_000L - 1, false);
        game.advanceHeldControls(50_000_000L);
        assertEquals(154, game.snapshot().getRightPaddle().getY());
        computer.update(1, false);
        game.advanceHeldControls(50_000_000L);
        int y = game.snapshot().getRightPaddle().getY();
        if (difficulty == Difficulty.EASY) assertEquals(124, y, "delayed tracking follows the upper ball");
        else assertEquals(184, y, "delayed prediction anticipates a lower reflected intercept");
        assertEquals(154, game.snapshot().getLeftPaddle().getY());
    }

    @Test
    @DisplayName("TC-012.5.2 Hard uses a stable imperfect intercept instead of per-frame aim jitter")
    void keepsAimErrorStableDuringAnIncomingFlight() throws Exception {
        GameSession game = model(Difficulty.HARD);
        ball(game).setLocation(395, 80);
        ball(game).setSpeed(3, -3);
        ComputerOpponent computer = new ComputerOpponent(game, new FixedRandom(0));
        computer.update(0, false);
        computer.update(120_000_000L, false);
        assertEquals(222, target(computer), 1e-9);
        computer.update(120_000_000L, false);
        assertEquals(222, target(computer), 1e-9);
        ComputerOpponent other = new ComputerOpponent(game, new FixedRandom(.75));
        other.update(0, false);
        other.update(120_000_000L, false);
        assertEquals(312, target(other), 1e-9);
    }

    @Test
    @DisplayName("TC-012.5.2 Hard deliberately misjudges some incoming flights without frame jitter")
    void includesBoundedOccasionalMistakes() throws Exception {
        GameSession game = model(Difficulty.HARD);
        ball(game).setLocation(395, 80);
        ball(game).setSpeed(3, -3);
        ComputerOpponent computer = new ComputerOpponent(game, new Random(101));
        int mistakes = 0;
        for (int flight = 0; flight < 400; flight++) {
            computer.reset();
            computer.update(0, false);
            computer.update(120_000_000L, false);
            double error = Math.abs(target(computer) - 312);
            if (error >= 90) mistakes++;
            else assertEquals(0, error, 1e-9, "the other flights have no added error");
            assertTrue(error < 130, "even a mistaken target is bounded");
            double chosen = target(computer);
            computer.update(20_000_000L, false);
            assertEquals(chosen, target(computer), 1e-9, "the aim does not jitter during a flight");
        }
        assertTrue(mistakes >= 25 && mistakes <= 55, "seeded sample reflects the 10% mistake setting");
        assertEquals(600, Difficulty.EASY.getPaddleSpeed());
        assertEquals(600, Difficulty.HARD.getPaddleSpeed());
    }

    @Test
    @DisplayName("TC-012.5.2 Easy remains plain delayed tracking without Hard's random errors")
    void easyDoesNotUseHardMisjudgements() throws Exception {
        GameSession game = model(Difficulty.EASY);
        ball(game).setLocation(395, 80);
        ball(game).setSpeed(3, -3);
        for (double sample : new double[] {0, .75}) {
            ComputerOpponent computer = new ComputerOpponent(game, new FixedRandom(sample));
            computer.update(0, false);
            computer.update(120_000_000L, false);
            assertEquals(80, target(computer), 1e-9);
        }
    }

    @Test
    void cannotInstantlyReadAChangedTrajectory() throws Exception {
        GameSession game = model(Difficulty.HARD);
        ball(game).setLocation(395, 80);
        ball(game).setSpeed(3, -3);
        ComputerOpponent computer = new ComputerOpponent(game, new FixedRandom(.5));
        computer.update(0, false);
        computer.update(120_000_000L, false);
        assertEquals(312, target(computer), 1e-9);
        ball(game).setLocation(400, 350);
        ball(game).setSpeed(3, 3);
        computer.update(10_000_000L, false);
        computer.update(119_999_999L, false);
        assertEquals(312, target(computer), 1e-9);
        computer.update(1, false);
        assertEquals(101, target(computer), 1e-9);
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void preservesHumanSpeedAndBoundsComputerTravel(Difficulty difficulty) throws Exception {
        GameSession game = model(difficulty);
        ball(game).setSpeed(0, 0);
        game.hold(Control.LEFT_DOWN);
        game.hold(Control.RIGHT_DOWN);
        game.advanceHeldControls(50_000_000L);
        assertEquals(184, game.snapshot().getLeftPaddle().getY());
        assertEquals(154 + difficulty.getPaddleSpeed() / 20, game.snapshot().getRightPaddle().getY());
        for (int i = 0; i < 100; i++) game.advanceHeldControls(50_000_000L);
        assertEquals(306, game.snapshot().getRightPaddle().getY());
        assertEquals(306, game.snapshot().getLeftPaddle().getY());
    }

    @Test
    @DisplayName("TC-012.5.3 Human arrow events cannot drive or release the computer paddle")
    void separatesHumanAndComputerInput() {
        AtomicLong clock = new AtomicLong();
        PongOptions options = new PongOptions(PongOptions.Mode.COMPUTER, Difficulty.HARD, false);
        try (PongSessionController controller = new PongSessionController(790, 419, clock::get, 0, options)) {
            controller.start();
            controller.pulse();
            assertFalse(controller.press(Control.RIGHT_UP));
            assertFalse(controller.press(Control.RIGHT_DOWN));
            assertTrue(controller.press(Control.LEFT_DOWN));
            clock.addAndGet(50_000_000L);
            controller.pulse();
            assertEquals(184, controller.snapshot().getLeftPaddle().getY());
            assertEquals(154, controller.snapshot().getRightPaddle().getY());
            controller.release(Control.RIGHT_UP);
            controller.clearHeldControls();
            controller.pause();
            clock.addAndGet(10_000_000_000L);
            controller.pulse();
            assertEquals(154, controller.snapshot().getRightPaddle().getY());
            controller.resume();
        }
    }

    @Test
    @DisplayName("TC-012.7.4 Pausing freezes active effects and closure restores size/charges")
    void freezesAndClearsEffectsWithControllerLifetime() throws Exception {
        AtomicLong clock = new AtomicLong();
        PongOptions options = new PongOptions(PongOptions.Mode.LOCAL, Difficulty.EASY, true);
        try (PongSessionController controller = new PongSessionController(790, 419, clock::get, 0, options)) {
            GameSession model = (GameSession) field(controller, "session");
            PowerUpEffects effects = (PowerUpEffects) field(model, "effects");
            controller.start();
            effects.activate(0, PowerUpEffects.Type.GROW);
            effects.activate(1, PowerUpEffects.Type.FAST);
            controller.pulse();
            long remaining = controller.snapshot().getEffects().getSizeRemainingNanos(0);
            controller.pause();
            clock.addAndGet(10_000_000_000L);
            controller.pulse();
            assertEquals(remaining, controller.snapshot().getEffects().getSizeRemainingNanos(0));
            controller.resume();
            assertEquals(remaining, controller.snapshot().getEffects().getSizeRemainingNanos(0));
            controller.close();
            assertEquals(110, controller.snapshot().getLeftPaddle().getHeight());
            assertNull(controller.snapshot().getEffects().getShotType(1));
            assertFalse(controller.press(Control.LEFT_DOWN));
        }
    }

    @Test
    @DisplayName("TC-012.5.5 Delayed item observations use buff pursuit and safe debuff avoidance")
    void delaysPickupDecisionsAndDistinguishesTheirEffects() throws Exception {
        for (PowerUpEffects.Type type : new PowerUpEffects.Type[] {
                PowerUpEffects.Type.GROW, PowerUpEffects.Type.SHRINK}) {
            GameSession game = new GameSession(new PongOptions(PongOptions.Mode.COMPUTER, Difficulty.HARD, true));
            game.reset(790, 419);
            game.start();
            ball(game).setLocation(700, 209);
            ball(game).setSpeed(-3, 0);
            Object items = field(game, "items");
            set(items, "type", type);
            set(items, "x", 650.0);
            set(items, "y", type == PowerUpEffects.Type.GROW ? 300.0 : 209.0);
            set(items, "side", 1);
            ComputerOpponent computer = new ComputerOpponent(game, new FixedRandom(.5));
            computer.update(0, false);
            computer.update(119_999_999L, false);
            assertEquals(209.5, target(computer), "items cannot bypass the reaction delay");
            computer.update(1, false);
            if (type == PowerUpEffects.Type.GROW) assertEquals(300, target(computer));
            else assertTrue(Math.abs(target(computer) - 209) >= 79);
        }
    }

    private static void set(Object owner, String name, Object value) throws Exception {
        Field field = PowerUpField.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(owner, value);
    }

    private static GameSession model(Difficulty difficulty) {
        GameSession game = new GameSession(new PongOptions(PongOptions.Mode.COMPUTER, difficulty, false));
        game.reset(790, 419);
        game.start();
        return game;
    }

    private static Ball ball(GameSession game) throws Exception { return (Ball) field(game, "ball"); }
    private static double target(ComputerOpponent computer) throws Exception { return (double) field(computer, "target"); }
    private static Object field(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    private static final class FixedRandom extends Random {
        private static final long serialVersionUID = 1L;
        private final double value;
        private FixedRandom(double value) { this.value = value; }
        @Override public double nextDouble() { return value; }
    }
}
