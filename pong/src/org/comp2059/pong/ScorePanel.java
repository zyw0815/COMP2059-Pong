package org.comp2059.pong;

import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.border.LineBorder;

public class ScorePanel extends JPanel implements Customization {
        private static JLabel playerLeft, playerRight, playerScoreLeft, playerScoreRight;
        public ScorePanel(){
            setBackground(sPanel);
            setLayout(new GridLayout(1, 9, 1, 1));
            setBorder(new LineBorder(sBorder, borderSize));
            JSeparator space = new JSeparator();
            space.setVisible(false);
            playerLeft = new JLabel("Player 1: ");
            playerRight = new JLabel("Player 2: ");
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
        public static void updateScore(){
            playerScoreLeft.setText(Integer.toString(GameFrame.getPongTable().getScoreLeft()));
            playerScoreRight.setText(Integer.toString(GameFrame.getPongTable().getScoreRight()));
        }
}
