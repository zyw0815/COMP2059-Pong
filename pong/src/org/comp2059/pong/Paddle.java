package org.comp2059.pong;

import java.awt.Graphics;
import java.awt.Rectangle;

public class Paddle extends Rectangle implements Customization{
      private static int tableLeft, tableRight, tableTop, tableBottom;
      private static int WIDTH = 10, HEIGHT = 110;
      private boolean enabled;
      public Paddle(){
          super.setSize(WIDTH, HEIGHT);
          super.setLocation(-WIDTH, -HEIGHT);
          enabled = true;
      }
      public Paddle(int width, int height, int xLoc, int yLoc){
          super.setSize(width, height);
          super.setLocation(xLoc, yLoc);
          enabled = true;
      }
      @Override
      public void setLocation(int xLoc, int yLoc){
          x = xLoc;
          y = yLoc;
      }
      public static void setSizePaddle(int w, int h){
          WIDTH = w;
          HEIGHT = h;
    }
      public static void setTableBounds(int left, int right, int top, int bottom){
        tableLeft = left;
        tableRight = right;
        tableTop = top;
        tableBottom = bottom;
      }
      public void setEnabled(boolean b){
          enabled = b;
      }
      /**
       * Moves an enabled paddle within the vertical playfield bounds.
       * If its height exceeds the field, its top edge stays at the upper
       * boundary. A disabled paddle keeps its current position.
       *
       * @param distance the requested vertical displacement in pixels
       */
      public void move(int distance){
          if (enabled){
              int lowestTop = Math.max(tableTop, tableBottom - height);
              y = Math.max(tableTop, Math.min(y + distance, lowestTop));
          }
      }
      /**
       * Moves up by the whole-pixel field step, using at least one pixel
       * when space remains. Disabled paddles do not move.
       */
      public void moveUp(){
        int tableHeight = tableBottom - tableTop;
        int step = Math.max(1, tableHeight/paddleStep);

        move(-step);
      }
      /**
       * Moves down by the whole-pixel field step, using at least one pixel
       * when space remains. Disabled paddles do not move.
       */
      public void moveDown(){
        int tableHeight = tableBottom - tableTop;
        int step = Math.max(1, tableHeight/paddleStep);

        move(step);
      }
      public void draw(Graphics g){
        g.setColor(paddleColor);
        g.fillRect(x, y, width, height);
      }    
}
