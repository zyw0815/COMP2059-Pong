package org.comp2059.pong;

import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.border.LineBorder;

/**
 * Displays the two scores reported by its own table.
 */
public class ScorePanel extends JPanel {
        private static final int BORDER_WIDTH = 2;
        private static final Color TEXT_COLOR = Color.WHITE.brighter();

        /** Current score of the left player. */
        private final JLabel playerScoreLeft;
        /** Current score of the right player. */
        private final JLabel playerScoreRight;

        /**
         * Creates a score display with both scores set to zero.
         */
        public ScorePanel(){
            setBackground(Color.DARK_GRAY);
            setLayout(new GridLayout(1, 9, 1, 1));
            setBorder(new LineBorder(Color.BLACK, BORDER_WIDTH));
            JSeparator space = new JSeparator();
            space.setVisible(false);
            JLabel playerLeft = new JLabel("Player 1: ");
            JLabel playerRight = new JLabel("Player 2: ");
            playerScoreLeft = new JLabel("0");
            playerScoreRight = new JLabel("0");
            playerLeft.setForeground(TEXT_COLOR);
            playerRight.setForeground(TEXT_COLOR);
            playerScoreLeft.setForeground(TEXT_COLOR);
            playerScoreRight.setForeground(TEXT_COLOR);
            add(space);
            add(playerLeft);
            add(playerScoreLeft);
            add(playerRight);
            add(playerScoreRight);    
        }
        /**
         * Displays the supplied scores. Call on the Swing event-dispatch thread.
         *
         * @param leftScore score of the left player
         * @param rightScore score of the right player
         */
        public void updateScore(int leftScore, int rightScore){
            playerScoreLeft.setText(Integer.toString(leftScore));
            playerScoreRight.setText(Integer.toString(rightScore));
        }
}
