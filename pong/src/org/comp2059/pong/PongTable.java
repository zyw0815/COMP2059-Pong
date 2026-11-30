package org.comp2059.pong;

import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.LineBorder;

public class PongTable extends JPanel implements ActionListener, KeyListener, Customization{
    private static final int PLAYFIELD_INSET = 3;
    private static final int PADDLE_EDGE_GAP = 2;
    private static final int PADDLE_WIDTH = 10;
    private static final int PADDLE_HEIGHT = 110;
    private static final int KEY_REPEAT_DELAY = 40;
    private static final int KEY_INITIAL_DELAY = 250;

    private ArrayList<Paddle> p = new ArrayList<Paddle>();
    private PlayfieldBounds playfield = PlayfieldBounds.UNINITIALIZED;
    private Ball b = new Ball();
    private boolean p1UpPress, p1DownPress, p2UpPress, p2DownPress;
    private static boolean userRight = true;
    private static boolean userLeft = true;
    private int playerScoreLeft, playerScoreRight;
    private final BiConsumer<Integer, Integer> scoreDisplay;
    private Timer clock;
    private final Timer inputClock;
    private boolean inputEnabled;
    private int timerTick = 10;

    /**
     * Creates a table with no score display attached.
     */
    public PongTable(){
        this((leftScore, rightScore) -> { });
    }

    /**
     * Creates a table with a callback for its own score updates. The callback
     * receives both scores after a point or reset on the event-dispatch thread.
     *
     * @param scoreDisplay callback receiving the left score followed by the right score
     */
    public PongTable(BiConsumer<Integer, Integer> scoreDisplay){
        this.scoreDisplay = Objects.requireNonNull(scoreDisplay, "scoreDisplay");
        setFocusable(true);
        setBackground(pTable);
        setBorder(new LineBorder(pBorder, borderSize));
        p.add(0, new Paddle());
        p.add(1, new Paddle());
        clock = new Timer(timerTick, this);
        inputClock = new Timer(KEY_REPEAT_DELAY, event -> keyAction());
        inputClock.setInitialDelay(KEY_INITIAL_DELAY);
        addKeyListener(this);
        addFocusListener(new FocusAdapter(){
            @Override
            public void focusLost(FocusEvent event){
                resetKeys();
            }
        });
    }
    /**
     * Enables paddle input and starts ball movement. Held controls from the
     * previous run are cleared before the table requests keyboard focus.
     * Call this method on the event-dispatch thread.
     */
    public void startGame(){
        resetKeys();
        inputEnabled = true;
        setFocusTraversalKeysEnabled(false);
        p.get(0).setEnabled(true);
        p.get(1).setEnabled(true);
        grabFocus();
        clock.start();
    }
    /**
     * Stops this table's ball and input timers and releases held controls
     * before Swing removes its peer, including when the containing window is disposed.
     * Ball position and scores are preserved. If the table is reused,
     * {@link #startGame()} enables new paddle input and starts the ball timer again.
     * As with other Swing hierarchy changes, call this method on the
     * event-dispatch thread.
     */
    @Override
    public void removeNotify(){
        clock.stop();
        inputEnabled = false;
        setFocusTraversalKeysEnabled(true);
        resetKeys();
        for (Paddle paddle : p){
            paddle.setEnabled(false);
        }
        super.removeNotify();
    }

