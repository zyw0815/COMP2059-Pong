package org.comp2059.pong;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

public class ControlPanel extends JPanel implements ActionListener, Customization {
        private JButton start;
        private JButton reset;
        private boolean initialized = false;
        public ControlPanel(){
            setLayout(new GridLayout(0, 3, 140, 0));
            setBackground(cPanel);
            setBorder(new LineBorder(cBorder, borderSize));
            start = new JButton("Start Game"); 
            reset = new JButton("Reset");
                start.setForeground(buttonForeground);
                reset.setForeground(buttonForeground);
                start.setBackground(buttonBackground);
                reset.setBackground(buttonBackground);
            reset.setEnabled(false);
            start.addActionListener(this); 
            reset.addActionListener(this);
            add(start, BorderLayout.WEST);
            add(reset, BorderLayout.EAST);
        }
        public void actionPerformed(ActionEvent e){
            if (e.getSource() == start){
                startClick();
            }
            else if (e.getSource() == reset){
                resetClick();
            }
        }
        public void startClick(){
            if (!initialized){
                GameFrame.getPongTable().resetGame();
                initialized = true;
            }
            GameFrame.getPongTable().startGame();
            start.setEnabled(false);
            reset.setEnabled(true);
        }
        public void resetClick(){
            GameFrame.getPongTable().resetGame();
            ScorePanel.updateScore();
            start.setEnabled(true);
            reset.setEnabled(false);
        }
}
