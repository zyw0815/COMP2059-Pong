package org.comp2059.pong;

import java.util.EnumSet;

/**
 * Owns the ball, paddles, scores and held controls for one game.
 * The caller supplies the playfield size and drives ticks and held input
 * from one thread. A new session should be reset before starting play.
 */
public final class GameSession {
    /** Interval between successive ball ticks during play, in milliseconds. */
    public static final int TICK_MILLIS = 10;

    /** Time before the next ball tick after a point, in milliseconds. */
    public static final int SERVE_DELAY_MILLIS = 1_500;

    /** Legacy Swing delay before its first input repeat, in milliseconds. */
    public static final int INPUT_INITIAL_DELAY_MILLIS = 250;

    /** Legacy Swing interval between held-input repeats, in milliseconds. */
    public static final int INPUT_REPEAT_MILLIS = 40;

    /** Accepted continuous paddle speed, in pixels per second. */
    public static final int PADDLE_PIXELS_PER_SECOND = 600;

    /** Largest elapsed-input interval accepted after a delayed UI pulse, in nanoseconds. */
    public static final long MAX_PADDLE_ADVANCE_NANOS = 50_000_000L;

    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private static final int PLAYFIELD_INSET = 3;
    private static final int PADDLE_EDGE_GAP = 2;
    private static final int DEFAULT_BALL_RADIUS = 6;
    private static final int INITIAL_SERVE_AXIS_SPEED = 6;

    private final Paddle[] paddles = {new Paddle(), new Paddle()};
    private final EnumSet<Control> held = EnumSet.noneOf(Control.class);
    private PlayfieldBounds playfield = PlayfieldBounds.UNINITIALIZED;
    private Ball ball = new Ball();
    private int leftScore;
    private int rightScore;
    private boolean inputEnabled;
    private long leftPaddleRemainder;
    private long rightPaddleRemainder;

    /** Creates a session in its pre-layout state, with input disabled. */
    public GameSession() {
        // Field initializers provide the deliberately unlaid-out, stopped state.
    }

    /**
     * Centres the ball and paddles in a playfield laid out from the given
     * dimensions, clears the score and disables input until {@link #start()}.
     * The caller cancels any scheduled tick or input repeat.
     *
     * @param width width of the available drawing area in pixels
     * @param height height of the available drawing area in pixels
     */
    public void reset(int width, int height) {
        stop();
        playfield = new PlayfieldBounds(
                PLAYFIELD_INSET, width - PLAYFIELD_INSET,
                PLAYFIELD_INSET, height - PLAYFIELD_INSET);
        leftScore = 0;
        rightScore = 0;
        int top = playfield.top + (playfield.bottom - playfield.top - Paddle.DEFAULT_HEIGHT) / 2;
        paddles[0] = createPaddle(playfield.left + PADDLE_EDGE_GAP, top);
        paddles[1] = createPaddle(playfield.right - PADDLE_EDGE_GAP - Paddle.DEFAULT_WIDTH, top);
        resetBall();
    }

    private Paddle createPaddle(int x, int y) {
        Paddle paddle = new Paddle(Paddle.DEFAULT_WIDTH, Paddle.DEFAULT_HEIGHT, x, y);
        paddle.setPlayfieldBounds(playfield);
        return paddle;
    }

    private void resetBall() {
        ball = new Ball(playfield, DEFAULT_BALL_RADIUS, INITIAL_SERVE_AXIS_SPEED, INITIAL_SERVE_AXIS_SPEED);
        ball.randomizeStartDirection();
    }

    /**
     * Clears stale controls and enables new presses. The caller starts
     * delivering ball ticks to advance play.
     */
    public void start() {
        clearHeldControls();
        inputEnabled = true;
        for (Paddle paddle : paddles) {
            paddle.setEnabled(true);
        }
    }

    /**
     * Clears held controls and disables input while preserving the ball and
     * scores. The caller stops its callbacks and detaches its listeners on close.
     */
    public void stop() {
        clearHeldControls();
        inputEnabled = false;
        for (Paddle paddle : paddles) {
            paddle.setEnabled(false);
        }
    }

    /**
     * Records a legacy step-based press and moves its paddle once if its opposite
     * control is not held. Start input repetition when the first press is accepted
     * and keep that schedule when additional controls are accepted. Continuous
     * callers instead use {@link #hold(Control)} and {@link #advanceHeldControls(long)}.
     *
     * @param control the pressed control
     * @return whether the control was newly accepted
     */
    public boolean press(Control control) {
        if (!hold(control)) {
            return false;
        }
        switch (control) {
            case LEFT_UP:
            case LEFT_DOWN:
                moveIfUnopposed(paddles[0], Control.LEFT_UP, Control.LEFT_DOWN);
                break;
            case RIGHT_UP:
            case RIGHT_DOWN:
                moveIfUnopposed(paddles[1], Control.RIGHT_UP, Control.RIGHT_DOWN);
                break;
        }
        return true;
    }

