package org.comp2059.pong;

import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;

public class Ball implements Customization{
        private double ixC, iyC, ixS, iyS, ixA, iyA;
        private int ir;
        private double xCenter, yCenter;
        private double xSpeed, ySpeed;
        private double xAccel, yAccel;
        private int radius;
        private static int tableTop, tableBottom, tableLeft, tableRight;
        public Ball(){
            xCenter = -1;
            yCenter = -1;
            xSpeed = 0;
            ySpeed = 0;
            xAccel = 0;
            yAccel = 0;
            radius = 1;
            setStateAsInit();
        }
        /**
         * Creates a ball at the whole-pixel centre of the configured playfield.
         * With an odd span, the midpoint is rounded towards the left or top edge.
         *
         * @param r ball radius in pixels
         * @param xMove initial horizontal velocity
         * @param yMove initial vertical velocity
         */
        public Ball(int r, int xMove, int yMove){
            xCenter = tableLeft + ((long) tableRight - tableLeft) / 2;
            yCenter = tableTop + ((long) tableBottom - tableTop) / 2;
            xSpeed = xMove;
            ySpeed = yMove;
            xAccel = 0;
            yAccel = 0;
            radius = r;
            setStateAsInit();        
        }
        public Rectangle getAsRectangle(){
            Rectangle semicircle = new Rectangle();
            semicircle.setSize(2*radius, 2*radius);
            semicircle.setLocation((int)xCenter - radius, (int)yCenter - radius);
            return semicircle;
        }
        public int getDirectionX(){          
            if (xSpeed < 0){
                return -1;
            }     
            else if (xSpeed > 0){
                return 1;
            }
            else{
                return 0;
            }        
        }
        public int getDirectionY(){
            if (ySpeed < 0){
                return -1;
            }          
            else if (ySpeed > 0){
                return 1;
            }
            else{
                return 0;
            }
        }
        public Point getLocation(){
            return new Point((int)xCenter, (int)yCenter);
        }
        public static void setTableBounds(int tblLeft, int tblRight, int tblTop, int tblBottom){
            tableLeft = tblLeft;
            tableRight = tblRight;
            tableTop = tblTop;
            tableBottom = tblBottom;
        }
        public void reverseDirection(){
            xSpeed *= -1;
            ySpeed *= -1;
        }
        public void setSpeed(int x, int y){
            xSpeed = x;
            ySpeed = y;
        }
        public void setLocation(int x, int y){
            xCenter = x;
            yCenter = y;
        }
        public void reset(){
            xCenter = ixC;
            yCenter = iyC;
            xSpeed = ixS;
            ySpeed = iyS;
            xAccel = ixA;
            yAccel = iyA;
            radius = ir;
        }
        public void stop(){
            xSpeed = 0;
            ySpeed = 0;
        }
        private void setStateAsInit(){
            ixC = xCenter;
            iyC = yCenter;
            ixS = xSpeed;
            iyS = ySpeed;
            ixA = xAccel;
            iyA = yAccel;
            ir  = radius;
        }
        /**
         * Limits each velocity component to six pixels in either direction,
         * then advances the centre once. A zero component leaves that axis still.
         */
        public void move(){ 
            speedLimitCheck();
            xCenter += xSpeed;
            yCenter += ySpeed;
        }
        private void randomSpeedChange(){
              xSpeed += getDirectionX() * (int)(Math.random() * 1);
              ySpeed += getDirectionY() * (int)(Math.random() * 1);
              int max = 10;
              if (xSpeed > max){
                  xSpeed = max;
              }
              if (ySpeed > max){
                  ySpeed = max;
              }
        }
        public void randomizeStartDirection(){
                int xRand = 1;
                int yRand = 1;
                if (Math.random() < .5){
                    xRand = -1;
                }
                if (Math.random() < .5){
                    yRand = -1;
                }
                xSpeed = xSpeed * xRand;
                ySpeed = ySpeed * yRand;
                randomSpeedChange();
          }   
        /**
         * Clamps each velocity component to the range {@code [-6, 6]} without
         * moving the ball. Signs and components already within the limit,
         * including zero, are preserved.
         */
        public void speedLimitCheck(){
              int max = 6;
              if (xSpeed > max){
                  xSpeed = max;
              } else if (xSpeed < -max){
                  xSpeed = -max;
              }
              if (ySpeed > max){
                  ySpeed = max;
              } else if (ySpeed < -max){
                  ySpeed = -max;
              }
        }
        public void collisionPaddle(Paddle p){
            if (collidesWithPaddle(p)){
                randomSpeedChange();
                xSpeed *= -1;
                do{
                  move();
                }while (collidesWithPaddle(p));
            }
        }
        public void collisionBoundaryHorizontal(){
          if (collidesWithBoundaryHorizontal()){
                ySpeed *= -1;
                do{
                  move();
                }while (collidesWithBoundaryHorizontal());
            }
        }
        public void collisionBoundaryVertical(){
            if (collidesWithBoundaryVertical()){
                reset();
                randomizeStartDirection();
            }                  
        }
        public boolean collidesWithPaddle(Paddle p){            
            //Intersects
            if (getAsRectangle().intersects(p)){
                return true;
            }
                return false;
        }
        public boolean collidesWithBoundaryHorizontal(){
            if ((yCenter + radius >= tableBottom) || (yCenter - radius <= tableTop)){
                return true;
            }
                return false;
        }
        public boolean collidesWithBoundaryVertical(){
            if ((xCenter - radius <= tableLeft) || (xCenter + radius >= tableRight)){
                return true;
            }
                return false;
        }
        public void draw(Graphics g){
            int xCorner = (int)xCenter - radius;
            int yCorner = (int)yCenter - radius;
            g.setColor(ballColor);            
            g.fillOval(xCorner, yCorner, 2*radius, 2*radius);
      }
}
