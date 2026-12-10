package org.comp2059.pong;

import org.comp2059.pong.PowerUpEffects.Type;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-019.18 Paddle-motion deflection preserves geometry and limits")
class PaddleDeflectionTest {
    @ParameterizedTest
    @CsvSource({"300,100,600,250", "300,100,-600,-50", "300,-100,600,50",
            "-300,-100,-600,-250", "300,100,0,100", "0,420,600,420", "300,0,600,150"})
    void carriesOneQuarterOfActualVerticalMovement(double vx, double vy, double paddle, double expected) {
        assertEquals(expected, PaddleDeflection.vertical(vx, vy, paddle), 1e-9);
    }

    @ParameterizedTest
    @CsvSource({"300,10000,600", "-300,-10000,-600"})
    void boundsMovingReboundAngle(double vx, double vy, double paddle) {
        double result = PaddleDeflection.vertical(vx, vy, paddle);
        double horizontal = PaddleDeflection.horizontal(vx, vy, paddle);
        assertEquals(Math.toRadians(65), Math.atan2(Math.abs(result), Math.abs(horizontal)), 1e-9);
    }

    @Test void angleLimitingDoesNotCollapseTheSpeedOfASteepReturn() {
        double vx = PaddleDeflection.horizontal(1, 400, 600);
        double vy = PaddleDeflection.vertical(1, 400, 600);
        assertEquals(Math.hypot(1, 550), Math.hypot(vx, vy), 1e-9);
        assertTrue(vx > 200, "the vertical excess is redirected instead of discarded");
        assertEquals(Math.toRadians(65), Math.atan2(vy, vx), 1e-9);
    }

