package org.comp2059.pong;

import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.LineBorder;

public class PongTable extends JPanel implements ActionListener, KeyListener, Customization{
    private static final int PLAYFIELD_INSET = 3;
    private static final int PADDLE_EDGE_GAP = 2;
    private static final int PADDLE_WIDTH = 10;
    private static final int PADDLE_HEIGHT = 110;

        private ArrayList<Paddle> p = new ArrayList<Paddle>();
        private Ball b = new Ball();
        private boolean p1UpPress, p1DownPress, p2UpPress, p2DownPress;
        private static boolean userRight = true;
        private static boolean userLeft = true;
        private int playerScoreLeft, playerScoreRight;
    private Timer clock;
    private int timerTick = 10;

    public PongTable(){
        setFocusable(true);
        setBackground(pTable); 
        setBorder(new LineBorder(pBorder, borderSize));
        p.add(0, new Paddle());
        p.add(1, new Paddle());
        clock = new Timer(timerTick, this);
        addKeyListener(this);
    }
    public void startGame(){
        p.get(0).setEnabled(true);
        p.get(1).setEnabled(true);
        grabFocus();
        clock.start();
    }   

    /**
     * Stops this table's timer and releases held controls before Swing removes
     * its peer, including when the containing window is disposed.
     * Ball position and scores are preserved. If the table is reused,
     * {@link #startGame()} enables its paddles and starts its timer again.
     * As with other Swing hierarchy changes, call this method on the
     * event-dispatch thread.
     */
    @Override
    public void removeNotify(){
        clock.stop();
        resetKeys();
        for (Paddle paddle : p){
            paddle.setEnabled(false);
        }
        super.removeNotify();
    }

    /**
     * Resets a laid-out table to its starting state. Both paddles are centred
     * vertically inside the playable bounds, and the ball starts at the field
     * centre. Scores and held keys are cleared, and the timer is stopped.
     */
    public final void resetGame(){
        int right = getWidth() - PLAYFIELD_INSET;
        int bottom = getHeight() - PLAYFIELD_INSET;
        resetBounds(right, bottom);
        resetKeys();
        resetScore();
        resetPaddles(right, bottom);
        resetBalls();
        resetTimer();
        repaint();
    }
    private void resetBounds(int right, int bottom){
        Ball.setTableBounds(PLAYFIELD_INSET, right, PLAYFIELD_INSET, bottom);
        Paddle.setTableBounds(PLAYFIELD_INSET, right, PLAYFIELD_INSET, bottom);
    }
    private void resetKeys(){
        p1UpPress = false;
        p1DownPress = false;
        p2UpPress = false;
        p2DownPress = false;             
    }
    private void resetScore(){
        playerScoreLeft = 0;
        playerScoreRight = 0;
    }
    private void resetPaddles(int right, int bottom){
        if (userLeft){
            p.set(0, new Paddle());
        }
        if (userRight){
            p.set(1, new Paddle());
        }
        int top = PLAYFIELD_INSET + (bottom - PLAYFIELD_INSET - PADDLE_HEIGHT) / 2;
        int leftX = PLAYFIELD_INSET + PADDLE_EDGE_GAP;
        int rightX = right - PADDLE_EDGE_GAP - PADDLE_WIDTH;

        p.get(0).setEnabled(true);
        p.get(0).setBounds(leftX, top, PADDLE_WIDTH, PADDLE_HEIGHT);
        p.get(1).setEnabled(true);
        p.get(1).setBounds(rightX, top, PADDLE_WIDTH, PADDLE_HEIGHT);
    }    
    private void resetBalls(){
        b = new Ball(ballRadius, 6, 6);
        b.randomizeStartDirection();
    }
    private void resetTimer(){
        clock.stop();
        clock.setInitialDelay(0);            
    }
    public int getScoreLeft(){
        return playerScoreLeft;
    }
    public int getScoreRight(){
        return playerScoreRight;
    }
    public Ball getBall(){
        return b;
    }
        @Override 
        public void paintComponent(Graphics canvas){
              super.paintComponent(canvas);
              for(Paddle e: p){
                  e.draw(canvas);
              }
              b.draw(canvas);
        }
        public void keyTyped(KeyEvent e){            
            switch (e.getKeyCode()){
                case p1Up:      if(userLeft) {    p.get(0).moveUp();      }       break;
                case p1Down:    if(userLeft) {    p.get(0).moveDown();    }       break;   
                case p2Up:      if(userRight){    p.get(1).moveUp();      }       break;
                case p2Down:    if(userRight){    p.get(1).moveDown();    }       break;                     
            }
        }
        public void keyReleased(KeyEvent e){
            switch(e.getKeyCode()){
                case p1Up:      p1UpPress   = false; break;
                case p1Down:    p1DownPress = false; break;
                case p2Up:      p2UpPress   = false; break;
                case p2Down:    p2DownPress = false; break;
            }              
        }
        public void keyPressed(KeyEvent e){
            switch(e.getKeyCode()){
                case p1Up:      p1UpPress   = true; break;
                case p1Down:    p1DownPress = true; break;
                case p2Up:      p2UpPress   = true; break;
                case p2Down:    p2DownPress = true; break;
            }          
            keyAction();
        }
        public void keyAction(){
            if (p1UpPress && userLeft){
                p.get(0).moveUp();              
            }
            if (p1DownPress && userLeft){
                p.get(0).moveDown();               
            }
            if (p2UpPress && userRight){
                p.get(1).moveUp();              
            }
            if (p2DownPress && userRight){
                p.get(1).moveDown();               
            }
            repaint();
        }
        public void actionPerformed(ActionEvent e){
            ballAction();
            repaint();
        }
        public void ballAction(){
            b.collisionBoundaryHorizontal();
            b.collisionPaddle(p.get(0));
            b.collisionPaddle(p.get(1));
            if (b.collidesWithBoundaryVertical()){
                scoreSequence();
            }
            b.move();
        }
        public void scoreSequence(){
            clock.setInitialDelay(pTableTimerDelay);
            clock.restart();
            if (b.getDirectionX() == 1){
                playerScoreLeft++;
            }
            else{
                playerScoreRight++;
            } 
            ScorePanel.updateScore();
            resetBalls();
        }
}
