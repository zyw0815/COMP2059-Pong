package org.comp2059.pong.breakout;

import java.util.ArrayList;
import java.util.List;
import org.comp2059.pong.PowerUpEffects;
import org.comp2059.pong.ImpactHistory;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;
import org.comp2059.pong.breakout.BreakoutSnapshot.Pickup;
import org.comp2059.pong.breakout.BreakoutSnapshot.Projectile;

/**
 * Owns one solo/cooperative three-phase Boss encounter, independent of JavaFX and classic Pong.
 * All calls belong to one owning thread. Timing is explicit; no background work is created.
 */
public final class BreakoutSession implements AutoCloseable {
    /** Playfield width in pixels. */ public static final int WIDTH = 790;
    /** Playfield height in pixels. */ public static final int HEIGHT = 419;
    /** Initial core health, used only after both shield formations are destroyed. */
    public static final int CORE_HEALTH = 20;
    /** Lifecycle visible to a view; pause freezes both physics and presentation time. */
    public enum State {
        /** Opening or replacement-ball countdown. */ SERVING,
        /** Active ball, paddles, effects and attacks. */ PLAYING,
        /** Explicit menu or focus-loss pause. */ PAUSED,
        /** Core destroyed; terminal until a new session is created. */ WON,
        /** Shared lives exhausted; terminal until a new session is created. */ LOST,
        /** Disposed session that cannot advance again. */ CLOSED
    }

    private static final int MAX_LIVES = 3;
    private static final long STEP = 10_000_000L;
    private static final long WAIT = 3_000_000_000L;
    private static final double SPEED = 420;
    private static final double PADDLE_SPEED = 600;
    private static final double PADDLE_LENGTH = 108;
    private static final double PADDLE_THICKNESS = 10;
    private static final int PADDLE = 1;
    private static final int BRICK = 2;
    private static final int CORE = 3;
    /** Whether a forward player-two paddle accompanies the rear player-one paddle. */
    final boolean cooperative;
    /** Collector-owned size effects and unused shot charges for this encounter. */
    final PowerUpEffects effects = new PowerUpEffects();
    /** Bounded history of resolved contacts for presentation. */
    final ImpactHistory impacts = new ImpactHistory();
    /** Undestroyed bricks in the current shield formation. */
    final List<Body> bricks = new ArrayList<>();
    /** Live directed Boss projectiles. */
    final List<Projectile> hazards = new ArrayList<>();
    /** Live collectible power-ups. */
    final List<Pickup> pickups = new ArrayList<>();
    /** Ball radius in playfield pixels. */
    static final double RADIUS = 6;
    /** Paddle-centre Y coordinates in pixels; index 0 is rear and index 1 is forward. */
    final double[] paddleY = { HEIGHT / 2.0, HEIGHT / 2.0 };
    private final double[] paddleVelocity = new double[2];
    /** Current encounter lifecycle, initially the opening countdown. */
    State state = State.SERVING;
    /** Current one-based Boss phase, from 1 to 3. */
    int phase;
    /** Shared lives remaining, initially three. */
    int lives = MAX_LIVES;
    /** Accumulated shield-brick points. */
    int score;
    /** Remaining exposed-core health; shield hits do not reduce it. */
    int bossHealth = CORE_HEALTH;
    /** Ball-centre X coordinate in pixels. */
    double x;
    /** Ball-centre Y coordinate in pixels. */
    double y;
    /** Horizontal ball velocity in pixels per second. */
    double vx;
    /** Vertical ball velocity in pixels per second. */
    double vy;
    /** Mechanical core centre Y coordinate in pixels. */
    double bossY = HEIGHT / 2.0;
    /** Pending horizontal attack lane Y in pixels, or NaN when no warning is active. */
    double warningY = Double.NaN;
    /** Pending attack direction: negative toward left, positive toward right; consult warningY for activity. */
    int warningDirection = -1;
    /** Current flight-speed multiplier; 1 means ordinary flight. */
    double flightMultiplier = 1;
    /** Nanoseconds remaining in the serve countdown. */
    long serveNanos = WAIT;
    /** Active-play nanoseconds remaining on the current Fast or Slow flight. */
    long flightNanos;
    /** Natural completion captured once, or null before victory or life exhaustion. */
    BreakoutResult result;
    /** Whether shield destruction and the exposed core can supply power-ups. */
    final boolean itemsEnabled;
    private State beforePause;
    private int penetrations;
    private int destroyed;
    private double bossDirection = 1;
    private long attackNanos;
    private long warningNanos;
    /** Simulated active-play nanoseconds, excluding countdowns and pause. */
    long activeNanos;
    /** Number of collected pickups in this encounter, retained across life loss. */
    long pickupSequence;
    private long coreItemNanos;
    private int nextCoreItem;
    private int attackNumber;

