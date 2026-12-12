package org.comp2059.pong.breakout;

/** Immutable natural completion, with no persistence or duplicate-save policy in this module. */
public final class BreakoutResult {
    /** True for the same-side rear/forward cooperative configuration. */ public final boolean cooperative;
    /** Whether drops were enabled for this encounter. */ public final boolean itemsEnabled;
    /** True when the exposed core was destroyed. */ public final boolean victory;
    /** Total shield-brick points. */ public final int score;
    /** Remaining shared lives at completion. */ public final int lives;
    /** Furthest reached one-based phase. */ public final int phase;
    /** Simulated active-play duration in nanoseconds, excluding countdowns and pause. */
    public final long activeNanos;

    /**
     * Captures the outcome before any phase-clear life recovery is applied.
     * @param cooperative whether both same-side paddles were enabled
     * @param itemsEnabled whether the encounter permitted power-up drops
     * @param victory true when the exposed core was destroyed; false for life exhaustion
     * @param score shield-brick points earned
     * @param lives shared lives remaining at completion
     * @param phase furthest one-based phase reached
     * @param activeNanos simulated active-play duration, excluding countdowns and pause
     */
    BreakoutResult(boolean cooperative, boolean itemsEnabled, boolean victory, int score, int lives, int phase, long activeNanos) {
        this.cooperative = cooperative;
        this.itemsEnabled = itemsEnabled;
        this.victory = victory;
        this.score = score;
        this.lives = lives;
        this.phase = phase;
        this.activeNanos = activeNanos;
    }
}
