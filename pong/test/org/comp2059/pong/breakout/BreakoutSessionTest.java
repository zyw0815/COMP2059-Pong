package org.comp2059.pong.breakout;

import java.time.Duration;
import org.comp2059.pong.PowerUpEffects;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;
import org.comp2059.pong.breakout.BreakoutSnapshot.Pickup;
import org.comp2059.pong.breakout.BreakoutSnapshot.Projectile;
import org.comp2059.pong.breakout.BreakoutSession.State;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-018 Breakout phases, effects and shared lives")
class BreakoutSessionTest {
    @Test
    @DisplayName("TC-018.1 Opening shows the Boss and locks both paddles for three seconds")
    void opening() {
        try (BreakoutSession game = new BreakoutSession(true, true)) {
            BreakoutSnapshot before = game.snapshot();
            assertEquals(24, before.bricks.size());
            assertEquals(3, before.lives);
            assertEquals(20, before.bossHealth);
            advance(game, 2_990, 1, -1);
            assertEquals(State.SERVING, game.state);
            assertEquals(before.ball.x, game.snapshot().ball.x);
            assertEquals(before.paddles.get(0).y, game.snapshot().paddles.get(0).y);
            game.advance(10_000_000, 1, -1);
            assertEquals(State.PLAYING, game.state);
        }
    }

    @Test
    @DisplayName("TC-018.2 Two vertical paddles move independently and clamp at the court edges")
    void cooperativeMovement() {
        try (BreakoutSession game = active(true)) {
            BreakoutSnapshot layout = game.snapshot();
            assertEquals(30, layout.paddles.get(0).x);
            assertEquals(80, layout.paddles.get(1).x);
            assertTrue(layout.paddles.get(0).x < layout.paddles.get(1).x);
            assertTrue(layout.boss.x > BreakoutSession.WIDTH / 2.0);
            game.advance(50_000_000, 1, -1);
            assertEquals(239.5, game.paddleY[0]);
            assertEquals(179.5, game.paddleY[1]);
            advance(game, 2000, 1, -1);
            assertTrue(game.snapshot().paddles.get(0).y + 108 <= BreakoutSession.HEIGHT);
            assertTrue(game.snapshot().paddles.get(1).y >= 0);
        }
    }

