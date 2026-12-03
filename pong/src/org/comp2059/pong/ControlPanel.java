package org.comp2059.pong;

import java.awt.BorderLayout;
import java.awt.Color;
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
public class ControlPanel extends JPanel implements ActionListener {
        private static final int BORDER_WIDTH = 2;
        private static final Color BUTTON_FOREGROUND = Color.BLACK;
        private static final Color BUTTON_BACKGROUND = Color.GREEN;

        /** The table controlled by this panel. */
        private final PongTable table;
        /** Start action bound to this table. */
        private final JButton start;
        /** Reset action bound to this table. */
        private final JButton reset;
        /** Whether the first-start layout has been performed. */
        private boolean initialized;
        /**
         * Creates the controls for one table.
         *
         * @param table the table controlled by these buttons
         */
        public ControlPanel(PongTable table){
            this.table = Objects.requireNonNull(table, "table");
            setLayout(new GridLayout(0, 3, 140, 0));
            setBackground(Color.DARK_GRAY);
            setBorder(new LineBorder(Color.BLACK, BORDER_WIDTH));
            start = new JButton("Start Game"); 
            reset = new JButton("Reset");
                start.setForeground(BUTTON_FOREGROUND);
                reset.setForeground(BUTTON_FOREGROUND);
                start.setBackground(BUTTON_BACKGROUND);
                reset.setBackground(BUTTON_BACKGROUND);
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
