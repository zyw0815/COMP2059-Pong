package org.comp2059.pong;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class GameFrame extends JFrame implements Customization{
    private static PongTable myGame;
    private static ScorePanel score;
    private static ControlPanel control;
    private JPanel overall;
    public GameFrame(){
        super("Pong");
        setBounds(10, 10, windowWidth, windowHeight);
        setBackground(windowColor);
            overall = new JPanel();
            overall.setLayout(new BorderLayout());
            overall.setBorder(new EmptyBorder(0, 5, 0, 5));
                myGame = new PongTable();
                score = new ScorePanel();
                control = new ControlPanel();
            overall.add(myGame, BorderLayout.CENTER);
            overall.add(control, BorderLayout.NORTH);
            overall.add(score, BorderLayout.SOUTH);
        add(overall);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        setResizable(false);             
    }
    public static PongTable getPongTable(){
        return myGame;
    }
    public static ScorePanel getScorePanel(){
        return score;
    }
    public static ControlPanel getControlPanel(){
        return control;
    }
    public static Ball getBall(){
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
