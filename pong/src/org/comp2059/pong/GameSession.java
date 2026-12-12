package org.comp2059.pong;

import java.util.EnumSet;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.Random;
import java.util.List;

/**
 * Owns the ball, paddles, point scores and held controls for one game.
 * The caller supplies the playfield size and drives ticks and held input
 * from one thread. A new session should be reset before starting play.
 */
public final class GameSession {
    /** Interval between successive ball ticks during play, in milliseconds. */
    public static final int TICK_MILLIS = 10;

    /** Time before the next ball tick after a point, in milliseconds. */
    public static final int SERVE_DELAY_MILLIS = 3_000;

    /** Accepted continuous paddle speed, in pixels per second. */
    public static final int PADDLE_PIXELS_PER_SECOND = 600;

    /** Largest elapsed-input interval accepted after a delayed UI pulse, in nanoseconds. */
    public static final long MAX_PADDLE_ADVANCE_NANOS = 50_000_000L;

    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private static final int PLAYFIELD_INSET = 3;
    private static final int PADDLE_EDGE_GAP = 2;
    private static final int DEFAULT_BALL_RADIUS = 6;
    // Candidate feel values: approximately 424 px/s initially, +30 per paddle hit, cap 780.
    private static final int INITIAL_SERVE_AXIS_SPEED = 3;
    private static final double RALLY_SPEED_INCREMENT = 0.3;
    /** Ordinary total ball-speed ceiling, in pixels per ball tick. */
    public static final double RALLY_SPEED_CAP = 7.8;

    private final Paddle[] paddles = {new Paddle(), new Paddle()};
    private final EnumSet<Control> held = EnumSet.noneOf(Control.class);
    private final Set<ScoreObserver> scoreObservers = new LinkedHashSet<>();
    private final Set<RoundObserver> roundObservers = new LinkedHashSet<>();
    private PlayfieldBounds playfield = PlayfieldBounds.UNINITIALIZED;
    private Ball ball = new Ball();
    private final MatchScore score;
    private final PongOptions options;
    private final PowerUpEffects effects = new PowerUpEffects();
    private final PowerUpField items;
    private boolean inputEnabled;
    private long activeNanos;
    private final double[] paddleVelocity = new double[2];
    private long leftPaddleRemainder;
    private long rightPaddleRemainder;

    /** Creates a single game in its pre-layout state, with input disabled. */
    public GameSession() {
        this(PongOptions.DEFAULT);
    }

    /**
     * Creates a single-game session with a setup fixed for its lifetime.
     * @param options non-null selected match setup
     * @throws NullPointerException if options is null
     */
    public GameSession(PongOptions options) {
        this(options, new Random());
    }

    /**
     * Creates a session with an injectable random source for pickup scheduling.
     * @param options fixed match setup
     * @param random source of pickup types, destinations and spawn delays
     * @throws NullPointerException if either argument is null
     */
    GameSession(PongOptions options, Random random) {
        items = new PowerUpField(random);
        score = new MatchScore();
        this.options = Objects.requireNonNull(options, "options");
    }

    /**
     * Centres the ball and paddles in a playfield laid out from the given
     * dimensions, clears points and completion and disables input until {@link #start()}.
     * The caller cancels any scheduled tick.
     *
     * @param width width of the available drawing area in pixels
     * @param height height of the available drawing area in pixels
     */
    public void reset(int width, int height) {
        stop();
        playfield = new PlayfieldBounds(
                PLAYFIELD_INSET, width - PLAYFIELD_INSET,
                PLAYFIELD_INSET, height - PLAYFIELD_INSET);
        score.reset();
        items.resetCollections();
        activeNanos = 0;
        resetPositions();
        notifyScores();
    }

    private void resetPositions() {
        int top = playfield.top + (playfield.bottom - playfield.top - Paddle.DEFAULT_HEIGHT) / 2;
        paddles[0] = createPaddle(playfield.left + PADDLE_EDGE_GAP, top);
        paddles[1] = createPaddle(playfield.right - PADDLE_EDGE_GAP - Paddle.DEFAULT_WIDTH, top);
        resetBall();
    }