    /**
     * Starts a fresh encounter with three shared lives and a three-second opening countdown.
     * Clearing any Boss phase restores one shared life, capped at three.
     * Final victory captures the pre-recovery life count; recovery changes only the current state.
     * @param cooperative true for a rear player-one paddle and a forward player-two paddle, both on the left
     * @param itemsEnabled whether shield destruction and the exposed core supply the four power-ups
     */
    public BreakoutSession(boolean cooperative, boolean itemsEnabled) {
        this(cooperative, itemsEnabled, 1);
    }

    // Only the isolated home demonstration starts at the exposed-core phase.
    /**
     * Starts a normal encounter or an isolated exposed-core demonstration.
     * Phase-three demonstrations start with the points earned by clearing both shields.
     * @param cooperative whether both same-side paddles are enabled
     * @param itemsEnabled whether power-up drops are permitted
     * @param openingPhase 1 for normal play or 3 for the exposed-core demonstration
     * @throws IllegalArgumentException if openingPhase is neither 1 nor 3
     */
    BreakoutSession(boolean cooperative, boolean itemsEnabled, int openingPhase) {
        if (openingPhase != 1 && openingPhase != 3) throw new IllegalArgumentException("Unsupported demo phase");
        phase = openingPhase;
        score = openingPhase == 3 ? 460 : 0;
        this.cooperative = cooperative;
        this.itemsEnabled = itemsEnabled;
        formation();
        resetBall();
    }

    /**
     * Advances at most 50 ms, subdivided into bounded physics steps. Paused/terminal calls do nothing.
     * @param nanos non-negative elapsed wall-clock nanoseconds
     * @param qDirection negative/zero/positive means up/still/down for the leftmost player-one paddle
     * @param arrowDirection negative/zero/positive means up/still/down for the forward arrow-key paddle
     * @throws IllegalArgumentException for negative elapsed time
     */
    public void advance(long nanos, int qDirection, int arrowDirection) {
        if (nanos < 0) throw new IllegalArgumentException("Elapsed time cannot be negative");
        long remaining = Math.min(50_000_000L, nanos);
        while (remaining > 0 && (state == State.SERVING || state == State.PLAYING)) {
            long step = Math.min(STEP, remaining);
            tick(step, qDirection, arrowDirection);
            remaining -= step;
        }
    }

    private void tick(long nanos, int front, int rear) {
        if (state == State.SERVING) {
            serveNanos = Math.max(0, serveNanos - nanos);
            if (serveNanos == 0) state = State.PLAYING;
            return;
        }
        double seconds = nanos / 1_000_000_000.0;
        activeNanos += nanos;
        effects.advance(nanos);
        expireFlight(nanos);
        movePaddle(0, front, seconds);
        if (cooperative) movePaddle(1, rear, seconds);
        moveBoss(seconds, nanos);
        releaseCorePickup(nanos);
        moveBall(seconds);
        if (state != State.PLAYING) return;
        movePickups(seconds);
        moveHazards(seconds);
    }

    private void movePaddle(int player, int direction, double seconds) {
        double half = PADDLE_LENGTH * effects.paddleMultiplier(player) / 2;
        double before = paddleY[player];
        paddleY[player] = Math.max(half, Math.min(HEIGHT - half,
                paddleY[player] + Integer.signum(direction) * PADDLE_SPEED * seconds));
        paddleVelocity[player] = (paddleY[player] - before) / seconds;
    }

    /**
     * Builds current paddle geometry, including size effects.
     * @return a fresh list containing the rear paddle and, in cooperative play, the forward paddle
     */
    List<Body> paddleBodies() {
        List<Body> paddles = new ArrayList<>();
        for (int player = 0; player < (cooperative ? 2 : 1); player++) {
            double length = PADDLE_LENGTH * effects.paddleMultiplier(player);
            paddles.add(new Body(paddleX(player), paddleY[player] - length / 2, PADDLE_THICKNESS, length));
        }
        return paddles;
    }

    private double paddleX(int player) {
        return player == 0 ? 30 : 80;
    }

