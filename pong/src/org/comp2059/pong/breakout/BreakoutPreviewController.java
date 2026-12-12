package org.comp2059.pong.breakout;

import java.util.ArrayList;
import java.util.List;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;
import org.comp2059.pong.breakout.BreakoutSnapshot.Projectile;

/**
 * Owns one silent, isolated automatic encounter for the home page. It uses real
 * game rules, follows the ball and avoids warned/incoming projectiles, never
 * targets pickups and never writes results. Calls belong to the owning UI thread.
 */
public final class BreakoutPreviewController implements AutoCloseable {
    private final boolean cooperative;
    private final boolean coreOnly;
    private BreakoutSession game;
    private long previous = Long.MIN_VALUE;
    private double ballX;
    private boolean visible;
    private boolean closed;

    /** Creates a stopped demonstration with the actual shield or exposed-core layout.
     * @param cooperative whether both left-side paddles are shown
     * @param coreOnly whether to begin at the exposed-core phase, only in this isolated demo
     */
    public BreakoutPreviewController(boolean cooperative, boolean coreOnly) {
        this.cooperative = cooperative; this.coreOnly = coreOnly; replace();
    }
    private void replace() {
        if (game != null) game.close();
        game = new BreakoutSession(cooperative, true, coreOnly ? 3 : 1);
        for (int step = 0; step < 60; step++) game.advance(50_000_000L, 0, 0);
        ballX = game.snapshot().ball.x;
    }
    /** Pauses hidden sessions without catch-up; showing preserves the encounter.
     * @param visible whether this demonstration is the current home slide
     */
    public void setVisible(boolean visible) {
        if (closed || this.visible == visible) return;
        this.visible = visible; previous = Long.MIN_VALUE;
        if (visible) game.resume(); else game.pause();
    }
    /** Advances the visible game from a monotonic clock, with the model's 50 ms limit.
     * @param nowNanos current monotonic frame timestamp
     */
    public void pulse(long nowNanos) {
        if (closed || !visible) return;
        if (previous != Long.MIN_VALUE && nowNanos < previous) return;
        BreakoutSnapshot state = game.snapshot();
        if (state.state == BreakoutSession.State.WON || state.state == BreakoutSession.State.LOST) {
            replace(); previous = Long.MIN_VALUE; state = game.snapshot();
        }
        long elapsed = previous == Long.MIN_VALUE ? 0 : Math.min(50_000_000L, nowNanos - previous);
        boolean incoming = state.ball.x < ballX; ballX = state.ball.x;
        double ballTarget = incoming ? state.ball.y + state.ball.height / 2 : BreakoutSession.HEIGHT / 2.0;
        int rear = direction(state, state.paddles.get(0), ballTarget);
        int front = cooperative ? direction(state, state.paddles.get(1), ballTarget) : 0;
        game.advance(elapsed, rear, front); previous = nowNanos;
    }
    private static int direction(BreakoutSnapshot state, Body paddle, double ballTarget) {
        double error = target(state, paddle, ballTarget) - (paddle.y + paddle.height / 2);
        return Math.abs(error) < 4 ? 0 : (int) Math.signum(error);
    }
    /**
     * Chooses a paddle-centre target near the ball while avoiding attack lanes.
     * If no safe candidate exists, retains the clamped ball target; pickups do not
     * influence the choice.
     * @param state current isolated encounter snapshot
     * @param paddle paddle being steered
     * @param ballTarget desired ball-tracking centre Y in pixels
     * @return an in-bounds target centre Y in pixels
     */
    static double target(BreakoutSnapshot state, Body paddle, double ballTarget) {
        List<Double> threats = threats(state, paddle);
        double half = paddle.height / 2;
        double clearance = half + 18;
        List<Double> candidates = new ArrayList<>();
        candidates.add(ballTarget); candidates.add(paddle.y + half);
        candidates.add(half); candidates.add(BreakoutSession.HEIGHT - half);
        for (double line : threats) { candidates.add(line - clearance); candidates.add(line + clearance); }
        double best = clamp(ballTarget, half);
        double distance = Double.POSITIVE_INFINITY;
        for (double candidate : candidates) {
            double value = clamp(candidate, half);
            if (safe(value, threats, clearance) && Math.abs(value - ballTarget) < distance) {
                best = value; distance = Math.abs(value - ballTarget);
            }
        }
        return best;
    }
    private static List<Double> threats(BreakoutSnapshot state, Body paddle) {
        List<Double> lines = new ArrayList<>();
        if (state.warningDirection < 0 && !Double.isNaN(state.warningY)) lines.add(state.warningY);
        for (Projectile hazard : state.hazards) {
            if (hazard.direction < 0 && hazard.body.x + hazard.body.width >= paddle.x
                    && hazard.body.x <= paddle.x + paddle.width + 320) lines.add(hazard.body.y + hazard.body.height / 2);
        }
        return lines;
    }
    private static boolean safe(double value, List<Double> threats, double clearance) {
        for (double line : threats) if (Math.abs(value - line) < clearance - .001) return false;
        return true;
    }
    private static double clamp(double value, double half) { return Math.max(half, Math.min(BreakoutSession.HEIGHT - half, value)); }
    /** Captures real immutable rendering data, never a playable or persisted result.
     * @return current isolated encounter snapshot
     */
    public BreakoutSnapshot snapshot() { return game.snapshot(); }
    /** Disposes the owned encounter once; no background work survives this call. */
    @Override public void close() { if (!closed) { closed = true; visible = false; game.close(); } }
}
