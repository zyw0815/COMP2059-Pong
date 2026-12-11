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
