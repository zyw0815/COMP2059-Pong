package org.comp2059.pong;

public class PongGame {
    public GameFrame window;
    
    public void run(){
        window = new GameFrame();
    }
    public void displayControls(){
        window.displayControls();
    }
    /**
     * Closes the running window and releases its game timer and held controls.
     * Call this method on the event-dispatch thread after {@link #run()}.
     */
    public void close(){
        window.close();
    }
    public void reset(){
        window.reset();
    }
}
