package org.comp2059.pong.breakout;

import java.util.EnumSet;
import java.util.Objects;

/** Adapts held input and monotonic frame timestamps to one owned, disposable Breakout session. */
public final class BreakoutController implements AutoCloseable {
    /** Independent logical actions; opposing directions on one paddle cancel. */
    public enum Input {
        /** Rear paddle up; Q by default. */ REAR_UP,
        /** Rear paddle down; A by default. */ REAR_DOWN,
        /** Front paddle up; Up arrow by default. */ FRONT_UP,
        /** Front paddle down; Down arrow by default. */ FRONT_DOWN
    }

    private final BreakoutSession game;
    private final EnumSet<Input> held = EnumSet.noneOf(Input.class);
    private long previous = Long.MIN_VALUE;
    private boolean closed;

    /** Takes sole lifecycle ownership of a newly created session.
     * @param game non-null session, accessed only by this controller's owning thread
     */
    public BreakoutController(BreakoutSession game) { this.game = Objects.requireNonNull(game, "game"); }

    /** Changes one logical key without applying an immediate movement step.
     * @param input non-null logical action
     * @param pressed true for press, false for release
     */
    public void input(Input input, boolean pressed) {
        Objects.requireNonNull(input, "input");
        if (closed) return;
        if (pressed && game.state != BreakoutSession.State.PLAYING) return;
        if (pressed) held.add(input);
        else held.remove(input);
    }

    /** Consumes a monotonic timestamp. Long stalls recover by at most 50 ms; backwards time is ignored.
     * @param nowNanos monotonic timestamp from the owning frame clock
     */
    public void pulse(long nowNanos) {
        if (closed) return;
        if (previous != Long.MIN_VALUE && nowNanos >= previous) {
            long delta = nowNanos - previous;
            game.advance(delta < 0 ? 50_000_000L : delta,
                    direction(Input.REAR_UP, Input.REAR_DOWN), direction(Input.FRONT_UP, Input.FRONT_DOWN));
            if (game.state != BreakoutSession.State.PLAYING) held.clear();
        }
        if (previous == Long.MIN_VALUE || nowNanos >= previous) previous = nowNanos;
    }

    private int direction(Input left, Input right) { return (held.contains(right) ? 1 : 0) - (held.contains(left) ? 1 : 0); }

    /** Releases every key and invalidates the frame anchor, preventing stale-key or pause catch-up. */
    public void releaseInput() { held.clear(); previous = Long.MIN_VALUE; }

    /** Pauses on Escape or focus loss and clears held keys. */
    public void pause() { releaseInput(); game.pause(); }

    /** Resumes explicitly; users must press movement keys again. */
    public void resume() { releaseInput(); game.resume(); }

    /** Captures the current session without exposing mutable model state.
     * @return immutable presentation data
     */
    public BreakoutSnapshot snapshot() { return game.snapshot(); }

    /** Releases input and disposes the owned session exactly once. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            releaseInput();
            game.close();
        }
    }
}
