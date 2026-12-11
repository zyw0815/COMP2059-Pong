package org.comp2059.pong;

/** Shared, bounded vertical carry from a moving paddle after geometric reflection. */
public final class PaddleDeflection {
    private static final double CARRY = .25;
    private static final double MAX_VERTICAL_SHARE = Math.sin(Math.toRadians(65));

    private PaddleDeflection() { }

    /**
     * Adds one quarter of actual paddle movement to the outgoing vertical component.
     * All three velocities must use the same time unit and be unscaled by temporary effects.
     * A stationary paddle or a purely vertical geometric rebound is unchanged. Moving
     * rebounds are limited to 65 degrees from horizontal; the caller retains collision
     * separation and its existing total-speed limit.
     * @param horizontal geometrically reflected horizontal velocity
     * @param vertical geometrically reflected vertical velocity
     * @param paddleVelocity actual vertical paddle velocity, positive downwards
     * @return adjusted vertical velocity, possibly with a different sign
     * @throws IllegalArgumentException if any velocity is not finite
     */
    public static double vertical(double horizontal, double vertical, double paddleVelocity) {
        if (!Double.isFinite(horizontal) || !Double.isFinite(vertical) || !Double.isFinite(paddleVelocity))
            throw new IllegalArgumentException("Paddle response requires finite velocities");
        if (paddleVelocity == 0 || horizontal == 0) return vertical;
        double carried = vertical + CARRY * paddleVelocity;
        double limit = Math.hypot(horizontal, carried) * MAX_VERTICAL_SHARE;
        return Math.max(-limit, Math.min(limit, carried));
    }

    /**
     * Redirects excess vertical motion horizontally instead of discarding its magnitude.
     * Uses the same input units and carry as {@link #vertical(double, double, double)}.
     * @param horizontal geometrically reflected horizontal velocity
     * @param vertical geometrically reflected vertical velocity
     * @param paddleVelocity actual vertical paddle velocity
     * @return horizontal component with its original sign and the carried magnitude retained
     * @throws IllegalArgumentException if any velocity is not finite
     */
    public static double horizontal(double horizontal, double vertical, double paddleVelocity) {
        double adjusted = vertical(horizontal, vertical, paddleVelocity);
        double carried = vertical + CARRY * paddleVelocity;
        if (paddleVelocity == 0 || horizontal == 0 || adjusted == carried) return horizontal;
        double magnitude = Math.hypot(horizontal, carried);
        double share = adjusted / magnitude;
        return Math.copySign(magnitude * Math.sqrt(Math.max(0, 1 - share * share)), horizontal);
    }
}
