package org.comp2059.pong;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

/** Swing window that owns one table and its control and score panels. */
public class GameFrame extends JFrame {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 500;

    /** Controls used by programmatic Reset on this window. */
    private final ControlPanel control;

    /** Creates and displays a window with its own game and score display. */
    public GameFrame(){
        super("Pong");
        setBounds(10, 10, WINDOW_WIDTH, WINDOW_HEIGHT);
        setBackground(Color.DARK_GRAY);
        JPanel overall = new JPanel(new BorderLayout());
        overall.setBorder(new EmptyBorder(0, 5, 0, 5));
        ScorePanel score = new ScorePanel();
        PongTable table = new PongTable(score::updateScore);
        control = new ControlPanel(table);
        overall.add(table, BorderLayout.CENTER);
        overall.add(control, BorderLayout.NORTH);
        overall.add(score, BorderLayout.SOUTH);
        add(overall);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setVisible(true);
        setResizable(false);
    }

    /**
     * Disposes this window. Removing its table stops ball and input timers,
     * cancels a pending serve and releases held controls before returning.
     * Call on the Swing event-dispatch thread.
     */
    public void close(){
        dispose();
    }

    /** Resets this window's table and buttons on the Swing event-dispatch thread. */
    public void reset(){
        control.resetClick();
    }
}
