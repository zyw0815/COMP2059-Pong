package org.comp2059.pong.breakout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.comp2059.pong.PowerUpEffects;
import org.comp2059.pong.ImpactHistory;
import org.comp2059.pong.PowerUpEffects.Type;

/** Immutable presentation of one Breakout session; coordinates and lengths are pixels. */
public final class BreakoutSnapshot {
    /** Current lifecycle state. */
    public final BreakoutSession.State state;
    /** One-based Boss phase. */
    public final int phase;
    /** Shared remaining lives. */
    public final int lives;
    /** Ten points per destroyed shield brick. */
    public final int score;
    /** Remaining core health; shield contacts do not reduce this. */
    public final int bossHealth;
    /** True for cooperating rear and forward paddles, both on the left, sharing lives and progress. */
    public final boolean cooperative;
    /** Whether this encounter permits power-up drops. */
    public final boolean itemsEnabled;
    /** Ball bounds. */
    public final Body ball;
    /** Leftmost player-one paddle, followed by the forward player-two paddle in cooperative games. */
    public final List<Body> paddles;
    /** Undestroyed shield bricks. */
    public final List<Body> bricks;
    /** Directed Boss projectiles. */
    public final List<Projectile> hazards;
    /** Collectible power-ups travelling toward one paddle. */
    public final List<Pickup> pickups;
    /** Mechanical core bounds. */
    public final Body boss;
    /** Vertical position of a pending horizontal attack, or NaN when no warning is active. */
    public final double warningY;
    /** Direction of a pending attack: negative toward left, positive toward right. */
    public final int warningDirection;
    /** Seconds remaining before the ball is served. */
    public final double serveSeconds;
    /** Seconds remaining on an active fast or slow flight. */
    public final double flightSeconds;
    /** Flight speed relative to the normal ball; one means no flight effect. */
    public final double flightMultiplier;
    /** Collector-owned size effects and unused shot charges. */
    public final PowerUpEffects.Snapshot effects;
    /** Completed outcome, retained after disposal; null until natural victory or life exhaustion. */
    public final BreakoutResult result;
    /** Resolved surface contacts retained for presentation only. */
    public final List<ImpactHistory.Impact> impacts;
    /** Elapsed active-play nanoseconds, excluding pause and serve waits. */
    public final long activeNanos;
    /** Monotonic count of collected items in this encounter; life loss does not reset it. */
    public final long pickupSequence;

    /**
     * Copies the current encounter into immutable presentation data.
     * @param game owning encounter, read on its simulation thread
     */
    BreakoutSnapshot(BreakoutSession game) {
        state = game.state;
        phase = game.phase;
        lives = game.lives;
        score = game.score;
        bossHealth = game.bossHealth;
        cooperative = game.cooperative;
        itemsEnabled = game.itemsEnabled;
        double diameter = BreakoutSession.RADIUS * 2;
        ball = new Body(game.x - BreakoutSession.RADIUS, game.y - BreakoutSession.RADIUS, diameter, diameter);
        paddles = immutable(game.paddleBodies());
        bricks = immutable(game.bricks);
        hazards = Collections.unmodifiableList(new ArrayList<>(game.hazards));
        pickups = Collections.unmodifiableList(new ArrayList<>(game.pickups));
        boss = game.bossBody();
        warningY = game.warningY;
        warningDirection = game.warningDirection;
        serveSeconds = game.serveNanos / 1_000_000_000.0;
        flightSeconds = game.flightNanos / 1_000_000_000.0;
        flightMultiplier = game.flightMultiplier;
        effects = game.effects.snapshot();
        result = game.result;
        impacts = game.impacts.snapshot();
        activeNanos = game.activeNanos;
        pickupSequence = game.pickupSequence;
    }

    private static List<Body> immutable(List<Body> values) {
        return Collections.unmodifiableList(new ArrayList<>(values));
    }

    /** Immutable rectangular bounds, also used for circular objects' bounding boxes. */
    public static final class Body {
        /** Left edge. */ public final double x;
        /** Top edge. */ public final double y;
        /** Width. */ public final double width;
        /** Height. */ public final double height;

        /**
         * Stores rectangular drawing bounds without modifying their coordinates.
         * @param x left edge in pixels
         * @param y top edge in pixels
         * @param width horizontal extent in pixels
         * @param height vertical extent in pixels
         */
        Body(double x, double y, double width, double height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    /** Immutable pickup bounds and a non-colour-only type for rendering. */
    public static final class Pickup {
        /** Pickup geometry. */ public final Body body;
        /** Effect charged on collection. */ public final Type type;
        /** Horizontal travel direction, either -1 or 1. */ public final int direction;

        /**
         * Creates a pickup travelling left toward the paddles.
         * @param body pickup bounds in pixels
         * @param type effect to activate on collection
         */
        Pickup(Body body, Type type) {
            this(body, type, -1);
        }

        /**
         * Captures a pickup's geometry, effect and direction.
         * @param body pickup bounds in pixels
         * @param type effect to activate on collection
         * @param direction -1 for left or 1 for right
         */
        Pickup(Body body, Type type, int direction) {
            this.body = body;
            this.type = type;
            this.direction = direction;
        }
    }

    /** Immutable projectile geometry and its horizontal travel direction. */
    public static final class Projectile {
        /** Projectile bounds. */ public final Body body;
        /** Horizontal travel direction, either -1 or 1. */ public final int direction;

        /**
         * Captures a directed Boss projectile.
         * @param body projectile bounds in pixels
         * @param direction -1 for left or 1 for right
         */
        Projectile(Body body, int direction) {
            this.body = body;
            this.direction = direction;
        }
    }
}
