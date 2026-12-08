package org.comp2059.pong.control;

import java.lang.reflect.Field;
import org.comp2059.pong.Ball;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PowerUpEffects;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.PowerUpField;
import org.comp2059.pong.PongOptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-012.5.5 Item steering protects the ball before pursuing or avoiding a pickup")
class PickupSteeringTest {
    @Test
    void leavesTheBallTargetAloneWithoutAnItem() throws Exception {
        Frame frame = new Frame();
        assertEquals(250, frame.target(1, 250, 520, 180));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void ignoresItemsTravellingTowardsTheOtherPlayer(int side) throws Exception {
        Frame frame = new Frame();
        frame.item(Type.GROW, side == 0 ? 650 : 140, 300, 1 - side);
        assertEquals(250, frame.target(side, 250, 520, 180));
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"GROW", "FAST"})
    void followsReachableBuffsWithTimeToReturn(Type type) throws Exception {
        Frame frame = new Frame();
        frame.item(type, 650, 300, 1);
        assertEquals(300, frame.target(1, 209, 520, 180));
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"GROW", "FAST"})
    void doesNotChaseAnUnreachableBuff(Type type) throws Exception {
        Frame frame = new Frame();
        frame.item(type, 760, 30, 1);
        assertEquals(209, frame.target(1, 209, 520, 180));
    }

    @Test
    void rejectsABuffWhenTheBallIsAlreadyAnImmediateThreat() throws Exception {
        Frame frame = new Frame();
        frame.ball.setLocation(700, 209);
        frame.ball.setSpeed(6, 0);
        frame.item(Type.GROW, 650, 300, 1);
        assertEquals(209, frame.target(1, 209, 520, 180));
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"SHRINK", "SLOW"})
    void safelyAvoidsEitherDebuffWithLegalPaddleTravel(Type type) throws Exception {
        Frame frame = new Frame();
        frame.item(type, 650, 209, 1);
        double target = frame.target(1, 209, 520, 180);
        assertTrue(Math.abs(target - 209) >= 79);
        assertTrue(target >= 58 && target <= 361);
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"SHRINK", "SLOW"})
    void acceptsADebuffRatherThanAbandonAnUrgentBall(Type type) throws Exception {
        Frame frame = new Frame();
        frame.ball.setLocation(700, 209);
        frame.ball.setSpeed(6, 0);
        frame.item(type, 650, 209, 1);
        assertEquals(209, frame.target(1, 209, 520, 180));
    }

    @Test
    void choosesTheLegalSideOfAnEdgePickup() throws Exception {
        Frame frame = new Frame();
        frame.ball.setLocation(80, 100);
        frame.ball.setSpeed(3, 0);
        frame.item(Type.SHRINK, 650, 15, 1);
        assertEquals(100, frame.target(1, 100, 520, 180),
                "the ball target already clears this edge item without a detour");
    }

    @Test
    void doesNotAttemptALateImpossibleDodge() throws Exception {
        Frame frame = new Frame();
        frame.item(Type.SLOW, 760, 209, 1);
        assertEquals(209, frame.target(1, 209, 520, 180));
    }

    @Test
    void releasesAvoidanceOnlyAfterTheItemHasClearedThePaddle() throws Exception {
        Frame frame = new Frame();
        frame.ball.setSpeed(0, 0);
        frame.game.hold(GameSession.Control.RIGHT_UP);
        for (int i = 0; i < 3; i++) frame.game.advanceHeldControls(50_000_000L);
        frame.game.clearHeldControls();
        frame.item(Type.SLOW, 780, 209, 1);
        assertEquals(131, frame.target(1, 209, 520, 0));
        frame.item(Type.SLOW, 798, 209, 1);
        assertEquals(209, frame.target(1, 209, 520, 0));
    }

    @Test
    void doesNotCrossADebuffOnTheWayToAnOtherwiseSafeTarget() throws Exception {
        Frame frame = new Frame();
        frame.ball.setSpeed(0, 0);
        ((PowerUpEffects) read(frame.game, "effects")).activate(1, Type.SHRINK);
        frame.game.advanceTick();
        frame.game.hold(GameSession.Control.RIGHT_DOWN);
        for (int i = 0; i < 6; i++) frame.game.advanceHeldControls(50_000_000L);
        frame.game.clearHeldControls();
        frame.item(Type.SLOW, 780, 300, 1);
        double centre = frame.game.snapshot().getRightPaddle().getY() + 27.5;
        assertEquals(centre, frame.target(1, 209, 520, 0));
    }

    @Test
    void usesTheSameRulesForTheLeftPreviewPlayer() throws Exception {
        Frame frame = new Frame();
        frame.ball.setLocation(80, 209);
        frame.ball.setSpeed(3, 0);
        frame.item(Type.GROW, 140, 300, 0);
        assertEquals(300, frame.target(0, 209, 600, 0));
        frame.item(Type.SLOW, 140, 209, 0);
        assertTrue(Math.abs(frame.target(0, 209, 600, 0) - 209) >= 79);
    }

    private static final class Frame {
        private final GameSession game = new GameSession(new PongOptions(PongOptions.Mode.COMPUTER,
                PongOptions.Difficulty.HARD, true));
        private final Ball ball;
        private Frame() throws Exception {
            game.reset(790, 419);
            game.start();
            ball = (Ball) read(game, "ball");
            ball.setLocation(700, 209);
            ball.setSpeed(-3, 0);
        }
        private void item(Type type, double x, double y, int side) throws Exception {
            PowerUpField field = (PowerUpField) read(game, "items");
            set(field, "type", type); set(field, "x", x); set(field, "y", y); set(field, "side", side);
        }
        private double target(int side, double ballTarget, int speed, int delay) {
            GameSession.Snapshot state = game.snapshot();
            return PickupSteering.target(state, side == 0 ? state.getLeftPaddle() : state.getRightPaddle(),
                    side, ballTarget, speed, delay);
        }
    }

    private static Object read(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); return field.get(owner);
    }
    private static void set(Object owner, String name, Object value) throws Exception {
        Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); field.set(owner, value);
    }
}
