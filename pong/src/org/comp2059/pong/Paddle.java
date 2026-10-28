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
      public void move(int distance){
          if (enabled){
              //Would Exceed Bottom Bound
              if (y + height + distance >= tableBottom){
                  y = tableBottom - height;
              }
              else if (y + distance <= tableTop){
                  y = tableTop;
              }
              else{
                  y += distance;
              }
          }
      }
      public void moveUp(){
        int tableHeight = tableBottom - tableTop;
        int step = -tableHeight/paddleStep;

        move(step);
      }
      public void moveDown(){
        int tableHeight = tableBottom - tableTop;
        int step = tableHeight/paddleStep;

        move(step);      
      }
      public void draw(Graphics g){
        g.setColor(paddleColor);
        g.fillRect(x, y, width, height);
      }    
}
