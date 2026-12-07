package org.comp2059.pong.control;

import java.util.function.LongSupplier;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.GameSession.PaddleState;
import org.comp2059.pong.GameSession.Snapshot;

/**
 * Owns a transient classic demonstration driven by automatic paddle controls.
 * It reuses the real session controller without accepting keyboard input, sharing
 * a playable session or persisting scores. All operations use the caller's thread.
 */
public final class PongPreviewController implements AutoCloseable {
    private final PongSessionController game;
    private final int centreY;
    private int lastBallX;
    private int horizontalDirection;
    private int leftDirection;
    private int rightDirection;
    private boolean closed;

    /**
     * Creates a stopped demonstration with its own model and monotonic clock.
     * @param width classic model playfield width in pixels
     * @param height classic model playfield height in pixels
     */
    public PongPreviewController(int width, int height) {
        this(width, height, System::nanoTime);
    }

    PongPreviewController(int width, int height, LongSupplier clock) {
        game = new PongSessionController(width, height, clock, 0);
        centreY = height / 2;
        lastBallX = game.snapshot().getBallX();
    }

    /**
     * Starts the demonstration once; repeated calls preserve its current state.
     * @throws IllegalStateException if this demonstration has been closed
     */
    public void start() {
        if (closed) throw new IllegalStateException("The preview is closed");
        game.start();
    }

    /** Advances the real model under its existing input, tick and catch-up limits. */
    public void pulse() {
        if (closed) return;
        if (!game.isRunning()) {
            if (game.snapshot().getMatchWinner() != 0) {
                game.reset();
                game.start();
            } else if (game.snapshot().getGameWinner() != 0) {
                game.nextGame();
            } else {
                return;
            }
            leftDirection = 0;
            rightDirection = 0;
            horizontalDirection = 0;
            lastBallX = game.snapshot().getBallX();
        }
        game.pulse();
        Snapshot state = game.snapshot();
        int delta = state.getBallX() - lastBallX;
        if (game.isWaitingForServe()) horizontalDirection = 0;
        else if (delta != 0) horizontalDirection = Integer.signum(delta);
        lastBallX = state.getBallX();
        leftDirection = steer(state.getLeftPaddle(),
                horizontalDirection < 0 ? state.getBallY() : centreY,
                leftDirection, Control.LEFT_UP, Control.LEFT_DOWN);
        rightDirection = steer(state.getRightPaddle(),
                horizontalDirection > 0 ? state.getBallY() : centreY,
                rightDirection, Control.RIGHT_UP, Control.RIGHT_DOWN);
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

    /**
     * Returns immutable drawing data, including after disposal for inspection.
     * @return a snapshot of this demonstration alone
     */
    public Snapshot snapshot() {
        return game.snapshot();
    }

    /**
     * Reports whether this demonstration can advance.
     * @return true only while started and not closed
     */
    public boolean isRunning() {
        return !closed && game.isRunning();
    }

    /** Stops the demonstration and clears held input; safe to call repeatedly. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            game.close();
        }
    }
}