    /**
     * Registers an observer once and immediately supplies the complete current scores.
     * Call on the owning thread; duplicate registration does not notify again.
     * @param observer the non-null consumer, compared using set equality
     * @return whether this registration was new
     * @throws NullPointerException if observer is null
     */
    public boolean addScoreObserver(ScoreObserver observer) {
        if (!scoreObservers.add(Objects.requireNonNull(observer, "observer"))) {
            return false;
        }
        observer.scoresChanged(score.leftScore(), score.rightScore());
        return true;
    }

    /**
     * Cancels one registration, including during notification; repeated removal is safe.
     * @param observer the consumer to detach
     */
    public void removeScoreObserver(ScoreObserver observer) {
        scoreObservers.remove(observer);
    }

    /** Releases all score consumers when the owning controller is disposed. */
    public void clearScoreObservers() {
        scoreObservers.clear();
    }

    /**
     * Registers a completed-rally observer once, without an initial notification.
     * @param observer non-null consumer on the owning thread
     * @return whether this registration was new
     * @throws NullPointerException if observer is null
     */
    public boolean addRoundObserver(RoundObserver observer) {
        return roundObservers.add(Objects.requireNonNull(observer, "observer"));
    }

    /**
     * Removes a completed-rally consumer; repeated removal is safe.
     * @param observer consumer to detach
     */
    public void removeRoundObserver(RoundObserver observer) {
        roundObservers.remove(observer);
    }

    /** Releases completed-rally consumers when this session is retired. */
    public void clearRoundObservers() {
        roundObservers.clear();
    }

    private void notifyScores() {
        // Preserve subscription order while allowing cancellation in a callback.
        for (ScoreObserver observer : new ArrayList<>(scoreObservers)) {
            if (scoreObservers.contains(observer)) {
                observer.scoresChanged(score.leftScore(), score.rightScore());
            }
        }
    }

    private Paddle createPaddle(int x, int y) {
        Paddle paddle = new Paddle(Paddle.DEFAULT_WIDTH, Paddle.DEFAULT_HEIGHT, x, y);
        paddle.setPlayfieldBounds(playfield);
        return paddle;
    }

    private void resetBall() {
        ball = new Ball(playfield, DEFAULT_BALL_RADIUS, INITIAL_SERVE_AXIS_SPEED, INITIAL_SERVE_AXIS_SPEED);
        ball.randomizeStartDirection();
        ball.configureRallySpeed(RALLY_SPEED_INCREMENT, RALLY_SPEED_CAP);
    }

    /**
     * Clears stale controls and enables new presses. The caller starts
     * delivering ball ticks to advance play.
     */
    public void start() {
        if (score.gameWinner() != 0) return;
        clearHeldControls();
        inputEnabled = true;
        for (Paddle paddle : paddles) {
            paddle.setEnabled(true);
        }
    }

    /**
     * Clears controls, items, size effects, shot charges and any in-flight
     * speed effect, preserving ball position and scores. The caller stops callbacks
     * and detaches its listeners on close.
     */
    public void stop() {
        clearPowerUps();
        clearHeldControls();
        inputEnabled = false;
        for (Paddle paddle : paddles) {
            paddle.setEnabled(false);
        }
    }

    /**
     * Records a held direction without applying an immediate movement step.
     * Repeated presses leave input and fractional travel unchanged.
     *
     * @param control the pressed direction
     * @return whether the enabled session accepted a new held direction
     */
    public boolean hold(Control control) {
        if (!inputEnabled || !held.add(control)) {
            return false;
        }
        clearPaddleRemainder(control);
        return true;
    }

