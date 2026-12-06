package org.comp2059.pong.control;

import java.util.function.LongSupplier;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.ScoreObserver;

/**
 * Drives one session from a UI pulse using a monotonic nanosecond clock.
 * All methods belong to the same caller thread. The view receives only
 * immutable snapshots; this controller owns input and scheduling state.
 */
public final class PongSessionController implements PaddleInput, AutoCloseable {
    private static final int MAX_CATCH_UP_TICKS = 5;
    private static final long NANOS_PER_MILLI = 1_000_000L;
    private final GameSession session = new GameSession();
    private final LongSupplier clock;
    private final int width;
    private final int height;
    private boolean running;
    private boolean closed;
    private boolean waitingForServe;
    private long nextBallTick;
    private long lastInputTime;

    PongSessionController(int width, int height, LongSupplier clock) {
        this.width = width;
        this.height = height;
        this.clock = clock;
        session.reset(width, height);
    }

    /**
     * Starts a reset session, clearing stale input before scheduling ticks.
     * @throws IllegalStateException if this controller has been closed
     */
    public void start() {
        requireOpen();
        if (!running) {
            session.start();
            running = true;
            waitingForServe = false;
            lastInputTime = clock.getAsLong();
            nextBallTick = lastInputTime + millis(GameSession.TICK_MILLIS);
        }
    }

    /**
     * Stops advancement, cancels a pending serve and resets scores and input.
     * @throws IllegalStateException if this controller has been closed
     */
    public void reset() {
        requireOpen();
        running = false;
        waitingForServe = false;
        session.reset(width, height);
    }

    /**
     * Records a new held direction without an immediate movement step or repeat
     * delay. Accounts for elapsed movement before changing the held state.
     * Repeated OS press events do not add movement.
     * @param control the player's logical direction
     * @return whether the session accepted a fresh press
     */
    @Override
    public boolean press(GameSession.Control control) {
        if (!running || closed) {
            return false;
        }
        advanceInput(clock.getAsLong());
        return session.hold(control);
    }

    /**
     * Accounts for movement up to this event, then releases only its direction.
     * @param control the released direction
     */
    @Override
    public void release(GameSession.Control control) {
        if (running && !closed) {
            advanceInput(clock.getAsLong());
        }
        session.release(control);
    }

    /** Accounts for elapsed input, then clears held directions and fractional travel on focus loss. */
    @Override
    public void clearHeldControls() {
        if (running && !closed) {
            advanceInput(clock.getAsLong());
        }
        session.clearHeldControls();
    }

    /**
     * Advances due model work. Continuous input uses elapsed nanoseconds with
     * at most 50 ms of catch-up and remains active during the serve delay.
     * Ball steps retain their 10 ms interval between UI pulses. A long
     * UI stall is coalesced after five steps to avoid an unbounded catch-up loop.
     * After a point, the full serve delay starts at this observed pulse.
     */
    public void pulse() {
        if (!running || closed) {
            return;
        }
        long now = clock.getAsLong();
        advanceInput(now);
        int ticks = 0;
        while (now - nextBallTick >= 0 && ticks < MAX_CATCH_UP_TICKS) {
            waitingForServe = false;
            if (session.advanceTick()) {
                waitingForServe = true;
                nextBallTick = now + millis(GameSession.SERVE_DELAY_MILLIS);
                return;
            }
            nextBallTick += millis(GameSession.TICK_MILLIS);
            ticks++;
        }
        if (now - nextBallTick >= 0) {
            nextBallTick = now + millis(GameSession.TICK_MILLIS);
        }
    }

    private void advanceInput(long now) {
        long elapsed = Math.max(0, Math.min(now - lastInputTime,
                GameSession.MAX_PADDLE_ADVANCE_NANOS));
        lastInputTime = now;
        session.advanceHeldControls(elapsed);
    }

    /**
     * Captures the session state for rendering without exposing mutable model data.
     * @return immutable drawing state belonging to this session
     */
    public GameSession.Snapshot snapshot() {
        return session.snapshot();
    }

    /**
     * Subscribes to initial scores and completed point/reset changes on the owning thread.
     * Duplicate registration does not notify again; callbacks must not mutate gameplay state.
     * @param observer the non-null score consumer
     * @return whether the registration was new
     * @throws IllegalStateException if this controller is closed
     * @throws NullPointerException if observer is null
     */
    public boolean addScoreObserver(ScoreObserver observer) {
        requireOpen();
        return session.addScoreObserver(observer);
    }

    /**
     * Detaches a score consumer; safe after removal or closure.
     * @param observer the consumer to remove
     */
    public void removeScoreObserver(ScoreObserver observer) {
        session.removeScoreObserver(observer);
    }

    /**
     * Reports whether model advancement is enabled, including during a serve wait.
     * @return whether this controller currently advances the game
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Reports whether a point has deferred the replacement ball's next tick.
     * @return whether the replacement ball is waiting for its next serve
     */
    public boolean isWaitingForServe() {
        return waitingForServe;
    }

    /** Disables further advancement and releases input; safe to call repeatedly. */
    @Override
    public void close() {
        running = false;
        waitingForServe = false;
        closed = true;
        session.stop();
        session.clearScoreObservers();
    }

    private void requireOpen() {
        if (closed) {
            throw new IllegalStateException("This session controller is closed");
        }
    }

    private static long millis(int value) {
        return value * NANOS_PER_MILLI;
    }
}
