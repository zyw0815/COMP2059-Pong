package org.comp2059.pong.control;

import java.util.Objects;
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.GameSession;
import java.util.function.LongSupplier;

/** Owns successive game sessions on one UI thread and closes each before replacement. */
public final class PongGameFlow implements AutoCloseable {
    private final int width;
    private final int height;
    private final LongSupplier clock;
    private PongSessionController current;
    private boolean closed;

    /**
     * Creates a flow whose sessions use a monotonic clock.
     * @param width playfield width in pixels
     * @param height playfield height in pixels
     */
    public PongGameFlow(int width, int height) {
        this(width, height, System::nanoTime);
    }

    /**
     * Creates a session owner with an injectable monotonic clock.
     * @param width playfield width in pixels
     * @param height playfield height in pixels
     * @param clock time source in nanoseconds
     * @throws NullPointerException if clock is null
     */
    PongGameFlow(int width, int height, LongSupplier clock) {
        this.width = width;
        this.height = height;
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Closes any previous session and creates a stopped game with clean scores and input.
     * @return the newly owned session controller
     * @throws IllegalStateException if this flow has been closed
     */
    public PongSessionController openGame() {
        return openGame(PongOptions.DEFAULT);
    }

    /**
     * Replaces the previous session with a fresh match using an immutable setup.
     * @param options non-null setup captured before Play
     * @return newly owned stopped controller
     * @throws IllegalStateException if the flow is closed
     * @throws NullPointerException if options is null
     */
    public PongSessionController openGame(PongOptions options) {
        Objects.requireNonNull(options, "options");
        if (closed) {
            throw new IllegalStateException("This game flow is closed");
        }
        leaveGame();
        current = new PongSessionController(width, height, clock,
                GameSession.SERVE_DELAY_MILLIS, options);
        return current;
    }

    /** Cancels the current session's pending work and input; safe when no game is open. */
    public void leaveGame() {
        if (current != null) {
            current.close();
            current = null;
        }
    }

    /** Closes the current session and prevents another game from opening; idempotent. */
    @Override
    public void close() {
        leaveGame();
        closed = true;
    }
}
