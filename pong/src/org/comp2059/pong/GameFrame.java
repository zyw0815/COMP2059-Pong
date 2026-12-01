package org.comp2059.pong;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Swing window that owns one table and its control and score panels.
 */
public class GameFrame extends JFrame {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 500;

    private final PongTable myGame;
    private final ScorePanel score;
    private final ControlPanel control;
    private JPanel overall;

    /**
     * Creates and displays a window with its own game and score display.
     */
    public GameFrame(){
        super("Pong");
        setBounds(10, 10, WINDOW_WIDTH, WINDOW_HEIGHT);
        setBackground(Color.DARK_GRAY);
            overall = new JPanel();
            overall.setLayout(new BorderLayout());
            overall.setBorder(new EmptyBorder(0, 5, 0, 5));
                score = new ScorePanel();
                myGame = new PongTable(score::updateScore);
                control = new ControlPanel(myGame);
            overall.add(myGame, BorderLayout.CENTER);
            overall.add(control, BorderLayout.NORTH);
            overall.add(score, BorderLayout.SOUTH);
        add(overall);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
        setResizable(false);             
    }
    /**
     * @return the table owned by this window
     */
    public PongTable getPongTable(){
        return myGame;
    }
    /**
     * @return the score display bound to this window's table
     */
    public ScorePanel getScorePanel(){
        return score;
    }
    /**
     * @return the buttons bound to this window's table
     */
    public ControlPanel getControlPanel(){
        return control;
    }
    /**
     * @return the current ball in this window's table
     */
    public Ball getBall(){
        return myGame.getBall();
    }
    /**
     * Disposes this window. Swing removes the table from the window, stopping
     * its ball and input timers and releasing held controls before this method returns.
     * Call this method on the event-dispatch thread.
     */
    public void close(){
        dispose();
    }
    public void reset(){
        control.resetClick();
    }
    public void displayControls(){
        String message;
        message = "'Q' and 'A' move the left paddle.\n";
        message += "The Up and Down arrow keys move the right paddle (Two-Player only). \n\n";
        message += "Starting the game without changing the settings will be an AI demonstration. \n";
        message += "Good Luck!";
        JOptionPane.showMessageDialog(null, message);
    }
}
