package org.comp2059.pong.control;

import java.util.function.LongSupplier;
import org.comp2059.pong.GameSession;

/**
 * Drives one session from a UI pulse using a monotonic nanosecond clock.
 * All methods belong to the same caller thread. The view receives only
 * immutable snapshots; this controller owns input and scheduling state.
 */
public final class PongSessionController implements AutoCloseable {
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
    private long nextInputRepeat;

    /**
     * Creates a reset session driven by {@link System#nanoTime()}.
     * @param width drawing area width in pixels
     * @param height drawing area height in pixels
     */
    public PongSessionController(int width, int height) {
        this(width, height, System::nanoTime);
    }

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
            nextBallTick = clock.getAsLong() + millis(GameSession.TICK_MILLIS);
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
     * Delivers a new logical press. Repeated OS press events do not add moves
     * or postpone the repeat deadline. A second held control shares that deadline.
     * @param control the player's logical direction
     * @return whether the session accepted a fresh press
     */
    public boolean press(GameSession.Control control) {
        if (!running || closed) {
            return false;
        }
        boolean alreadyRepeating = session.hasHeldControls();
        if (!session.press(control)) {
            return false;
        }
        if (!alreadyRepeating) {
            nextInputRepeat = clock.getAsLong() + millis(GameSession.INPUT_INITIAL_DELAY_MILLIS);
        }
        return true;
    }

    /**
     * Releases only the matching logical control.
     * @param control the released direction
     */
    public void release(GameSession.Control control) {
        session.release(control);
    }

    /** Clears all held controls when the owning window loses focus. */
    public void clearHeldControls() {
        session.clearHeldControls();
    }

    /**
     * Advances due model work. Input repeats remain independent of the serve
     * delay. Ball steps retain their 10 ms interval between UI pulses. A long
     * UI stall is coalesced after five steps to avoid an unbounded catch-up loop.
     * After a point, the full serve delay starts at this observed pulse.
     */
    public void pulse() {
        if (!running || closed) {
            return;
        }
        long now = clock.getAsLong();
        if (session.hasHeldControls() && now - nextInputRepeat >= 0) {
            session.repeatHeldControls();
            nextInputRepeat = now + millis(GameSession.INPUT_REPEAT_MILLIS);
        }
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

    /**
     * Captures the session state for rendering without exposing mutable model data.
     * @return immutable drawing state belonging to this session
     */
    public GameSession.Snapshot snapshot() {
        return session.snapshot();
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