    /**
     * Captures the current mechanical core geometry.
     * @return fresh rectangular bounds in playfield pixels
     */
    Body bossBody() {
        return new Body(WIDTH - 56.0, bossY - 50, 30, 100);
    }

    private void moveBoss(double seconds, long nanos) {
        if (phase == 1) return;
        bossY += bossDirection * (phase == 2 ? 70 : 105) * seconds;
        if (bossY < 70 || bossY > HEIGHT - 70) {
            bossY = Math.max(70, Math.min(HEIGHT - 70.0, bossY));
            bossDirection = -bossDirection;
        }
        updateAttack(nanos);
    }

    private void updateAttack(long nanos) {
        if (!Double.isNaN(warningY)) {
            warningNanos -= nanos;
            if (warningNanos <= 0) fireAttack();
        } else {
            scheduleAttack(nanos);
        }
    }

    private void fireAttack() {
        Body core = bossBody();
        double start = warningDirection < 0 ? core.x - 18 : core.x + core.width + 2;
        hazards.add(new Projectile(new Body(start, warningY - 6, 16, 12), warningDirection));
        warningY = Double.NaN;
    }

    private void scheduleAttack(long nanos) {
        attackNanos += nanos;
        long interval = phase == 2 ? 3_800_000_000L : 2_800_000_000L;
        if (attackNanos < interval) return;
        attackNanos = 0;
        int player = cooperative ? attackNumber++ % 2 : 0;
        warningY = paddleY[player];
        warningDirection = -1;
        warningNanos = phase == 2 ? 1_000_000_000L : 700_000_000L;
    }

    private void moveBall(double seconds) {
        double remaining = seconds;
        // A hard contact budget bounds degenerate simultaneous contacts; unused time is discarded.
        for (int contact = 0; contact < 12 && remaining > 1e-8; contact++) {
            BreakoutContact hit = nextContact(remaining);
            double duration = hit == null ? remaining : Math.min(remaining, hit.time);
            x += vx * duration;
            y += vy * duration;
            remaining -= duration;
            if (hit == null) break;
            if (hit.kind == 4) {
                loseLife();
                return;
            }
            double contactX = x - hit.nx * RADIUS;
            double contactY = y - hit.ny * RADIUS;
            org.comp2059.pong.ImpactHistory.Kind kind = impactKind(hit);
            boolean reflect = resolve(hit);
            impacts.addContact(contactX, contactY, kind);
            if (state != State.PLAYING) return;
            if (reflect) {
                double dot = vx * hit.nx + vy * hit.ny;
                vx -= 2 * dot * hit.nx;
                vy -= 2 * dot * hit.ny;
                x += hit.nx * .001;
                y += hit.ny * .001;
            }
            if (hit.kind == PADDLE) applyPaddleMotion(hit);
        }
    }

    private void applyPaddleMotion(BreakoutContact hit) {
        int player = hit.body.x == paddleX(0) ? 0 : 1;
        double adjustedX = org.comp2059.pong.PaddleDeflection.horizontal(vx / flightMultiplier,
                vy / flightMultiplier, paddleVelocity[player]) * flightMultiplier;
        double adjustedY = org.comp2059.pong.PaddleDeflection.vertical(vx / flightMultiplier,
                vy / flightMultiplier, paddleVelocity[player]) * flightMultiplier;
        if (adjustedX * hit.nx + adjustedY * hit.ny < -1e-8) return;
        vx = adjustedX; vy = adjustedY;
        double magnitude = Math.hypot(vx, vy);
        double limit = SPEED * flightMultiplier;
        if (magnitude > limit) { vx *= limit / magnitude; vy *= limit / magnitude; }
    }

    private BreakoutContact nextContact(double duration) {
        BreakoutContact best = null;
        if (vx > 0) best = plane((WIDTH - RADIUS - x) / vx, -1, 0, duration, 0);
        if (vy < 0) best = BreakoutContact.earliest(best, plane((RADIUS - y) / vy, 0, 1, duration, 0));
        if (vy > 0) best = BreakoutContact.earliest(best,
                plane((HEIGHT - RADIUS - y) / vy, 0, -1, duration, 0));
        List<Body> paddles = paddleBodies();
        for (int player = 0; player < paddles.size(); player++) {
            if (vx < 0) best = check(best, paddles.get(player), duration, PADDLE);
        }
        for (Body brick : bricks) best = check(best, brick, duration, BRICK);
        best = check(best, bossBody(), duration, CORE);
        if (vx < 0) best = BreakoutContact.earliest(best,
                plane((-RADIUS - x) / vx, 1, 0, duration, 4));
        return best;
    }

