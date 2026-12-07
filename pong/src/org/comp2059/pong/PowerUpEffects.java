package org.comp2059.pong;

import java.util.Arrays;
import java.util.Objects;

/** Owns independent six-active-second size effects and one-hit charges for two paddles. */
public final class PowerUpEffects {
    /** Lifetime of a size effect or an unused shot charge, in active-play nanoseconds. */
    public static final long DURATION_NANOS = 6_000_000_000L;

    /** Four visually distinct pickups; speed types charge a paddle, never change a ball on pickup. */
    public enum Type {
        /** Temporarily lengthens the collecting paddle. */ GROW(1.25, true),
        /** Temporarily shortens the collecting paddle. */ SHRINK(.75, true),
        /** Accelerates the collecting paddle's next valid rebound. */ FAST(1.25, false),
        /** Slows the collecting paddle's next valid rebound. */ SLOW(.75, false);

        private final double multiplier;
        private final boolean paddle;

        Type(double multiplier, boolean paddle) {
            this.multiplier = multiplier;
            this.paddle = paddle;
        }

        /** Returns the confirmed size or one-shot speed multiplier.
         * @return 1.25 or 0.75
         */
        public double getMultiplier() { return multiplier; }

        /** Distinguishes size effects from next-hit charges.
         * @return true for the two paddle-size types
         */
        public boolean isPaddle() { return paddle; }
    }

    private final Type[] sizes = new Type[2];
    private final Type[] shots = new Type[2];
    private final long[] sizeTime = new long[2];
    private final long[] shotTime = new long[2];

    /** Creates an empty effect state on the owning game thread. */
    public PowerUpEffects() {
        // Channels start empty; the owning model supplies active-play time explicitly.
    }

    /**
     * Activates or replaces one category for the collecting player; same-type catches refresh time.
     * @param player zero for left, one for right
     * @param type non-null pickup type
     * @throws IndexOutOfBoundsException for another player index
     * @throws NullPointerException if type is null
     */
    public void activate(int player, Type type) {
        checkPlayer(player);
        Objects.requireNonNull(type, "type");
        if (type.isPaddle()) {
            sizes[player] = type;
            sizeTime[player] = DURATION_NANOS;
        } else {
            shots[player] = type;
            shotTime[player] = DURATION_NANOS;
        }
    }

    /**
     * Consumes active-play time only. Pause and serve waits do not call this method.
     * @param elapsedNanos non-negative elapsed active time
     * @throws IllegalArgumentException for negative elapsed time
     */
    public void advance(long elapsedNanos) {
        if (elapsedNanos < 0) throw new IllegalArgumentException("Active time cannot be negative");
        for (int side = 0; side < 2; side++) {
            sizeTime[side] = Math.max(0, sizeTime[side] - elapsedNanos);
            shotTime[side] = Math.max(0, shotTime[side] - elapsedNanos);
            if (sizeTime[side] == 0) sizes[side] = null;
            if (shotTime[side] == 0) shots[side] = null;
        }
    }

    /**
     * Reads the multiplier relative to original paddle length, without compounding catches.
     * @param player zero for left, one for right
     * @return active multiplier, or one
     * @throws IndexOutOfBoundsException for another player index
     */
    public double paddleMultiplier(int player) {
        checkPlayer(player);
        return sizes[player] == null ? 1 : sizes[player].getMultiplier();
    }

    /**
     * Consumes a speed charge exactly once, when its owner's paddle actually rebounds the ball.
     * @param player zero for left, one for right
     * @return shot multiplier, or one if no unexpired charge exists
     * @throws IndexOutOfBoundsException for another player index
     */
    public double takeShotMultiplier(int player) {
        checkPlayer(player);
        double scale = shots[player] == null ? 1 : shots[player].getMultiplier();
        shots[player] = null;
        shotTime[player] = 0;
        return scale;
    }

    /** Removes all sizes and charges on a point, New Game or disposal; idempotent. */
    public void clear() {
        Arrays.fill(sizes, null);
        Arrays.fill(shots, null);
        Arrays.fill(sizeTime, 0);
        Arrays.fill(shotTime, 0);
    }

    /** Returns immutable presentation data independent of future catches and expiry.
     * @return captured effect types and remaining active time
     */
    public Snapshot snapshot() { return new Snapshot(this); }

    private static void checkPlayer(int player) {
        if (player < 0 || player > 1) throw new IndexOutOfBoundsException("Player must be zero or one");
    }

    /** Immutable effect channels; remaining times are measured in active-play nanoseconds. */
    public static final class Snapshot {
        private final Type[] sizes;
        private final Type[] shots;
        private final long[] sizeTime;
        private final long[] shotTime;

        private Snapshot(PowerUpEffects effects) {
            sizes = effects.sizes.clone();
            shots = effects.shots.clone();
            sizeTime = effects.sizeTime.clone();
            shotTime = effects.shotTime.clone();
        }

        /** Returns an active paddle-size effect.
         * @param player zero for left, one for right
         * @return size type, or null
         */
        public Type getSizeType(int player) { checkPlayer(player); return sizes[player]; }

        /** Returns an unused next-hit charge.
         * @param player zero for left, one for right
         * @return shot type, or null
         */
        public Type getShotType(int player) { checkPlayer(player); return shots[player]; }

        /** Returns remaining size-effect time.
         * @param player zero for left, one for right
         * @return remaining active nanoseconds, or zero
         */
        public long getSizeRemainingNanos(int player) { checkPlayer(player); return sizeTime[player]; }

        /** Returns remaining next-hit charge time.
         * @param player zero for left, one for right
         * @return remaining active nanoseconds, or zero
         */
        public long getShotRemainingNanos(int player) { checkPlayer(player); return shotTime[player]; }
    }
}