    @Test void rejectsNonFiniteInputs() {
        for (double value : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> PaddleDeflection.vertical(value, 1, 1));
            assertThrows(IllegalArgumentException.class, () -> PaddleDeflection.vertical(1, value, 1));
            assertThrows(IllegalArgumentException.class, () -> PaddleDeflection.vertical(1, 1, value));
        }
    }

    @ParameterizedTest
    @CsvSource({"0,LEFT_DOWN,1", "0,LEFT_UP,-1", "1,RIGHT_DOWN,1", "1,RIGHT_UP,-1"})
    void actualLocalAndComputerPaddlesTransferTheirMovement(int player, GameSession.Control control, int sign) {
        GameSession moving = game(player == 1, false);
        GameSession still = game(player == 1, false);
        moving.hold(control); moving.advanceHeldControls(10_000_000L);
        collideSameGeometry(moving, still, player);
        assertEquals(sign * 1.5, moving.snapshot().getBallVelocityY() - still.snapshot().getBallVelocityY(), 1e-9);
        assertEquals(player == 0 ? 1 : -1, moving.ball().getDirectionX());
        assertEquals(0, moving.snapshot().getLeftScore() + moving.snapshot().getRightScore());
    }

    @ParameterizedTest
    @EnumSource(Type.class)
    void effectScalingDoesNotChangeTheUnderlyingCarry(Type type) {
        GameSession moving = game(false, true);
        GameSession still = game(false, true);
        effects(moving).activate(0, type); effects(still).activate(0, type);
        moving.hold(GameSession.Control.LEFT_DOWN); moving.advanceHeldControls(10_000_000L);
        collideSameGeometry(moving, still, 0);
        double scale = type.isPaddle() ? 1 : type.getMultiplier();
        assertEquals(1.5 * scale, moving.snapshot().getBallVelocityY() - still.snapshot().getBallVelocityY(), 1e-9);
        assertEquals(scale, moving.snapshot().getBallFlightMultiplier());
    }

    @ParameterizedTest
    @CsvSource({"0,LEFT_UP,true", "0,LEFT_DOWN,false", "1,RIGHT_UP,true", "1,RIGHT_DOWN,false"})
    void aHeldKeyAtTheBoundaryProducesNoCarry(int player, GameSession.Control control, boolean top) {
        GameSession moving = game(player == 1, false);
        GameSession still = game(player == 1, false);
        Paddle paddle = moving.paddle(player);
        paddle.setLocation(paddle.getX(), top ? 3 : 416 - paddle.getHeight());
        moving.hold(control); moving.advanceHeldControls(10_000_000L);
        collideSameGeometry(moving, still, player);
        assertEquals(still.snapshot().getBallVelocityY(), moving.snapshot().getBallVelocityY(), 1e-9);
    }

    @ParameterizedTest
    @ValueSource(strings = {"release", "clear", "stop", "reset", "opposed"})
    void clearingInputDoesNotLeaveAnOldImpulse(String operation) {
        GameSession moving = game(false, false);
        GameSession still = game(false, false);
        moving.hold(GameSession.Control.LEFT_DOWN); moving.advanceHeldControls(10_000_000L);
        switch (operation) {
            case "release": moving.release(GameSession.Control.LEFT_DOWN); break;
            case "clear": moving.clearHeldControls(); break;
            case "stop": moving.stop(); moving.start(); break;
            case "reset": moving.reset(790, 419); moving.start(); break;
            default: moving.hold(GameSession.Control.LEFT_UP); moving.advanceHeldControls(10_000_000L); break;
        }
        collideSameGeometry(moving, still, 0);
        assertEquals(still.snapshot().getBallVelocityY(), moving.snapshot().getBallVelocityY(), 1e-9);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void carryStillRespectsOrdinaryAndChargedSpeedCaps(boolean fast) {
        GameSession game = game(false, true);
        if (fast) effects(game).activate(0, Type.FAST);
        game.hold(GameSession.Control.LEFT_DOWN); game.advanceHeldControls(10_000_000L);
        game.ball().setLocation(22, 209); game.ball().setSpeed(-12, 6);
        game.advanceTick();
        double vx = game.snapshot().getBallVelocityX();
        double vy = game.snapshot().getBallVelocityY();
        assertEquals(7.8 * (fast ? 1.5 : 1), Math.hypot(vx, vy), 1e-9);
        assertTrue(Math.atan2(Math.abs(vy), Math.abs(vx)) <= Math.toRadians(65) + 1e-9);
    }

    @Test @Timeout(1) void simultaneousWallContactNeverReceivesAnInwardImpulse() {
        Ball ball = CollisionFixtures.ballAt(20, 8, -3, -4);
        Paddle paddle = CollisionFixtures.leftPaddle(); paddle.setLocation(5, 3);
        ball.configureRallySpeed(.3, 7.8);
        ball.advanceTick(paddle, new Paddle(0, 0, 0, 0), player -> 1, player -> -600);
        assertTrue(ball.velocityX() > 0 && ball.velocityY() >= 0);
        assertTrue(ball.centreY() >= 9);
        assertTrue(Double.isFinite(ball.velocityX()) && Double.isFinite(ball.velocityY()));
    }

    @Test void seededMovingContactsRemainFiniteAndWithinTravelAndSpeedBudgets() {
        java.util.Random random = new java.util.Random(20591210L);
        for (int trial = 0; trial < 128; trial++) {
            int player = random.nextInt(2);
            GameSession game = game(player == 1, true);
            Type type = Type.values()[trial % Type.values().length];
            effects(game).activate(player, type);
            game.ball().setSpeed(0, 0); game.advanceTick();
            Paddle paddle = game.paddle(player);
            paddle.setLocation(paddle.getX(), 3 + random.nextInt(414 - paddle.getHeight()));
            GameSession.Control control = player == 0 ? GameSession.Control.LEFT_DOWN : GameSession.Control.RIGHT_UP;
            game.hold(control); game.advanceHeldControls((1 + random.nextInt(5)) * 10_000_000L);
            int x = player == 0 ? 22 : 768;
            int y = paddle.getY() + paddle.getHeight() / 2;
            game.ball().setLocation(x, y); game.ball().setSpeed(player == 0 ? -12 : 12, 0);
            assertFalse(game.advanceTick());
            GameSession.Snapshot result = game.snapshot();
            double cap = 7.8 * (type.isPaddle() ? 1 : type.getMultiplier());
            assertTrue(Double.isFinite(result.getBallVelocityX()) && Double.isFinite(result.getBallVelocityY()));
            assertTrue(Math.hypot(result.getBallVelocityX(), result.getBallVelocityY()) <= cap + 1e-9);
            double exactX = (Double) CollisionFixtures.read(Ball.class, game.ball(), "xCenter");
            double exactY = (Double) CollisionFixtures.read(Ball.class, game.ball(), "yCenter");
            assertTrue(Math.hypot(exactX - x, exactY - y) <= Math.max(7.8, cap) + 1e-9,
                    "pre-contact ordinary speed and post-contact effects share one travel budget");
            assertTrue(result.getBallY() >= 9 && result.getBallY() <= 410);
            assertEquals(player == 0 ? 1 : -1, game.ball().getDirectionX());
        }
    }

    private static GameSession game(boolean computer, boolean items) {
        GameSession game = new GameSession(new PongOptions(computer ? PongOptions.Mode.COMPUTER : PongOptions.Mode.LOCAL,
                PongOptions.Difficulty.EASY, items));
        game.reset(790, 419); game.start(); return game;
    }
    private static void collideSameGeometry(GameSession moving, GameSession still, int player) {
        Paddle paddle = moving.paddle(player);
        still.paddle(player).setLocation(paddle.getX(), paddle.getY());
        int y = paddle.getY() + paddle.getHeight() / 2;
        for (GameSession game : new GameSession[] {moving, still}) {
            game.ball().setLocation(player == 0 ? 22 : 768, y);
            game.ball().setSpeed(player == 0 ? -3 : 3, 1); game.advanceTick();
        }
    }
    private static PowerUpEffects effects(GameSession game) {
        return (PowerUpEffects) CollisionFixtures.read(GameSession.class, game, "effects");
    }
}