    private BreakoutContact check(BreakoutContact best, Body body, double duration, int kind) {
        return BreakoutContact.earliest(best,
                new BreakoutContact.Sweep(x, y, vx, vy, RADIUS).against(body, duration, kind));
    }

    private static BreakoutContact plane(double time, double nx, double ny, double duration, int kind) {
        return time >= -1e-8 && time <= duration
                ? new BreakoutContact(Math.max(0, time), nx, ny, null, kind) : null;
    }

    private org.comp2059.pong.ImpactHistory.Kind impactKind(BreakoutContact hit) {
        if (hit.kind == PADDLE) return org.comp2059.pong.ImpactHistory.Kind.PADDLE;
        if (hit.kind == BRICK) return flightMultiplier < 1 ? org.comp2059.pong.ImpactHistory.Kind.SHIELD : org.comp2059.pong.ImpactHistory.Kind.BRICK;
        if (hit.kind == CORE) return phase == 3 ? org.comp2059.pong.ImpactHistory.Kind.CORE : org.comp2059.pong.ImpactHistory.Kind.SHIELD;
        return org.comp2059.pong.ImpactHistory.Kind.WALL;
    }

    private boolean resolve(BreakoutContact hit) {
        if (hit.kind == PADDLE) {
            return paddleContact(hit);
        } else if (hit.kind == BRICK) {
            return brickContact(hit.body);
        } else if (hit.kind == CORE && phase == 3) {
            int damage = flightMultiplier > 1 ? 2 : 1;
            bossHealth = Math.max(0, bossHealth - damage);
            if (bossHealth == 0) {
                finish(State.WON);
                restorePhaseLife();
            }
        }
        return true;
    }

    private boolean paddleContact(BreakoutContact hit) {
        int player = hit.body.x == paddleX(0) ? 0 : 1;
        chargeFlight(player);
        if (hit.nx <= .5 || vx >= 0) return true;
        double offset = (y - (hit.body.y + hit.body.height / 2)) / (hit.body.height / 2);
        double vertical = Math.max(-.85, Math.min(.85, offset * .85));
        if (Math.abs(vertical) < .15) vertical = Math.copySign(.15, vy);
        vy = vertical * SPEED * flightMultiplier;
        vx = Math.sqrt(SPEED * SPEED * flightMultiplier * flightMultiplier - vy * vy);
        x = hit.body.x + hit.body.width + RADIUS + .001;
        return false;
    }

    private boolean brickContact(Body brick) {
        if (flightMultiplier < 1) {
            clearFlight();
            return true;
        }
        bricks.remove(brick);
        score += 10;
        releasePickup(brick);
        if (bricks.isEmpty()) {
            restorePhaseLife();
            phase++;
            formation();
            beginServe();
            return false;
        }
        if (penetrations > 0) {
            penetrations--;
            if (penetrations > 0) return false;
            clearFlight();
        }
        return true;
    }

    private void restorePhaseLife() {
        lives = Math.min(MAX_LIVES, lives + 1);
    }

    private void chargeFlight(int player) {
        double charge = effects.takeShotMultiplier(player);
        if (charge != 1) {
            flightMultiplier = charge;
            flightNanos = PowerUpEffects.DURATION_NANOS;
            penetrations = charge > 1 ? 2 : 0;
        }
        double current = Math.hypot(vx, vy);
        vx = vx / current * SPEED * flightMultiplier;
        vy = vy / current * SPEED * flightMultiplier;
    }

    private void expireFlight(long nanos) {
        if (flightNanos == 0) return;
        flightNanos = Math.max(0, flightNanos - nanos);
        if (flightNanos == 0) clearFlight();
    }

    private void clearFlight() {
        vx /= flightMultiplier;
        vy /= flightMultiplier;
        flightMultiplier = 1;
        flightNanos = 0;
        penetrations = 0;
    }

    private void releasePickup(Body brick) {
        destroyed++;
        if (itemsEnabled && destroyed % 3 == 0) {
            Type type = Type.values()[(destroyed / 3 - 1) % Type.values().length];
            pickups.add(new Pickup(new Body(brick.x, brick.y + brick.height / 2 - 12, 24, 24), type));
        }
    }

