package org.comp2059.pong;

import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.LineBorder;

import org.comp2059.pong.GameSession.Control;

public class PongTable extends JPanel implements ActionListener, KeyListener, Customization{
    private final GameSession session = new GameSession();
    private final BiConsumer<Integer, Integer> scoreDisplay;
    private final Timer clock;
    private final Timer inputClock;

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
        clock = new Timer(GameSession.TICK_MILLIS, this);
        inputClock = new Timer(GameSession.INPUT_REPEAT_MILLIS, event -> keyAction());
        inputClock.setInitialDelay(GameSession.INPUT_INITIAL_DELAY_MILLIS);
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
        inputClock.stop();
        session.start();
        setFocusTraversalKeysEnabled(false);
        grabFocus();
        clock.start();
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
        clock.stop();
        clock.setInitialDelay(0);
        inputClock.stop();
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
        session.reset(getWidth(), getHeight());
        setFocusTraversalKeysEnabled(true);
        inputClock.stop();
        clock.stop();
        clock.setInitialDelay(0);
        publishScore();
        repaint();
    }
    private void resetKeys(){
        inputClock.stop();
        session.clearHeldControls();
    }
    private void publishScore(){
        scoreDisplay.accept(session.leftScore(), session.rightScore());
    }
    public int getScoreLeft(){
        return session.leftScore();
    }
    public int getScoreRight(){
        return session.rightScore();
    }
    public Ball getBall(){
        return session.ball();
    }
    @Override
    public void paintComponent(Graphics canvas){
        super.paintComponent(canvas);
        session.paddle(0).draw(canvas);
        session.paddle(1).draw(canvas);
        session.ball().draw(canvas);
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
        Control control = controlFor(e.getKeyCode());
        if (control != null){
            session.release(control);
        }
        if (!session.hasHeldControls()){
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
        Control control = controlFor(e.getKeyCode());
        if (control != null && session.press(control)){
            inputClock.start();
            repaint();
        }
    }

    private Control controlFor(int keyCode){
        switch (keyCode){
            case p1Up: return Control.LEFT_UP;
            case p1Down: return Control.LEFT_DOWN;
            case p2Up: return Control.RIGHT_UP;
            case p2Down: return Control.RIGHT_DOWN;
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
            scheduleServe();
        }
    }

    /**
     * Awards a point to the player opposite the ball's scoring line and
     * schedules a centred serve. A direct call with the ball inside the
     * field uses its heading to choose the player.
     */
    public void scoreSequence(){
        session.awardPointForCurrentBall();
        scheduleServe();
    }

    private void scheduleServe(){
        clock.setInitialDelay(GameSession.SERVE_DELAY_MILLIS);
        clock.restart();
        publishScore();
    }
}
