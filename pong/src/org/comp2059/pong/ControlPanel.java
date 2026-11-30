package org.comp2059.pong;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Objects;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

/**
 * Start and Reset buttons for one Swing table.
 */
public class ControlPanel extends JPanel implements ActionListener, Customization {
        private final PongTable table;
        private JButton start;
        private JButton reset;
        private boolean initialized = false;
        /**
         * Creates the controls for one table.
         *
         * @param table the table controlled by these buttons
         */
        public ControlPanel(PongTable table){
            this.table = Objects.requireNonNull(table, "table");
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
        /**
         * Starts this panel's table, initializing it on the first start.
         * Call on the Swing event-dispatch thread.
         */
        public void startClick(){
            if (!initialized){
                table.resetGame();
                initialized = true;
            }
            table.startGame();
            start.setEnabled(false);
            reset.setEnabled(true);
        }
        /**
         * Resets this panel's table and enables the Start button.
         * Call on the Swing event-dispatch thread.
         */
        public void resetClick(){
            table.resetGame();
            start.setEnabled(true);
            reset.setEnabled(false);
        }
}