    /**
     * Advances unopposed held directions at the continuous paddle speed.
     * Fractional pixels are retained independently for the two players. The
     * caller supplies elapsed time on its owning thread and bounds UI catch-up.
     * Snapshots retain whole-pixel drawing coordinates.
     * Actual bounded movement also supplies vertical carry for paddle rebounds;
     * blocked or opposed input produces no carry.
     *
     * @param elapsedNanos elapsed input time, between zero and
     *                     {@link #MAX_PADDLE_ADVANCE_NANOS}
     * @throws IllegalArgumentException if the interval is negative or exceeds the limit
     */
    public void advanceHeldControls(long elapsedNanos) {
        if (elapsedNanos < 0 || elapsedNanos > MAX_PADDLE_ADVANCE_NANOS) {
            throw new IllegalArgumentException("Input advancement must be between zero and 50 ms");
        }
        if (inputEnabled) {
            leftPaddleRemainder = advancePaddle(0, Control.LEFT_UP,
                    Control.LEFT_DOWN, leftPaddleRemainder, elapsedNanos, PADDLE_PIXELS_PER_SECOND);
            rightPaddleRemainder = advancePaddle(1, Control.RIGHT_UP,
                    Control.RIGHT_DOWN, rightPaddleRemainder, elapsedNanos,
                    options.isComputer() ? options.getDifficulty().getPaddleSpeed() : PADDLE_PIXELS_PER_SECOND);
        }
    }

    private long advancePaddle(int player, Control up, Control down,
                              long remainder, long elapsedNanos, int speed) {
        Paddle paddle = paddles[player];
        paddleVelocity[player] = 0;
        int direction = (isHeld(down) ? 1 : 0) - (isHeld(up) ? 1 : 0);
        if (elapsedNanos == 0) return direction == 0 ? 0 : remainder;
        if (direction == 0) {
            return 0;
        }
        // Integer pixel-nanoseconds avoid losing travel when pulse intervals differ.
        long travel = remainder + direction * elapsedNanos * speed;
        int distance = (int) (travel / NANOS_PER_SECOND);
        int before = paddle.getY();
        paddle.move(distance);
        paddleVelocity[player] = (paddle.getY() - before) * (double) NANOS_PER_SECOND / elapsedNanos;
        return paddle.getY() - before == distance ? travel % NANOS_PER_SECOND : 0;
    }

    private void clearPaddleRemainder(Control control) {
        switch (control) {
            case LEFT_UP:
            case LEFT_DOWN:
                leftPaddleRemainder = 0;
                paddleVelocity[0] = 0;
                break;
            case RIGHT_UP:
            case RIGHT_DOWN:
                rightPaddleRemainder = 0;
                paddleVelocity[1] = 0;
                break;
        }
    }

    /**
     * Releases one held direction and discards its fractional travel.
     *
     * @param control the released control
     */
    public void release(Control control) {
        if (held.remove(control)) {
            clearPaddleRemainder(control);
        }
    }

    /** Clears all held controls, for example when the view loses focus. */
    public void clearHeldControls() {
        held.clear();
        paddleVelocity[0] = 0; paddleVelocity[1] = 0;
        leftPaddleRemainder = 0;
        rightPaddleRemainder = 0;
    }

    /**
     * Checks a held control on the owning thread.
     * @param control movement control to inspect
     * @return whether that control is currently held
     */
    boolean isHeld(Control control) {
        return held.contains(control);
    }

    /**
     * Advances one ball tick. On a point the score changes immediately and
     * the replacement ball is centred for the next serve. The caller waits
     * {@link #SERVE_DELAY_MILLIS} before delivering the next tick after a point
     * and uses {@link #TICK_MILLIS} between ordinary ticks. A fast or slow charge
     * scales one flight for at most six active seconds or until the opponent returns it.
     * Expiry restores ordinary speed without acceleration; an opponent return restores ordinary
     * speed before normal rebound acceleration. A fast flight permits up to 1.5
     * times the normal speed ceiling.
     * A point clears effects and creates a normal-speed serve.
     *
     * @return whether the tick awarded a point
     */
    public boolean advanceTick() {
        if (score.gameWinner() == 0) activeNanos += TICK_MILLIS * 1_000_000L;
        if (score.gameWinner() != 0) return false;
        if (options.hasPowerUps()) {
            effects.advance(TICK_MILLIS * 1_000_000L);
            items.advanceTick(playfield, paddles[0], paddles[1], effects);
            updatePaddleSizes();
        }
        Ball.ScoringLine miss = ball.advanceTick(paddles[0], paddles[1],
                effects::takeShotMultiplier, player -> paddleVelocity[player]);
        if (miss == null) {
            return false;
        }
        return awardPoint(miss == Ball.ScoringLine.RIGHT);
    }