    /**
     * Resets this table to its starting state using its current component size.
     * Both paddles are centred vertically and the replacement ball starts
     * at the centre of this table's playfield.
     * Scores and held keys are cleared, both timers are stopped, and paddle
     * input stays disabled until {@link #startGame()}.
     * Call this method on the event-dispatch thread after layout.
     */
    public final void resetGame(){
        playfield = new PlayfieldBounds(
                PLAYFIELD_INSET, getWidth() - PLAYFIELD_INSET,
                PLAYFIELD_INSET, getHeight() - PLAYFIELD_INSET);
        inputEnabled = false;
        setFocusTraversalKeysEnabled(true);
        resetKeys();
        resetScore();
        resetPaddles();
        resetBalls();
        resetTimer();
        publishScore();
        repaint();
    }
    private void resetKeys(){
        inputClock.stop();
        p1UpPress = false;
        p1DownPress = false;
        p2UpPress = false;
        p2DownPress = false;
    }
    private void resetScore(){
        playerScoreLeft = 0;
        playerScoreRight = 0;
    }
    private void publishScore(){
        scoreDisplay.accept(playerScoreLeft, playerScoreRight);
    }
    private void resetPaddles(){
        if (userLeft){
            p.set(0, new Paddle());
        }
        if (userRight){
            p.set(1, new Paddle());
        }
        int top = playfield.top + (playfield.bottom - playfield.top - PADDLE_HEIGHT) / 2;
        int leftX = playfield.left + PADDLE_EDGE_GAP;
        int rightX = playfield.right - PADDLE_EDGE_GAP - PADDLE_WIDTH;

        Paddle left = p.get(0);
        left.setPlayfieldBounds(playfield);
        left.setEnabled(true);
        left.setBounds(leftX, top, PADDLE_WIDTH, PADDLE_HEIGHT);

        Paddle right = p.get(1);
        right.setPlayfieldBounds(playfield);
        right.setEnabled(true);
        right.setBounds(rightX, top, PADDLE_WIDTH, PADDLE_HEIGHT);
    }
    private void resetBalls(){
        b = new Ball(playfield, ballRadius, 6, 6);
        b.randomizeStartDirection();
    }
    private void resetTimer(){
        clock.stop();
        clock.setInitialDelay(0);
    }
    public int getScoreLeft(){
        return playerScoreLeft;
    }
    public int getScoreRight(){
        return playerScoreRight;
    }
    public Ball getBall(){
        return b;
    }
    @Override
    public void paintComponent(Graphics canvas){
        super.paintComponent(canvas);
        for(Paddle e: p){
            e.draw(canvas);
        }
        b.draw(canvas);
    }
    /**
     * Leaves typed characters unchanged; movement uses physical press and
     * release events so a character event cannot duplicate a movement step.
     * @param e the typed-character event
     */
    @Override
    public void keyTyped(KeyEvent e){
    }
    /**
     * Releases only the matching control. Other held controls continue on the
     * input timer, including during the post-point ball delay.
     * @param e the released-key event
     */
    @Override
    public void keyReleased(KeyEvent e){
        switch(e.getKeyCode()){
            case p1Up:      p1UpPress   = false; break;
            case p1Down:    p1DownPress = false; break;
            case p2Up:      p2UpPress   = false; break;
            case p2Down:    p2DownPress = false; break;
        }
        if (!p1UpPress && !p1DownPress && !p2UpPress && !p2DownPress){
            inputClock.stop();
        }
    }
    /**
     * Starts only the assigned paddle on a new control press during play.
     * Operating-system repeat events and unrelated keys do not add steps.
     * The input clock waits 250 ms after the first held control, then repeats
     * every 40 ms independently of the ball clock. Additional controls do not
     * restart this delay. Focus loss clears them; Tab and Shift+Tab retain
     * table focus during play so focus traversal does not interrupt controls.
     * @param e the pressed-key event
     */
    @Override
    public void keyPressed(KeyEvent e){
        if (!inputEnabled){
            return;
        }
        switch(e.getKeyCode()){
            case p1Up:
                if (p1UpPress){ return; }
                p1UpPress = true;
                if (userLeft && !p1DownPress){ p.get(0).moveUp(); }
                break;
            case p1Down:
                if (p1DownPress){ return; }
                p1DownPress = true;
                if (userLeft && !p1UpPress){ p.get(0).moveDown(); }
                break;
            case p2Up:
                if (p2UpPress){ return; }
                p2UpPress = true;
                if (userRight && !p2DownPress){ p.get(1).moveUp(); }
                break;
            case p2Down:
                if (p2DownPress){ return; }
                p2DownPress = true;
                if (userRight && !p2UpPress){ p.get(1).moveDown(); }
                break;
            default:
                return;
        }
        inputClock.start();
        repaint();
    }
    /**
     * Advances held controls once while input is enabled. Opposite controls
     * for one paddle cancel while held together. Call on the event-dispatch
     * thread; ball callbacks do not drive keyboard repetition.
     */
    public void keyAction(){
        if (!inputEnabled){
            return;
        }
        if (p1UpPress && !p1DownPress && userLeft){
            p.get(0).moveUp();
        }
        if (p1DownPress && !p1UpPress && userLeft){
            p.get(0).moveDown();
        }
        if (p2UpPress && !p2DownPress && userRight){
            p.get(1).moveUp();
        }
        if (p2DownPress && !p2UpPress && userRight){
            p.get(1).moveDown();
        }
        repaint();
    }
    public void actionPerformed(ActionEvent e){
        ballAction();
        repaint();
    }
    /**
     * Advances a collision-aware tick or scores a miss due at the start of
     * the tick. A point leaves the replacement ball at the centre until the
     * scheduled serve.
     */
    public void ballAction(){
        Ball.ScoringLine miss = b.advanceTick(p.get(0), p.get(1));
        if (miss != null){
            scoreSequence(miss == Ball.ScoringLine.RIGHT);
        }
    }

    /**
     * Awards a point to the player opposite the ball's scoring line and
     * schedules a centred serve. A direct call with the ball inside the
     * field uses its heading to choose the player.
     */
    public void scoreSequence(){
        Ball.ScoringLine line = b.scoringLineAtPosition();
        boolean leftPlayerScores = line == Ball.ScoringLine.RIGHT
                || (line == null && b.getDirectionX() == 1);
        scoreSequence(leftPlayerScores);
    }

    private void scoreSequence(boolean leftPlayerScores){
        if (leftPlayerScores){
            playerScoreLeft++;
        }
        else{
            playerScoreRight++;
        }
        resetBalls();
        clock.setInitialDelay(pTableTimerDelay);
        clock.restart();
        publishScore();
    }
}
