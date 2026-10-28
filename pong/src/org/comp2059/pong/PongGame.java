package org.comp2059.pong;

public class PongGame {
    public GameFrame window;
    
    public void run(){
        window = new GameFrame();
    }
    public void displayControls(){
        window.displayControls();
    }
    public void close(){
        window.close();
    }
    public void reset(){
        window.reset();
    }
}
