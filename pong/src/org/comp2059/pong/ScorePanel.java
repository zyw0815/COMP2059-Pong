package org.comp2059.pong;

import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.border.LineBorder;

/**
 * Displays the two scores reported by its own table.
 */
public class ScorePanel extends JPanel implements Customization {
        private final JLabel playerScoreLeft, playerScoreRight;

        /**
         * Creates a score display with both scores set to zero.
         */
        public ScorePanel(){
            setBackground(sPanel);
            setLayout(new GridLayout(1, 9, 1, 1));
            setBorder(new LineBorder(sBorder, borderSize));
            JSeparator space = new JSeparator();
            space.setVisible(false);
            JLabel playerLeft = new JLabel("Player 1: ");
            JLabel playerRight = new JLabel("Player 2: ");
            playerScoreLeft = new JLabel("0");
            playerScoreRight = new JLabel("0");
            playerLeft.setForeground(labelText);
            playerRight.setForeground(labelText);
            playerScoreLeft.setForeground(scoreText);
            playerScoreRight.setForeground(scoreText);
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