    private boolean awardPoint(boolean leftPlayerScores) {
        RoundResult result = score.awardPoint(leftPlayerScores);
        if (result == null) return false;
        clearPowerUps();
        resetBall();
        if (result.isGameComplete()) stop();
        notifyScores();
        // A reset or registration is state publication, never a completed rally.
        for (RoundObserver observer : new ArrayList<>(roundObservers)) {
            if (roundObservers.contains(observer)) observer.roundCompleted(result);
        }
        return true;
    }

    private void updatePaddleSizes() {
        for (int side = 0; side < paddles.length; side++) {
            paddles[side].resize((int) Math.round(Paddle.DEFAULT_HEIGHT * effects.paddleMultiplier(side)));
        }
    }

    private void clearPowerUps() {
        ball.clearFlightEffect();
        effects.clear();
        items.clear();
        updatePaddleSizes();
    }

    /**
     * Provides package-level access to the owned ball for model collaboration.
     * @return the live ball, replaced when positions reset
     */
    Ball ball() {
        return ball;
    }

    /**
     * Provides package-level access to one owned paddle.
     * @param index 0 for left or 1 for right
     * @return the live paddle at that index
     * @throws ArrayIndexOutOfBoundsException if the index is outside 0..1
     */
    Paddle paddle(int index) {
        return paddles[index];
    }

    /**
     * Returns the current left-player score.
     * @return points awarded to the left player since reset
     */
    int leftScore() {
        return score.leftScore();
    }

    /**
     * Returns the current right-player score.
     * @return points awarded to the right player since reset
     */
    int rightScore() {
        return score.rightScore();
    }

    /**
     * Captures the state needed to render this session.
     *
     * @return an immutable snapshot that remains valid across future ticks and resets
     */
    public Snapshot snapshot() {
        return new Snapshot(this);
    }

    /** Logical paddle controls that a controller can map to its input events. */
    public enum Control {
        /** Move the left paddle up. */
        LEFT_UP,
        /** Move the left paddle down. */
        LEFT_DOWN,
        /** Move the right paddle up. */
        RIGHT_UP,
        /** Move the right paddle down. */
        RIGHT_DOWN
    }

    /** Immutable positions, dimensions, match scores and last rally captured at one instant. */
    public static final class Snapshot {
        private final PlayfieldBounds playfield;
        private final PongOptions options;
        private final int ballX;
        private final int ballY;
        private final long activeNanos;
        private final long pickupSequence;
        private final int ballRadius;
        private final double ballVelocityX;
        private final double ballVelocityY;
        private final double ballFlightMultiplier;
        private final PowerUpEffects.Snapshot effects;
        private final PowerUpField.Item item;
        private final PaddleState leftPaddle;
        private final PaddleState rightPaddle;
        private final int leftScore;
        private final int rightScore;
        private final int gameWinner;
        private final RoundResult lastResult;
        private final List<ImpactHistory.Impact> impacts;

        private Snapshot(GameSession session) {
            activeNanos = session.activeNanos;
            pickupSequence = session.items.collections();
            PlayfieldBounds bounds = session.playfield;
            Ball ball = session.ball;
            Paddle leftModel = session.paddles[0];
            Paddle rightModel = session.paddles[1];
            MatchScore score = session.score;
            this.options = session.options;
            this.playfield = bounds;
            this.ballX = ball.centreX();
            this.ballY = ball.centreY();
            this.ballRadius = ball.getRadius();
            ballVelocityX = ball.velocityX();
            ballVelocityY = ball.velocityY();
            ballFlightMultiplier = ball.flightScale();
            this.effects = session.effects.snapshot();
            this.item = session.options.hasPowerUps() ? session.items.snapshot() : null;
            this.leftPaddle = new PaddleState(leftModel);
            this.rightPaddle = new PaddleState(rightModel);
            this.leftScore = score.leftScore();
            this.rightScore = score.rightScore();
            gameWinner = score.gameWinner();
            lastResult = score.lastResult();
            impacts = ball.impactSnapshot();
        }

        /** Returns resolved ball contacts for presentation, with no mutable model access.
         * @return up to 32 immutable surface contacts in occurrence order
         */
        public List<ImpactHistory.Impact> getImpacts() { return impacts; }

