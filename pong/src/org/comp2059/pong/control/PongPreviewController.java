package org.comp2059.pong.control;

import java.util.function.LongSupplier;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.GameSession.PaddleState;
import org.comp2059.pong.GameSession.Snapshot;
import org.comp2059.pong.PongOptions;

/**
 * Alternates isolated real classic and item games every twenty visible seconds.
 * Hidden games are paused, never share playable state or persist results, and
 * resume their own pickups/effects. All operations use the caller's thread.
 */
public final class PongPreviewController implements AutoCloseable {
    private static final long VARIANT_NANOS = 20_000_000_000L;
    private final PongSessionController plain;
    private final PongSessionController powered;
    private final LongSupplier clock;
    private final int centreY;
    private PongSessionController game;
    private int active;
    private long nextVariant;
    private int lastBallX;
    private int horizontalDirection;
    private int leftDirection;
    private int rightDirection;
    private boolean started;
    private boolean closed;
    private boolean visible = true;

    /**
     * Creates two stopped demonstrations with independent models and a monotonic clock.
     * @param width classic model playfield width in pixels
     * @param height classic model playfield height in pixels
     */
    public PongPreviewController(int width, int height) {
        this(width, height, System::nanoTime);
    }

    /**
     * Creates independent plain and powered demonstrations with no opening wait.
     * @param width classic playfield width in pixels
     * @param height classic playfield height in pixels
     * @param clock monotonic time source in nanoseconds
     */
    PongPreviewController(int width, int height, LongSupplier clock) {
        this.clock = clock;
        plain = new PongSessionController(width, height, clock, 0);
        powered = new PongSessionController(width, height, clock, 0,
                new PongOptions(PongOptions.Mode.LOCAL, PongOptions.Difficulty.EASY, true));
        game = plain;
        centreY = height / 2;
        resetSteering();
    }

    /**
     * Starts the demonstration once; repeated calls preserve its current state and switch deadline.
     * @throws IllegalStateException if this demonstration has been closed
     */
    public void start() {
        if (closed) throw new IllegalStateException("The preview is closed");
        if (started) return;
        started = true;
        nextVariant = clock.getAsLong() + VARIANT_NANOS;
        game.start();
    }

    /** Advances the visible real game and rotates variants at twenty-second boundaries. */
    public void pulse() {
        if (closed || !started || !visible) return;
        rotate(clock.getAsLong());
        if (!game.isRunning()) {
            if (game.snapshot().getGameWinner() != 0) {
                game.reset();
                game.start();
            } else {
                return;
            }
            resetSteering();
        }
        game.pulse();
        Snapshot state = game.snapshot();
        int delta = state.getBallX() - lastBallX;
        if (game.isWaitingForServe()) horizontalDirection = 0;
        else if (delta != 0) horizontalDirection = Integer.signum(delta);
        lastBallX = state.getBallX();
        leftDirection = steer(state.getLeftPaddle(), target(state, 0),
                leftDirection, Control.LEFT_UP, Control.LEFT_DOWN);
        rightDirection = steer(state.getRightPaddle(), target(state, 1),
                rightDirection, Control.RIGHT_UP, Control.RIGHT_DOWN);
    }

    private void rotate(long now) {
        if (now < nextVariant) return;
        long intervals = (now - nextVariant) / VARIANT_NANOS + 1;
        nextVariant += intervals * VARIANT_NANOS;
        if (intervals % 2 == 0) return;
        game.pause();
        active = 1 - active;
        game = active == 0 ? plain : powered;
        game.resume();
        game.start();
        resetSteering();
    }

    /**
     * Selects an isolated home-page variant and restarts its visible switch deadline.
     * @param poweredVariant whether to display the power-up game
     */
    public void selectVariant(boolean poweredVariant) {
        if (closed) throw new IllegalStateException("The preview is closed");
        int selection = poweredVariant ? 1 : 0;
        nextVariant = clock.getAsLong() + VARIANT_NANOS;
        if (selection == active) return;
        game.pause(); active = selection; game = active == 0 ? plain : powered;
        if (started && visible) { game.resume(); game.start(); }
        resetSteering();
    }

    /**
     * Freezes the demonstration while an encounter illustration occupies the home court.
     * @param visible whether a Classic variant is visible again
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
        if (closed || !started) return;
        if (visible) {
            nextVariant = clock.getAsLong() + VARIANT_NANOS;
            game.resume(); game.start();
        } else game.pause();
    }

    private int target(Snapshot state, int side) {
        boolean incoming = side == 0 ? horizontalDirection < 0 : horizontalDirection > 0;
        double ballTarget = incoming ? state.getBallY() : centreY;
        return (int) Math.round(ballTarget);
    }

    private int steer(PaddleState paddle, int target, int previous, Control up, Control down) {
        int error = target - (paddle.getY() + paddle.getHeight() / 2);
        int direction = Math.abs(error) <= 4 ? 0 : Integer.signum(error);
        if (direction != previous) {
            if (previous != 0) game.release(previous < 0 ? up : down);
            if (direction != 0) game.press(direction < 0 ? up : down);
        }
        return direction;
    }

    private void resetSteering() {
        leftDirection = 0;
        rightDirection = 0;
        horizontalDirection = 0;
        lastBallX = game.snapshot().getBallX();
    }

    /**
     * Returns immutable drawing data, including the current variant and its real pickup/effect state.
     * @return a snapshot of the visible demonstration alone
     */
    public Snapshot snapshot() { return game.snapshot(); }

    /**
     * Reports whether the visible demonstration can advance.
     * @return true only while visible, started and not closed
     */
    public boolean isRunning() { return !closed && visible && game.isRunning(); }

    /** Stops both demonstrations and clears all held input and effects; safe to call repeatedly. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            plain.close();
            powered.close();
        }
    }
}
