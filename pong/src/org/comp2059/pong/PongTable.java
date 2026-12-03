package org.comp2059.pong;

import java.awt.Color;
import java.awt.Graphics;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.GameSession.PaddleState;
import org.comp2059.pong.GameSession.Snapshot;

/**
 * Swing playfield that maps key events to one game session and draws its
 * snapshots on the event-dispatch thread.
 */
public class PongTable extends JPanel implements ActionListener, KeyListener {
    private static final int BORDER_WIDTH = 2;
    private static final Color TABLE_BORDER = Color.GREEN.darker();
    private static final Color PADDLE_COLOR = Color.WHITE;
    private static final Color BALL_COLOR = Color.WHITE.brighter();

    /** Live state belonging to this table; saved-game serialization is unsupported. */
    private final GameSession session = new GameSession();
    /** Callback for this table's score display. */
    private final BiConsumer<Integer, Integer> scoreDisplay;
    /** Live Swing clocks owned and stopped by this table. */
    private final SwingGameTimers timers;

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
        setBackground(Color.BLACK);
        setBorder(new LineBorder(TABLE_BORDER, BORDER_WIDTH));
        timers = new SwingGameTimers(this, this::keyAction);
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
        timers.stopInputRepeats();
        session.start();
        setFocusTraversalKeysEnabled(false);
        grabFocus();
        timers.startBallTicks();
    }
    /**
     * Stops this table's ball and input timers and releases held controls
     * before Swing removes its peer, including when the containing window is disposed.
     * Ball position and scores are preserved. Any pending serve delay is cleared,
     * so {@link #startGame()} restarts the same table with the normal initial delay.
     * As with other Swing hierarchy changes, call this method on the
     * event-dispatch thread.
     */
    @Override
    public void removeNotify(){
        timers.cancelPendingCallbacks();
        session.stop();
        setFocusTraversalKeysEnabled(true);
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
        timers.cancelPendingCallbacks();
        session.reset(getWidth(), getHeight());
        setFocusTraversalKeysEnabled(true);
        publishScore();
        repaint();
    }
    private void resetKeys(){
        timers.stopInputRepeats();
        session.clearHeldControls();
    }
    private void publishScore(){
        scoreDisplay.accept(session.leftScore(), session.rightScore());
    }
    /**
     * Returns the current left player's score.
     * @return points awarded to the left player
     */
    public int getScoreLeft(){
        return session.leftScore();
    }
    /**
     * Returns the current right player's score.
     * @return points awarded to the right player
     */
    public int getScoreRight(){
        return session.rightScore();
    }
    /**
     * Returns the active ball for retained Swing integration and controlled setup.
     * @return this table's mutable ball
     */
    public Ball getBall(){
        return session.ball();
    }
    /**
     * Draws the current session snapshot on the Swing event-dispatch thread.
     *
     * @param canvas graphics supplied by Swing
     */
    @Override
    public void paintComponent(Graphics canvas){
        super.paintComponent(canvas);
        Snapshot state = session.snapshot();
        canvas.setColor(PADDLE_COLOR);
        drawPaddle(canvas, state.getLeftPaddle());
        drawPaddle(canvas, state.getRightPaddle());

        int radius = state.getBallRadius();
        canvas.setColor(BALL_COLOR);
        canvas.fillOval(state.getBallX() - radius, state.getBallY() - radius, 2 * radius, 2 * radius);
    }

    private void drawPaddle(Graphics canvas, PaddleState paddle){
        canvas.fillRect(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());
    }
    /**
     * Leaves typed characters unchanged; movement uses physical press and
     * release events so a character event cannot duplicate a movement step.
     * @param e the typed-character event
     */
    @Override
    public void keyTyped(KeyEvent e){
        // Typed characters must not duplicate movement handled by press and release events.
    }
    /**
     * Releases only the matching control. Other held controls continue on the
     * input timer, including during the post-point ball delay.
     * @param e the released-key event
     */
    @Override
    public void keyReleased(KeyEvent e){
        Control control = controlFor(e.getKeyCode());
        if (control != null){
            session.release(control);
        }
        if (!session.hasHeldControls()){
            timers.stopInputRepeats();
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
        Control control = controlFor(e.getKeyCode());
        if (control != null && session.press(control)){
            timers.startInputRepeats();
            repaint();
        }
    }

    private static Control controlFor(int keyCode){
        switch (keyCode){
            case KeyEvent.VK_Q: return Control.LEFT_UP;
            case KeyEvent.VK_A: return Control.LEFT_DOWN;
            case KeyEvent.VK_UP: return Control.RIGHT_UP;
            case KeyEvent.VK_DOWN: return Control.RIGHT_DOWN;
            default: return null;
        }
    }

    /**
     * Advances held controls once while input is enabled. Opposite controls
     * for one paddle cancel while held together. Call on the event-dispatch
     * thread; ball callbacks do not drive keyboard repetition.
     */
    public void keyAction(){
        session.repeatHeldControls();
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
        if (session.advanceTick()){
            pointScored();
        }
    }

    /**
     * Awards a point to the player opposite the ball's scoring line and
     * schedules a centred serve. A direct call with the ball inside the
     * field uses its heading to choose the player.
     */
    public void scoreSequence(){
        session.awardPointForCurrentBall();
        pointScored();
    }

    private void pointScored(){
        timers.delayNextServe();
        publishScore();
    }

    /**
     * Rejects serializing a live table with timers and callbacks.
     * @param output requested serialization stream
     * @throws IOException always as a NotSerializableException; live tables cannot be saved
     */
    private void writeObject(ObjectOutputStream output) throws IOException {
        throw new NotSerializableException(PongTable.class.getName());
    }

    /**
     * Rejects restoring a table without its live runtime resources.
     * @param input requested deserialization stream
     * @throws IOException always as a NotSerializableException; create a fresh table instead
     * @throws ClassNotFoundException declared by the standard serialization hook
     */
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        throw new NotSerializableException(PongTable.class.getName());
    }

}