    private void releaseCorePickup(long nanos) {
        if (!itemsEnabled || phase != 3) return;
        coreItemNanos += nanos;
        if (coreItemNanos >= PowerUpEffects.DURATION_NANOS) {
            coreItemNanos = 0;
            Type type = Type.values()[nextCoreItem % Type.values().length];
            nextCoreItem++;
            Body core = bossBody();
            pickups.add(new Pickup(new Body(core.x - 26, bossY - 12, 24, 24), type));
        }
    }

    private void movePickups(double seconds) {
        List<Body> paddles = paddleBodies();
        for (int i = pickups.size() - 1; i >= 0; i--) {
            Pickup pickup = pickups.get(i);
            Body moved = drifting(pickup.body, pickup.direction * 95 * seconds);
            boolean caught = false;
            for (int player = 0; player < paddles.size(); player++) {
                if (crosses(pickup.body, moved, paddles.get(player))) {
                    effects.activate(player, pickup.type); pickupSequence++;
                    movePaddle(player, 0, 0);
                    caught = true;
                    break;
                }
            }
            if (caught || outside(moved)) pickups.remove(i);
            else pickups.set(i, new Pickup(moved, pickup.type, pickup.direction));
        }
    }

    private void moveHazards(double seconds) {
        for (int i = hazards.size() - 1; i >= 0; i--) {
            Projectile hazard = hazards.get(i);
            Body old = hazard.body;
            Body moved = drifting(old, hazard.direction * (phase == 2 ? 160 : 200) * seconds);
            for (Body paddle : paddleBodies()) {
                if (crosses(old, moved, paddle)) {
                    loseLife();
                    return;
                }
            }
            if (outside(moved)) hazards.remove(i);
            else hazards.set(i, new Projectile(moved, hazard.direction));
        }
    }

    private static Body drifting(Body old, double distance) {
        return new Body(old.x + distance, old.y, old.width, old.height);
    }

    private static boolean outside(Body body) {
        return body.x + body.width < 0 || body.x > WIDTH;
    }

    private static boolean crosses(Body old, Body moved, Body paddle) {
        return moved.y + moved.height > paddle.y && moved.y < paddle.y + paddle.height
                && Math.max(old.x + old.width, moved.x + moved.width) > paddle.x
                && Math.min(old.x, moved.x) <= paddle.x + paddle.width;
    }

    private void formation() {
        bricks.clear();
        if (phase == 3) return;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 8; col++) {
                if (phase == 2 && row == 1 && (col == 3 || col == 4)) continue;
                bricks.add(new Body(WIDTH - 112.0 - row * 30, 36.5 + col * 44, 20, 38));
            }
        }
    }

    private void loseLife() {
        lives--;
        if (lives == 0) finish(State.LOST);
        else beginServe();
    }

    private void beginServe() {
        clearTransient();
        state = State.SERVING;
        serveNanos = WAIT;
        resetBall();
    }

    private void resetBall() {
        x = paddleX(0) + PADDLE_THICKNESS + RADIUS + 12;
        y = paddleY[0];
        vy = SPEED * .45;
        vx = Math.sqrt(SPEED * SPEED - vy * vy);
    }

    private void clearTransient() {
        impacts.clear();
        effects.clear();
        hazards.clear();
        pickups.clear();
        warningY = Double.NaN;
        warningNanos = 0;
        attackNanos = 0;
        coreItemNanos = 0;
        flightMultiplier = 1;
        flightNanos = 0;
        penetrations = 0;
        movePaddle(0, 0, 0);
        movePaddle(1, 0, 0);
    }

    private void finish(State terminal) {
        if ((terminal == State.WON || terminal == State.LOST) && result == null) {
            result = new BreakoutResult(cooperative, itemsEnabled, terminal == State.WON, score, lives, phase, activeNanos);
        }
        clearTransient();
        state = terminal;
        vx = 0;
        vy = 0;
    }

    /** Freezes gameplay, effects, attacks and countdowns; repeated calls are harmless. */
    public void pause() {
        if (state == State.PLAYING || state == State.SERVING) {
            beforePause = state;
            state = State.PAUSED;
        }
    }

    /** Resumes an explicitly paused state without advancing its clock. */
    public void resume() { if (state == State.PAUSED) state = beforePause; }

    /** Captures immutable geometry and progress for rendering or future result consumers.
     * @return a value independent of subsequent model changes
     */
    public BreakoutSnapshot snapshot() { return new BreakoutSnapshot(this); }

    /** Clears temporary activity and permanently freezes this session; idempotent. */
    @Override
    public void close() { finish(State.CLOSED); }
}