    /**
     * Records a continuous control without applying the legacy whole-field step.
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
     * Whole-pixel snapshots and the legacy step-based methods remain available.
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
            leftPaddleRemainder = advancePaddle(paddles[0], Control.LEFT_UP,
                    Control.LEFT_DOWN, leftPaddleRemainder, elapsedNanos);
            rightPaddleRemainder = advancePaddle(paddles[1], Control.RIGHT_UP,
                    Control.RIGHT_DOWN, rightPaddleRemainder, elapsedNanos);
        }
    }

    private long advancePaddle(Paddle paddle, Control up, Control down,
                              long remainder, long elapsedNanos) {
        int direction = (isHeld(down) ? 1 : 0) - (isHeld(up) ? 1 : 0);
        if (direction == 0) {
            return 0;
        }
        // Integer pixel-nanoseconds avoid losing travel when pulse intervals differ.
        long travel = remainder + direction * elapsedNanos * PADDLE_PIXELS_PER_SECOND;
        int distance = (int) (travel / NANOS_PER_SECOND);
        int before = paddle.getY();
        paddle.move(distance);
        return paddle.getY() - before == distance ? travel % NANOS_PER_SECOND : 0;
    }

    private void clearPaddleRemainder(Control control) {
        switch (control) {
            case LEFT_UP:
            case LEFT_DOWN:
                leftPaddleRemainder = 0;
                break;
            case RIGHT_UP:
            case RIGHT_DOWN:
                rightPaddleRemainder = 0;
                break;
        }
    }

    /**
     * Releases one held control. The caller can stop repeating when no controls
     * remain held.
     *
     * @param control the released control
     */
    public void release(Control control) {
        if (held.remove(control)) {
            clearPaddleRemainder(control);
        }
    }

    /**
     * Applies one repeat step to each paddle with an unopposed held control.
     * The caller may continue repeating during the delay after a point.
     */
    public void repeatHeldControls() {
        if (inputEnabled) {
            moveIfUnopposed(paddles[0], Control.LEFT_UP, Control.LEFT_DOWN);
            moveIfUnopposed(paddles[1], Control.RIGHT_UP, Control.RIGHT_DOWN);
        }
    }

    private void moveIfUnopposed(Paddle paddle, Control up, Control down) {
        boolean upHeld = isHeld(up);
        boolean downHeld = isHeld(down);
        if (upHeld && !downHeld) {
            paddle.moveUp();
        } else if (downHeld && !upHeld) {
            paddle.moveDown();
        }
    }

    /** Clears all held controls, for example when the view loses focus. */
    public void clearHeldControls() {
        held.clear();
        leftPaddleRemainder = 0;
        rightPaddleRemainder = 0;
    }

    /**
     * Reports whether input repetition is still needed.
     *
     * @return whether at least one control is held
     */
    public boolean hasHeldControls() {
        return !held.isEmpty();
    }

    boolean isHeld(Control control) {
        return held.contains(control);
    }

    /**
     * Advances one ball tick. On a point the score changes immediately and
     * the replacement ball is centred for the next serve. The caller waits
     * {@link #SERVE_DELAY_MILLIS} before delivering the next tick after a point
     * and uses {@link #TICK_MILLIS} between ordinary ticks.
     *
     * @return whether the tick awarded a point
     */
    public boolean advanceTick() {
        Ball.ScoringLine miss = ball.advanceTick(paddles[0], paddles[1]);
        if (miss == null) {
            return false;
        }
        awardPoint(miss == Ball.ScoringLine.RIGHT);
        return true;
    }

    void awardPointForCurrentBall() {
        Ball.ScoringLine line = ball.scoringLineAtPosition();
        awardPoint(line == Ball.ScoringLine.RIGHT || (line == null && ball.getDirectionX() == 1));
    }

    private void awardPoint(boolean leftPlayerScores) {
        if (leftPlayerScores) {
            leftScore++;
        } else {
            rightScore++;
        }
        resetBall();
    }

    Ball ball() {
        return ball;
    }

    Paddle paddle(int index) {
        return paddles[index];
    }

    int leftScore() {
        return leftScore;
    }

    int rightScore() {
        return rightScore;
    }

    /**
     * Captures the state needed to render this session.
     *
     * @return an immutable snapshot that remains valid across future ticks and resets
     */
    public Snapshot snapshot() {
        return new Snapshot(playfield, ball, paddles[0], paddles[1], leftScore, rightScore);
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

    /** Immutable positions, dimensions and scores captured at one instant. */
    public static final class Snapshot {
        private final PlayfieldBounds playfield;
        private final int ballX;
        private final int ballY;
        private final int ballRadius;
        private final PaddleState leftPaddle;
        private final PaddleState rightPaddle;
        private final int leftScore;
        private final int rightScore;

        private Snapshot(PlayfieldBounds playfield, Ball ball, Paddle leftPaddle, Paddle rightPaddle,
                         int leftScore, int rightScore) {
            this.playfield = playfield;
            this.ballX = ball.centreX();
            this.ballY = ball.centreY();
            this.ballRadius = ball.getRadius();
            this.leftPaddle = new PaddleState(leftPaddle);
            this.rightPaddle = new PaddleState(rightPaddle);
            this.leftScore = leftScore;
            this.rightScore = rightScore;
        }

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