    @Test
    @DisplayName("TC-018.3 One miss consumes one shared life and clears pending activity")
    void miss() {
        try (BreakoutSession game = active(true)) {
            game.effects.activate(0, Type.GROW);
            game.effects.activate(1, Type.FAST);
            game.hazards.add(new Projectile(new Body(0, 100, 12, 16), -1));
            game.pickups.add(new Pickup(new Body(0, 100, 24, 24), Type.SLOW));
            game.x = -5;
            game.y = 10;
            game.vx = -420;
            game.advance(50_000_000, 0, 0);
            assertEquals(2, game.lives);
            assertEquals(State.SERVING, game.state);
            assertTrue(game.hazards.isEmpty());
            assertTrue(game.pickups.isEmpty());
            assertNull(game.effects.snapshot().getSizeType(0));
            assertNull(game.effects.snapshot().getShotType(1));
            assertEquals(1, game.flightMultiplier);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("TC-018.4 Both shield formations lead to an exposed core in solo and co-op")
    void progression(boolean cooperative) {
        try (BreakoutSession game = active(cooperative)) {
            game.lives = 2;
            game.effects.activate(0, Type.GROW);
            strikeOnlyBrick(game);
            assertEquals(2, game.phase);
            assertEquals(22, game.bricks.size());
            assertEquals(10, game.score);
            assertEquals(3, game.lives);
            assertNull(game.effects.snapshot().getSizeType(0));
            game.state = State.PLAYING;
            strikeOnlyBrick(game);
            assertEquals(3, game.phase);
            assertTrue(game.bricks.isEmpty());
            assertEquals(20, game.score);
            assertEquals(20, game.bossHealth);
            assertEquals(State.SERVING, game.state);
        }
    }

    @Test
    @DisplayName("TC-018.5 Shielded core contact rebounds without health loss")
    void shieldedBoss() {
        try (BreakoutSession game = active(false)) {
            strikeCore(game);
            assertEquals(20, game.bossHealth);
            assertTrue(game.vx < 0);
        }
    }

    @ParameterizedTest
    @ValueSource(doubles = {.5, 1, 1.5})
    @DisplayName("TC-018.6 Slow, normal and fast core hits cause one, one and two damage")
    void coreDamage(double multiplier) {
        try (BreakoutSession game = active(false)) {
            game.phase = 3;
            game.bricks.clear();
            flight(game, multiplier);
            strikeCore(game);
            assertEquals(20 - (multiplier > 1 ? 2 : 1), game.bossHealth);
        }
    }

    @Test
    @DisplayName("TC-018.7 Victory is terminal and captures exactly one immutable completion")
    void victory() {
        try (BreakoutSession game = active(false)) {
            game.phase = 3;
            game.bricks.clear();
            game.bossHealth = 1;
            game.score = 460;
            strikeCore(game);
            BreakoutResult result = game.snapshot().result;
            assertNotNull(result);
            assertTrue(result.victory);
            assertEquals(460, result.score);
            assertEquals(State.WON, game.state);
            advance(game, 1000, 1, 1);
            game.close();
            game.close();
            assertSame(result, game.snapshot().result);
            assertEquals(0, game.bossHealth);
        }
    }

    @Test
    @DisplayName("TC-018.8 Three misses terminate; abandoning a fresh session is not a completion")
    void lossAndAbandonment() {
        try (BreakoutSession game = active(false)) {
            for (int life = 3; life > 0; life--) {
                game.state = State.PLAYING;
                game.x = -5;
                game.y = 10;
                game.vx = -420;
                game.advance(10_000_000, 0, 0);
                assertEquals(life - 1, game.lives);
            }
            assertEquals(State.LOST, game.state);
            assertFalse(game.snapshot().result.victory);
            try (BreakoutSession abandoned = new BreakoutSession(false, true)) {
                abandoned.close();
                assertNull(abandoned.snapshot().result);
            }
        }
    }

    @Test
    @DisplayName("TC-018.9 Boss warns before firing; pause freezes warning and flight clocks")
    void telegraph() {
        try (BreakoutSession game = active(false)) {
            game.phase = 2;
            game.vx = 0;
            game.vy = 0;
            advance(game, 3800, 0, 0);
            assertFalse(Double.isNaN(game.warningY));
            assertTrue(game.hazards.isEmpty());
            double lane = game.warningY;
            game.pause();
            advance(game, 3000, 1, 1);
            assertEquals(lane, game.warningY);
            game.resume();
            advance(game, 990, 0, 0);
            assertTrue(game.hazards.isEmpty());
            game.advance(10_000_000, 0, 0);
            assertEquals(1, game.hazards.size());
            assertTrue(Double.isNaN(game.warningY));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    @DisplayName("TC-018.10 A hazard touching either paddle removes one shared life, clearing all hazards")
    void hazards(int player) {
        try (BreakoutSession game = active(true)) {
            Body paddle = game.snapshot().paddles.get(player);
            double start = paddle.x + paddle.width + 1;
            int direction = -1;
            game.hazards.add(new Projectile(new Body(start, paddle.y, 16, 12), direction));
            game.hazards.add(new Projectile(new Body(start, paddle.y + 15, 16, 12), direction));
            game.advance(50_000_000, 0, 0);
            assertEquals(2, game.lives);
            assertTrue(game.hazards.isEmpty());
        }
    }

    @ParameterizedTest
    @EnumSource(Type.class)
    @DisplayName("TC-018.11 Four falling pickups target only the catching paddle")
    void collector(Type type) {
        try (BreakoutSession game = active(true)) {
            game.paddleY[0] = 90;
            game.paddleY[1] = 300;
            Body paddle = game.snapshot().paddles.get(1);
            game.pickups.add(new Pickup(new Body(paddle.x + paddle.width, 290, 24, 24), type));
            game.advance(10_000_000, 0, 0);
            assertTrue(game.pickups.isEmpty());
            if (type.isPaddle()) assertEquals(type, game.effects.snapshot().getSizeType(1));
            else {
                assertEquals(type, game.effects.snapshot().getShotType(1));
                rebound(game, 1);
                assertEquals(type.getMultiplier(), game.flightMultiplier);
                assertNull(game.effects.snapshot().getShotType(1));
            }
            assertNull(game.effects.snapshot().getSizeType(0));
            assertNull(game.effects.snapshot().getShotType(0));
        }
    }

    @Test
    @DisplayName("TC-018.12 Fast destroys exactly two bricks and rebounds normally from the second")
    void fastBudget() {
        try (BreakoutSession game = active(false)) {
            game.effects.activate(0, Type.FAST);
            rebound(game, 0);
            game.bricks.clear();
            game.bricks.add(new Body(110, 200, 10, 20));
            game.bricks.add(new Body(130, 200, 10, 20));
            game.bricks.add(new Body(150, 200, 10, 20));
            game.bricks.add(new Body(600, 200, 10, 20));
            game.x = 100;
            game.y = 210;
            game.vx = 630;
            game.vy = 0;
            int before = game.snapshot().impacts.size();
            game.advance(10_000_000, 0, 0);
            assertEquals(10, game.score);
            assertEquals(3, game.bricks.size());
            assertTrue(game.vx > 0);
            assertEquals(1.5, game.flightMultiplier);
            game.advance(40_000_000, 0, 0);
            assertEquals(20, game.score);
            assertEquals(2, game.bricks.size());
            assertEquals(150, game.bricks.get(0).x);
            assertEquals(-420, game.vx, 1e-9);
            assertEquals(1, game.flightMultiplier);
            assertEquals(0, game.flightNanos);
            assertEquals(2, game.snapshot().impacts.size() - before);
        }
    }

    @ParameterizedTest
    @CsvSource({"0,false", "1,false", "0,true", "1,true"})
    @DisplayName("TC-018.12 Uncharged returns retain the remaining Fast budget; a fresh charge replaces it")
    void fastReturnBudget(int player, boolean freshCharge) {
        try (BreakoutSession game = active(true)) {
            game.effects.activate(0, Type.FAST);
            rebound(game, 0);
            game.bricks.clear();
            game.bricks.add(new Body(110, 200, 10, 20));
            game.bricks.add(new Body(130, 200, 10, 20));
            game.bricks.add(new Body(150, 200, 10, 20));
            game.bricks.add(new Body(600, 200, 10, 20));
            game.x = 100;
            game.y = 210;
            game.vx = 630;
            game.vy = 0;
            game.advance(10_000_000, 0, 0);
            assertEquals(10, game.score);
            assertEquals(1.5, game.flightMultiplier);
            long remaining = game.flightNanos;
            if (freshCharge) game.effects.activate(player, Type.FAST);
            rebound(game, player);
            assertNull(game.effects.snapshot().getShotType(player));
            assertEquals(1.5, game.flightMultiplier);
            if (freshCharge) assertEquals(PowerUpEffects.DURATION_NANOS, game.flightNanos);
            else assertEquals(remaining - 10_000_000, game.flightNanos);
            game.x = 120;
            game.y = 210;
            game.vx = 630;
            game.vy = 0;
            game.advance(45_000_000, 0, 0);
            assertEquals(freshCharge ? 30 : 20, game.score);
            assertEquals(freshCharge ? 1 : 2, game.bricks.size());
            assertEquals(freshCharge ? 600 : 150, game.bricks.get(0).x);
            assertEquals(-420, game.vx, 1e-9);
            assertEquals(1, game.flightMultiplier);
            assertEquals(0, game.flightNanos);
        }
    }

    @Test
    @DisplayName("TC-018.13 Slow rebounds normally without destroying or scoring a shield brick")
    void slowBrickContact() {
        try (BreakoutSession game = active(false)) {
            flight(game, .5);
            game.bricks.clear();
            game.bricks.add(new Body(600, 100, 20, 50));
            game.x = 592;
            game.y = 125;
            game.vx = 210;
            game.vy = 0;
            game.advance(20_000_000, 0, 0);
            assertEquals(1, game.bricks.size());
            assertEquals(0, game.score);
            assertTrue(game.pickups.isEmpty());
            assertEquals(1, game.phase);
            assertEquals(State.PLAYING, game.state);
            assertEquals(-420, game.vx, 1e-9);
            assertEquals(1, game.flightMultiplier);
            assertEquals(0, game.flightNanos);
        }
    }

    @ParameterizedTest
    @ValueSource(doubles = {.5, 1.5})
    @DisplayName("TC-018.40 Flight expires at six active seconds, retaining direction and frozen pause time")
    void flightExpiry(double multiplier) {
        try (BreakoutSession game = active(false)) {
            flight(game, multiplier);
            game.x = 300;
            game.y = 240;
            game.vx = 0;
            game.vy = 420 * multiplier;
            advance(game, 5990, 0, 0);
            assertEquals(multiplier, game.flightMultiplier);
            assertEquals(10_000_000, game.flightNanos);
            game.pause();
            advance(game, 2000, 0, 0);
            assertEquals(10_000_000, game.flightNanos);
            game.resume();
            double direction = Math.signum(game.vy);
            game.advance(10_000_000, 0, 0);
            assertEquals(1, game.flightMultiplier);
            assertEquals(0, game.flightNanos);
            assertEquals(direction * 420, game.vy, 1e-9);
        }
    }

    @Test
    @DisplayName("TC-018.14 Uncharged subsequent hits preserve remaining flight time without refreshing it")
    void flightPersists() {
        try (BreakoutSession game = active(false)) {
            flight(game, 1.5);
            game.flightNanos = 2_000_000_000L;
            rebound(game, 0);
            assertEquals(1.5, game.flightMultiplier);
            assertTrue(game.flightNanos < 2_000_000_000L);
            assertTrue(game.flightNanos > 1_900_000_000L);
        }
    }

    @Test
    @DisplayName("TC-018.15 Snapshot geometry is immutable and new sessions share no state")
    void isolation() {
        try (BreakoutSession first = active(true)) {
            BreakoutSnapshot snapshot = first.snapshot();
            first.effects.activate(0, Type.GROW);
            first.advance(50_000_000, 1, -1);
            assertNull(snapshot.effects.getSizeType(0));
            assertEquals(155.5, snapshot.paddles.get(0).y);
            assertThrows(UnsupportedOperationException.class, () -> snapshot.bricks.clear());
            try (BreakoutSession second = new BreakoutSession(false, false)) {
                assertEquals(1, second.snapshot().paddles.size());
                assertEquals(24, second.bricks.size());
                assertEquals(0, second.score);
            }
        }
    }

    @Test
    @DisplayName("TC-018.16 Stationary contact and extreme recovery return within a bounded update")
    void bounded() {
        try (BreakoutSession game = active(false)) {
            game.x = 678;
            game.y = 50;
            game.vx = 0;
            game.vy = 0;
            assertTimeoutPreemptively(Duration.ofSeconds(1), () -> game.advance(Long.MAX_VALUE, 1, 0));
            assertEquals(239.5, game.paddleY[0]);
            assertTrue(Double.isFinite(game.x));
            assertThrows(IllegalArgumentException.class, () -> game.advance(-1, 0, 0));
        }
    }

    @Test
    @DisplayName("TC-018.17 Round-corner misses do not count as rectangular hits")
    void roundedCorner() {
        Body rectangle = new Body(100, 100, 40, 20);
        assertNull(new BreakoutContact.Sweep(93, 94, 100, 0, 6).against(rectangle, .02, 2));
        BreakoutContact hit = new BreakoutContact.Sweep(90, 96, 200, 0, 6).against(rectangle, .05, 2);
        assertNotNull(hit);
        assertTrue(hit.nx < 0);
        assertTrue(hit.ny < 0);
        assertNull(new BreakoutContact.Sweep(94, 100, -200, 0, 6).against(rectangle, .05, 2));
    }

    private static BreakoutSession active(boolean cooperative) {
        BreakoutSession game = new BreakoutSession(cooperative, true);
        game.state = State.PLAYING;
        return game;
    }

    @Test
    @DisplayName("TC-018.22 Core-phase pickups remain obtainable and respect the items toggle")
    void corePickups() {
        try (BreakoutSession game = active(false)) {
            game.phase = 3;
            game.x = 20;
            game.y = 240;
            game.vx = 0;
            game.vy = 0;
            for (int type = 0; type < 4; type++) {
                // Isolate drop cadence; the dedicated hazard cases cover projectile contact.
                for (int step = 0; step < 600; step++) {
                    game.hazards.clear();
                    game.advance(10_000_000, 0, 0);
                }
                assertEquals(Type.values()[type], game.pickups.get(game.pickups.size() - 1).type);
            }
            try (BreakoutSession plain = new BreakoutSession(false, false)) {
                plain.state = State.PLAYING;
                plain.phase = 3;
                plain.vx = 0;
                plain.vy = 0;
                for (int step = 0; step < 600; step++) {
                    plain.hazards.clear();
                    plain.advance(10_000_000, 0, 0);
                }
                assertTrue(plain.pickups.isEmpty());
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"1,1", "1,2", "1,3", "2,1", "2,2", "2,3", "3,1", "3,2", "3,3"})
    @DisplayName("TC-018.42 Each cleared phase restores one shared life once, capped at three")
    void phaseLifeReward(int phase, int lives) {
        for (boolean cooperative : new boolean[]{false, true}) {
            try (BreakoutSession game = active(cooperative)) {
                game.phase = phase;
                game.lives = lives;
                if (phase < 3) {
                    strikeOnlyBrick(game);
                    assertEquals(phase + 1, game.phase);
                    assertEquals(State.SERVING, game.state);
                    assertEquals(10, game.score);
                } else {
                    game.bricks.clear();
                    game.bossHealth = 1;
                    strikeCore(game);
                    assertEquals(State.WON, game.state);
                    assertEquals(lives, game.snapshot().result.lives);
                }
                int rewarded = Math.min(3, lives + 1);
                assertEquals(rewarded, game.snapshot().lives);
                game.pause();
                advance(game, 1000, 0, 0);
                game.resume();
                advance(game, 1000, 0, 0);
                assertEquals(rewarded, game.snapshot().lives, "repeated updates never repeat the reward");
                if (phase == 3) {
                    game.close();
                    assertEquals(lives, game.snapshot().result.lives, "cleanup retains pre-recovery victory lives");
                }
            }
        }
    }

    private static void advance(BreakoutSession game, int millis, int left, int right) {
        for (int i = 0; i < millis; i += 10) game.advance(10_000_000, left, right);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    @DisplayName("TC-018.29 The left miss consumes one shared life; the right wall rebounds")
    void missAndRightWall(int boundary) {
        try (BreakoutSession game = active(true)) {
            game.x = boundary == 0 ? -5 : BreakoutSession.WIDTH - BreakoutSession.RADIUS - 1;
            game.y = 10;
            game.vx = boundary == 0 ? -420 : 420;
            game.vy = 0;
            game.advance(50_000_000, 0, 0);
            assertEquals(boundary == 0 ? 2 : 3, game.lives);
            assertEquals(boundary == 0 ? State.SERVING : State.PLAYING, game.state);
            if (boundary == 1) assertTrue(game.vx < 0);
        }
    }

    @Test
    @DisplayName("TC-018.30 Boss attacks alternate paddle targets while travelling left")
    void alternatingAttacks() {
        try (BreakoutSession game = active(true)) {
            game.phase = 2;
            game.vx = 0;
            game.vy = 0;
            game.paddleY[0] = 100;
            game.paddleY[1] = 300;
            for (int player = 0; player < 2; player++) {
                advance(game, 3800, 0, 0);
                assertEquals(game.paddleY[player], game.warningY);
                assertEquals(-1, game.warningDirection);
                advance(game, 1000, 0, 0);
                assertEquals(1, game.hazards.size());
                Projectile hazard = game.hazards.get(0);
                assertEquals(-1, hazard.direction);
                double previousX = hazard.body.x;
                game.advance(10_000_000, 0, 0);
                assertTrue((game.hazards.get(0).body.x - previousX) * hazard.direction > 0);
                game.hazards.clear();
            }
        }
    }

    @Test
    @DisplayName("TC-018.28 Centre-bound returns do not rebound again from the paddle they have left")
    void rightReturnPassesFront() {
        try (BreakoutSession game = active(true)) {
            game.x = 60;
            game.y = game.paddleY[0];
            game.vx = 420;
            game.vy = 0;
            game.advance(50_000_000, 0, 0);
            game.advance(50_000_000, 0, 0);
            assertTrue(game.x > 90);
            assertEquals(420, game.vx);
            assertEquals(3, game.lives);
        }
    }

    private static void strikeOnlyBrick(BreakoutSession game) {
        game.bricks.clear();
        game.bricks.add(new Body(100, 100, 50, 20));
        game.x = 125;
        game.y = 128;
        game.vx = 0;
        game.vy = -420;
        game.advance(10_000_000, 0, 0);
    }

    private static void strikeCore(BreakoutSession game) {
        game.x = BreakoutSession.WIDTH - 64;
        game.y = game.bossY;
        game.vx = 420 * game.flightMultiplier;
        game.vy = 0;
        game.advance(20_000_000, 0, 0);
    }

    private static void flight(BreakoutSession game, double multiplier) {
        game.flightMultiplier = multiplier;
        game.flightNanos = PowerUpEffects.DURATION_NANOS;
    }

    private static void rebound(BreakoutSession game, int player) {
        Body paddle = game.snapshot().paddles.get(player);
        game.x = paddle.x + paddle.width + BreakoutSession.RADIUS + 1;
        game.y = paddle.y + paddle.height / 2;
        game.vx = -400;
        game.vy = 100;
        game.advance(10_000_000, 0, 0);
        assertTrue(game.vx > 0);
    }
    @ParameterizedTest
    @CsvSource({"1,false,0,-1", "2,false,0,1", "3,false,0,-1", "1,true,0,1", "1,true,1,-1", "3,true,1,1"})
    @DisplayName("TC-019.18 Moving paddles alter shield and core rebounds in both player modes")
    void movingPaddleDeflectsInEveryEncounter(int phase, boolean cooperative, int player, int direction) throws Exception {
        double[] moving = motionRebound(phase, cooperative, player, direction, null, false);
        double[] still = motionRebound(phase, cooperative, player, direction, null, true);
        assertTrue(direction * (moving[1] - still[1]) > 0, "moving with or against vertical flight changes its component");
        assertTrue(moving[0] > 0, "outgoing flight remains in front of the paddle");
        assertTrue(Math.hypot(moving[0], moving[1]) <= 420 + 1e-9);
    }

    @ParameterizedTest
    @EnumSource(value = Type.class, names = {"FAST", "SLOW"})
    void encounterCarryRetainsShotScaling(Type type) throws Exception {
        double[] moving = motionRebound(3, false, 0, -1, type, false);
        double[] still = motionRebound(3, false, 0, -1, type, true);
        assertEquals(-150 * type.getMultiplier(), moving[1] - still[1], 1e-9);
        assertEquals(type.getMultiplier(), moving[2]);
        assertTrue(Math.hypot(moving[0], moving[1]) <= 420 * type.getMultiplier() + 1e-9);
    }

    @Test void pressingAgainstEncounterBoundaryAddsNoMotion() {
        try (BreakoutSession moving = new BreakoutSession(false, false);
             BreakoutSession still = new BreakoutSession(false, false)) {
            for (BreakoutSession game : new BreakoutSession[] {moving, still}) {
                game.state = State.PLAYING; game.paddleY[0] = 54;
                game.x = 47; game.y = 74; game.vx = -420; game.vy = 0;
            }
            moving.advance(10_000_000L, -1, 0); still.advance(10_000_000L, 0, 0);
            assertEquals(still.vx, moving.vx, 1e-9); assertEquals(still.vy, moving.vy, 1e-9);
        }
    }

    private static double[] motionRebound(int phase, boolean cooperative, int player,
                                          int direction, Type charge, boolean stationary) throws Exception {
        try (BreakoutSession game = new BreakoutSession(cooperative, true, phase == 3 ? 3 : 1)) {
            game.state = State.PLAYING; game.phase = phase;
            game.score = phase == 2 ? 240 : game.score;
            java.lang.reflect.Method formation = BreakoutSession.class.getDeclaredMethod("formation");
            formation.setAccessible(true); formation.invoke(game);
            int beforeScore = game.score;
            if (stationary) game.paddleY[player] += direction * 6;
            if (charge != null) game.effects.activate(player, charge);
            game.x = (player == 0 ? 30 : 80) + 17;
            game.y = BreakoutSession.HEIGHT / 2.0 + direction * 6 + 20;
            game.vx = -420; game.vy = 0;
            game.advance(10_000_000L, player == 0 && !stationary ? direction : 0,
                    player == 1 && !stationary ? direction : 0);
            assertEquals(beforeScore, game.score, "paddle motion does not award points");
            return new double[] {game.vx, game.vy, game.flightMultiplier};
        }
    }

}