        /** Returns the immutable setup captured for this session.
         * @return match setup, unchanged by later menu selections
         */
        public PongOptions getOptions() { return options; }

        /** Returns captured effect/charge state.
         * @return immutable effects, including remaining active time
         */
        public PowerUpEffects.Snapshot getEffects() { return effects; }

        /** Returns the sole live item, when present.
         * @return immutable item drawing data, or null
         */
        public PowerUpField.Item getItem() { return item; }

        /** Returns the number of collected items since the last explicit game reset.
         * Points do not reset this presentation sequence.
         * @return monotonic collection count for one game
         */
        public long getPickupSequence() { return pickupSequence; }

        /** Returns horizontal ball velocity for delayed computer observation.
         * @return pixels per ten-millisecond ball tick
         */
        public double getBallVelocityX() { return ballVelocityX; }

        /** Returns vertical ball velocity for delayed computer observation.
         * @return pixels per ten-millisecond ball tick
         */
        public double getBallVelocityY() { return ballVelocityY; }

        /** Returns the captured active shot multiplier for presentation, separate from unused charges.
         * @return 1 for ordinary flight, 1.5 for Fast or 0.5 for Slow
         */
        public double getBallFlightMultiplier() { return ballFlightMultiplier; }

        /** Returns elapsed simulated ball-play time, excluding controller waits and pause.
         * @return active duration in nanoseconds, retained at completion
         */
        public long getActiveNanos() { return activeNanos; }

        /** Returns the walls and scoring lines in drawing coordinates.
         * @return the walls and scoring lines in drawing coordinates
         */
        public PlayfieldBounds getPlayfield() {
            return playfield;
        }

        /** Returns the whole-pixel horizontal coordinate of the ball centre.
         * @return the whole-pixel horizontal coordinate of the ball centre
         */
        public int getBallX() {
            return ballX;
        }

        /** Returns the whole-pixel vertical coordinate of the ball centre.
         * @return the whole-pixel vertical coordinate of the ball centre
         */
        public int getBallY() {
            return ballY;
        }

        /** Returns the ball radius in pixels.
         * @return the ball radius in pixels
         */
        public int getBallRadius() {
            return ballRadius;
        }

        /** Returns the left paddle's drawing bounds.
         * @return the left paddle's drawing bounds
         */
        public PaddleState getLeftPaddle() {
            return leftPaddle;
        }

        /** Returns the right paddle's drawing bounds.
         * @return the right paddle's drawing bounds
         */
        public PaddleState getRightPaddle() {
            return rightPaddle;
        }

        /** Returns the left player's score.
         * @return the left player's score
         */
        public int getLeftScore() {
            return leftScore;
        }

        /** Returns the right player's score.
         * @return the right player's score
         */
        public int getRightScore() {
            return rightScore;
        }

        /**
         * Returns game winner: 1 for left, 2 for right, or 0 while incomplete.
         * @return game winner: 1 for left, 2 for right, or 0 while incomplete
         */
        public int getGameWinner() { return gameWinner; }
        /**
         * Returns last immutable rally result, or null before play or after Reset.
         * @return last immutable rally result, or null before play or after Reset
         */
        public RoundResult getLastResult() { return lastResult; }
    }

    /** Immutable drawing bounds of a paddle, in pixels from the top left. */
    public static final class PaddleState {
        private final int x;
        private final int y;
        private final int width;
        private final int height;

        private PaddleState(Paddle paddle) {
            x = paddle.getX();
            y = paddle.getY();
            width = paddle.getWidth();
            height = paddle.getHeight();
        }

        /** Returns the horizontal position of the left edge.
         * @return the horizontal position of the left edge
         */
        public int getX() {
            return x;
        }

        /** Returns the vertical position of the top edge.
         * @return the vertical position of the top edge
         */
        public int getY() {
            return y;
        }

        /** Returns the width in pixels.
         * @return the width in pixels
         */
        public int getWidth() {
            return width;
        }

        /** Returns the height in pixels.
         * @return the height in pixels
         */
        public int getHeight() {
            return height;
        }
    }
}
