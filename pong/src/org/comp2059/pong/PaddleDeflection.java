package org.comp2059.pong;

/** Shared, bounded vertical carry from a moving paddle after geometric reflection. */
public final class PaddleDeflection {
    private static final double CARRY = .25;
    private static final double MAX_SLOPE = Math.tan(Math.toRadians(65));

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
        double limit = Math.abs(horizontal) * MAX_SLOPE;
        return Math.max(-limit, Math.min(limit, vertical + CARRY * paddleVelocity));
    }
}
