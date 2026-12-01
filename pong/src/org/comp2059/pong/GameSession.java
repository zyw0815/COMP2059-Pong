package org.comp2059.pong;

import java.util.EnumSet;

/**
 * Owns the ball, paddles, scores and held controls for one game.
 * The caller supplies the playfield size and drives ticks and input repeats
 * from one thread. A new session should be reset before starting play.
 */
public final class GameSession {
    /** Interval between successive ball ticks during play, in milliseconds. */
    public static final int TICK_MILLIS = 10;

    /** Time before the next ball tick after a point, in milliseconds. */
    public static final int SERVE_DELAY_MILLIS = 1_500;

    /** Time before the first input repeat after a fresh press, in milliseconds. */
    public static final int INPUT_INITIAL_DELAY_MILLIS = 250;

    /** Interval between input repeats while controls are held, in milliseconds. */
    public static final int INPUT_REPEAT_MILLIS = 40;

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

    /** Creates a session in its pre-layout state, with input disabled. */
    public GameSession() {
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
     * Records a new press during play and moves its paddle once if its opposite
     * control is not held. Start input repetition when the first press is accepted
     * and keep that schedule when additional controls are accepted.
     *
     * @param control the pressed control
     * @return whether the control was newly accepted
     */
    public boolean press(Control control) {
        if (!inputEnabled || !held.add(control)) {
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
     * Releases one held control. The caller can stop repeating when no controls
     * remain held.
     *
     * @param control the released control
     */
    public void release(Control control) {
        held.remove(control);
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

        /** @return the walls and scoring lines in drawing coordinates */
        public PlayfieldBounds getPlayfield() {
            return playfield;
        }

        /** @return the whole-pixel horizontal coordinate of the ball centre */
        public int getBallX() {
            return ballX;
        }

        /** @return the whole-pixel vertical coordinate of the ball centre */
        public int getBallY() {
            return ballY;
        }

        /** @return the ball radius in pixels */
        public int getBallRadius() {
            return ballRadius;
        }

        /** @return the left paddle's drawing bounds */
        public PaddleState getLeftPaddle() {
            return leftPaddle;
        }

        /** @return the right paddle's drawing bounds */
        public PaddleState getRightPaddle() {
            return rightPaddle;
        }

        /** @return the left player's score */
        public int getLeftScore() {
            return leftScore;
        }

        /** @return the right player's score */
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

        /** @return the horizontal position of the left edge */
        public int getX() {
            return x;
        }

        /** @return the vertical position of the top edge */
        public int getY() {
            return y;
        }

        /** @return the width in pixels */
        public int getWidth() {
            return width;
        }

        /** @return the height in pixels */
        public int getHeight() {
            return height;
        }
    }
}
