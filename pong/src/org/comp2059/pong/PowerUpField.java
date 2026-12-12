package org.comp2059.pong;

import java.util.Objects;
import java.util.Random;
import org.comp2059.pong.PowerUpEffects.Type;

/** Advances at most one compact pickup from the center line during active ball ticks. */
public final class PowerUpField {
    /** Half-width/height of a pickup's visible and collectible bounds, in pixels. */
    public static final int RADIUS = 12;
    /** Horizontal pickup travel speed, in playfield pixels per second. */
    public static final int PIXELS_PER_SECOND = 120;
    private final Random random;
    private long untilSpawn;
    private Type type;
    private double x;
    private double y;
    private int side;
    private long collections;

    /**
     * Creates an empty field and schedules its first spawn delay.
     * @param random source of spawn delays, effect types and destination sides
     * @throws NullPointerException if random is null
     */
    PowerUpField(Random random) {
        this.random = Objects.requireNonNull(random, "random");
        clear();
    }

    /**
     * Advances one active ball tick, spawning or moving the sole pickup.
     * A paddle crossing activates its effect and increments the collection count;
     * a pickup that leaves the field is discarded.
     * @param bounds owning playfield bounds
     * @param left left collecting paddle
     * @param right right collecting paddle
     * @param effects effect state to update on collection
     */
    void advanceTick(PlayfieldBounds bounds, Paddle left, Paddle right, PowerUpEffects effects) {
        long elapsed = GameSession.TICK_MILLIS * 1_000_000L;
        untilSpawn = Math.max(0, untilSpawn - elapsed);
        if (bounds.right - bounds.left <= 2 * RADIUS || bounds.bottom - bounds.top <= 2 * RADIUS) return;
        if (type == null) {
            if (untilSpawn == 0) spawn(bounds);
            return;
        }
        double before = x;
        x += (side == 0 ? -1 : 1) * elapsed / 1_000_000_000.0 * PIXELS_PER_SECOND;
        Paddle paddle = side == 0 ? left : right;
        if (Math.min(before, x) - RADIUS <= paddle.getMaxX()
                && Math.max(before, x) + RADIUS >= paddle.getMinX()
                && y + RADIUS >= paddle.getMinY() && y - RADIUS <= paddle.getMaxY()) {
            effects.activate(side, type); collections++;
            type = null;
        } else if (x + RADIUS < bounds.left || x - RADIUS > bounds.right) {
            type = null;
        }
    }

    private void spawn(PlayfieldBounds bounds) {
        type = Type.values()[random.nextInt(Type.values().length)];
        side = random.nextBoolean() ? 1 : 0;
        x = bounds.left + (bounds.right - (double) bounds.left) / 2;
        y = (double) bounds.top + RADIUS + random.nextInt(bounds.bottom - bounds.top - 2 * RADIUS + 1);
        untilSpawn = nextDelay();
    }

    /** Removes the current pickup and schedules a new delay, retaining the collection count. */
    void clear() {
        type = null;
        untilSpawn = nextDelay();
    }

    private long nextDelay() { return 5_000_000_000L + random.nextInt(3001) * 1_000_000L; }

    /**
     * Returns collections since the last explicit collection reset.
     * @return the number of pickups caught by either paddle
     */
    long collections() { return collections; }
    /** Resets the collection sequence for a new game without changing the live pickup. */
    void resetCollections() { collections = 0; }

    /**
     * Captures the currently visible pickup.
     * @return independent immutable drawing data, or null when the field is empty
     */
    Item snapshot() { return type == null ? null : new Item(type, x, y); }

    /** Immutable drawing data for a live pickup; never exposes the field's random or timer state. */
    public static final class Item {
        private final Type type;
        private final double x;
        private final double y;
        private Item(Type type, double x, double y) {
            this.type = type;
            this.x = x;
            this.y = y;
        }

        /** Returns the pickup effect.
         * @return one of the four confirmed types
         */
        public Type getType() { return type; }
        /** Returns its horizontal center.
         * @return drawing coordinate in pixels
         */
        public double getX() { return x; }
        /** Returns its vertical center.
         * @return drawing coordinate in pixels
         */
        public double getY() { return y; }
    }
}
