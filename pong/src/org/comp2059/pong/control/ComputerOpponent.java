package org.comp2059.pong.control;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.PongOptions.Difficulty;
import org.comp2059.pong.PlayfieldBounds;

/** Delays ball observations before selecting a bounded right-paddle target, on the game thread. */
final class ComputerOpponent {
    private static final long OBSERVATION_INTERVAL = 10_000_000L;
    private static final double NORMAL_AIM_ERROR_PIXELS = 45;
    private static final double MISTAKE_PROBABILITY = .10;
    private final GameSession session;
    private final Difficulty difficulty;
    private final Random random;
    private final Deque<Observation> observations = new ArrayDeque<>();
    private long time;
    private long nextObservation;
    private double target;
    private boolean incoming;
    private double aimError;

    ComputerOpponent(GameSession session, Random random) {
        this.session = session;
        difficulty = session.snapshot().getOptions().getDifficulty();
        this.random = random;
        reset();
    }

    void update(long elapsed, boolean waiting) {
        time += elapsed;
        GameSession.Snapshot current = session.snapshot();
        if (time >= nextObservation) {
            observations.addLast(new Observation(current, waiting,
                    time + difficulty.getReactionMillis() * 1_000_000L));
            nextObservation = time + OBSERVATION_INTERVAL;
        }
        Observation observed = null;
        while (!observations.isEmpty() && observations.peekFirst().readyAt <= time) {
            observed = observations.removeFirst();
        }
        if (observed != null) target = chooseTarget(observed);
        // Own-paddle feedback is current; ball position/direction only come from delayed observations.
        GameSession.PaddleState paddle = current.getRightPaddle();
        double delta = target - (paddle.getY() + paddle.getHeight() / 2.0);
        setControl(Control.RIGHT_UP, delta < -8);
        setControl(Control.RIGHT_DOWN, delta > 8);
    }

    private double chooseTarget(Observation observed) {
        GameSession.Snapshot state = observed.state;
        PlayfieldBounds bounds = state.getPlayfield();
        if (observed.waiting || state.getBallVelocityX() <= 0) {
            incoming = false;
            return (bounds.getTop() + (double) bounds.getBottom()) / 2;
        }
        if (!incoming) {
            incoming = true;
            // Stable for this incoming flight: imperfect anticipation without per-frame jitter.
            aimError = difficulty == Difficulty.HARD ? chooseAimError() : 0;
        }
        if (difficulty == Difficulty.EASY) return state.getBallY();
        return predict(state) + aimError;
    }

    private double chooseAimError() {
        double direction = random.nextDouble() * 2 - 1;
        if (random.nextDouble() < MISTAKE_PROBABILITY) {
            // A visible misjudgement, sampled once per incoming flight, not every frame.
            return Math.copySign(90 + random.nextDouble() * 40, direction);
        }
        return direction * NORMAL_AIM_ERROR_PIXELS;
    }

    private double predict(GameSession.Snapshot state) {
        PlayfieldBounds bounds = state.getPlayfield();
        double top = (double) bounds.getTop() + state.getBallRadius();
        double span = bounds.getBottom() - state.getBallRadius() - top;
        if (span <= 0) return top;
        double distance = (double) state.getRightPaddle().getX() - state.getBallRadius() - state.getBallX();
        double flight = Math.max(0, distance / state.getBallVelocityX());
        double phase = (state.getBallY() + state.getBallVelocityY() * flight - top) % (2 * span);
        if (phase < 0) phase += 2 * span;
        return top + (phase <= span ? phase : 2 * span - phase);
    }

    private void setControl(Control control, boolean held) {
        if (held) session.hold(control);
        else session.release(control);
    }

    void reset() {
        observations.clear();
        time = 0;
        nextObservation = 0;
        incoming = false;
        PlayfieldBounds bounds = session.snapshot().getPlayfield();
        target = (bounds.getTop() + (double) bounds.getBottom()) / 2;
    }

    private static final class Observation {
        private final GameSession.Snapshot state;
        private final boolean waiting;
        private final long readyAt;

        private Observation(GameSession.Snapshot state, boolean waiting, long readyAt) {
            this.state = state;
            this.waiting = waiting;
            this.readyAt = readyAt;
        }
    }
}
