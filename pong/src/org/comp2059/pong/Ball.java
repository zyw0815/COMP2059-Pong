package org.comp2059.pong;

import java.awt.Point;
import java.awt.Rectangle;

/** Owns the ball centre, velocity and contact state within one playfield. */
public class Ball {
    private static final int AXIS_LIMIT = 6;
    // Bounds successive zero-time contacts in crowded or unsupported layouts.
    private static final int MAX_CONTACTS_PER_TICK = 8;

    private double initialX;
    private double initialY;
    private double initialXSpeed;
    private double initialYSpeed;
    private int initialRadius;
    private double xCenter;
    private double yCenter;
    private double xSpeed;
    private double ySpeed;
    private int radius;
    private final PlayfieldBounds playfield;
    private ScoringLine pendingMiss;
    private boolean paddleSavedBallAtLine;

    enum ScoringLine {
        LEFT, RIGHT
    }

    /**
     * Creates the stationary placeholder ball used before the table's first reset.
     */
    public Ball(){
        playfield = PlayfieldBounds.UNINITIALIZED;
        xCenter = -1;
        yCenter = -1;
        xSpeed = 0;
        ySpeed = 0;
        radius = 1;
        saveInitialState();
    }
    /**
     * Creates a ball at the whole-pixel centre of its owning table's playfield.
     * With an odd span, the midpoint is rounded towards the left or top edge.
     *
     * @param playfield the non-null bounds of the owning table
     * @param r ball radius in pixels
     * @param xMove initial horizontal velocity
     * @param yMove initial vertical velocity
     */
    public Ball(PlayfieldBounds playfield, int r, int xMove, int yMove){
        this.playfield = playfield;
        xCenter = wholePixelMidpoint(playfield.left, playfield.right);
        yCenter = wholePixelMidpoint(playfield.top, playfield.bottom);
        xSpeed = xMove;
        ySpeed = yMove;
        radius = r;
        saveInitialState();
    }
    private static double wholePixelMidpoint(int minimum, int maximum){
        long halfSpan = ((long) maximum - minimum) / 2;
        return minimum + (double) halfSpan;
    }

    /**
     * Returns the whole-pixel rectangle enclosing this ball.
     *
     * @return a drawing rectangle independent of the ball
     */
    public Rectangle getAsRectangle(){
        return new Rectangle(centreX() - radius, centreY() - radius, 2 * radius, 2 * radius);
    }
    /**
     * Reports the sign of horizontal velocity without changing its magnitude.
     * @return -1 for left, 1 for right, or 0 when stationary on this axis
     */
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
    /**
     * Reports the sign of vertical velocity without changing its magnitude.
     * @return -1 for up, 1 for down, or 0 when stationary on this axis
     */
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
    /**
     * Returns the centre truncated to whole-pixel drawing coordinates.
     *
     * @return a point independent of the ball
     */
    public Point getLocation(){
        return new Point(centreX(), centreY());
    }

    int centreX(){
        return (int) xCenter;
    }

    int centreY(){
        return (int) yCenter;
    }
    /** Returns the ball radius in pixels.
     * @return the ball radius in pixels
     */
    int getRadius(){
        return radius;
    }
    /**
     * Sets velocity components; movement applies the per-axis limit.
     * @param x horizontal pixels per tick
     * @param y vertical pixels per tick
     */
    public void setSpeed(int x, int y){
        xSpeed = x;
        ySpeed = y;
    }
    /**
     * Places the centre directly and clears pending scoring-line state.
     * @param x horizontal centre coordinate
     * @param y vertical centre coordinate
     */
    public void setLocation(int x, int y){
        xCenter = x;
        yCenter = y;
        pendingMiss = null;
        paddleSavedBallAtLine = false;
    }
    /** Restores the construction position, velocity and radius, clearing pending scoring. */
    public void reset(){
        xCenter = initialX;
        yCenter = initialY;
        xSpeed = initialXSpeed;
        ySpeed = initialYSpeed;
        radius = initialRadius;
        pendingMiss = null;
        paddleSavedBallAtLine = false;
    }
    /** Sets both velocity components to zero without moving the centre. */
    public void stop(){
        xSpeed = 0;
        ySpeed = 0;
    }
    private void saveInitialState(){
        initialX = xCenter;
        initialY = yCenter;
        initialXSpeed = xSpeed;
        initialYSpeed = ySpeed;
        initialRadius  = radius;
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
    private void capLegacyServeSpeed(){
        // Preserve the old positive-only cap; the removed random additions were always zero.
        int max = 10;
        if (xSpeed > max){
            xSpeed = max;
        }
        if (ySpeed > max){
            ySpeed = max;
        }
    }
    /**
     * Independently chooses each velocity sign and retains the legacy positive cap of ten.
     * Normal six-pixel serves keep their component magnitudes.
     */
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
        capLegacyServeSpeed();
    }
    /**
     * Clamps each velocity component to the range {@code [-6, 6]} without
     * moving the ball. Signs and components already within the limit,
     * including zero, are preserved.
     */
    public void speedLimitCheck(){
        if (xSpeed > AXIS_LIMIT){
            xSpeed = AXIS_LIMIT;
        } else if (xSpeed < -AXIS_LIMIT){
            xSpeed = -AXIS_LIMIT;
        }
        if (ySpeed > AXIS_LIMIT){
            ySpeed = AXIS_LIMIT;
        } else if (ySpeed < -AXIS_LIMIT){
            ySpeed = -AXIS_LIMIT;
        }
    }
    /**
     * Separates an overlapping ball from the paddle and reflects an
     * approaching velocity about the contact normal.
     *
     * @param p the paddle to check
     */
    public void collisionPaddle(Paddle p){
        BallContact contact = paddleOverlap(p);
        if (contact != null){
            reflect(contact);
            xCenter += contact.normalX * contact.depth;
            yCenter += contact.normalY * contact.depth;
        }
    }
    /**
     * Clears a horizontal wall contact when there is room for the ball.
     * An approaching ball reverses its vertical velocity.
     */
    public void collisionBoundaryHorizontal(){
        double top = playfield.top + (double) radius;
        double bottom = playfield.bottom - (double) radius;
        if (top >= bottom || (yCenter > top && yCenter < bottom)){
            return;
        }
        boolean atTop = yCenter <= top;
        if (atTop ? ySpeed < 0 : ySpeed > 0){
            ySpeed = -ySpeed;
        }
        yCenter = atTop ? Math.nextUp(top) : Math.nextDown(bottom);
    }

    /**
     * Advances the ball through one table tick. A miss reached during this
     * movement is reported at the beginning of the next tick.
     *
     * @param left the left paddle
     * @param right the right paddle
     * @return the line of a miss to score now, or null if no point is due
     */
    ScoringLine advanceTick(Paddle left, Paddle right){
        if (pendingMiss != null){
            return pendingMiss;
        }
        if (playfield.bottom - (double) playfield.top <= 2.0 * radius){
            return null;
        }

        speedLimitCheck();
        double remaining = 1;
        for (int count = 0; count < MAX_CONTACTS_PER_TICK && remaining > BallContact.EPSILON; count++){
            ScoringLine lineAtStart = prepareScoringLine();

            BallContact leftContact = paddleContact(left, remaining);
            BallContact rightContact = paddleContact(right, remaining);
            BallContact wall = wallContact(remaining);
            if (count == 0 && missedAtLine(lineAtStart, leftContact, rightContact)){
                return lineAtStart;
            }
            double contactTime = Math.min(timeOf(wall), Math.min(timeOf(leftContact), timeOf(rightContact)));
            double lineTime = timeToNewMiss(lineAtStart);
            // A valid paddle rebound takes priority over a simultaneous crossing.
            if (crossesUnprotectedLine(lineTime, contactTime, remaining, leftContact, rightContact)){
                pendingMiss = xSpeed < 0 ? ScoringLine.LEFT : ScoringLine.RIGHT;
                translate(remaining);
                return null;
            }
            if (contactTime > remaining){
                translate(remaining);
                return null;
            }

            translate(contactTime);
            remaining = resolveContactsAt(contactTime, remaining - contactTime, leftContact, rightContact, wall);
            speedLimitCheck();
        }
        return null;
    }

    private ScoringLine prepareScoringLine(){
        ScoringLine line = scoringLineAtPosition();
        if (line == null || movingOutAcrossScoringLine()){
            paddleSavedBallAtLine = false;
        }
        return line;
    }

    private double timeToNewMiss(ScoringLine lineAtStart){
        return lineAtStart != null ? Double.POSITIVE_INFINITY : timeToScoringLine();
    }

    private boolean missedAtLine(ScoringLine line, BallContact left, BallContact right){
        return line != null && !paddleSavedBallAtLine && paddlesMissAt(left, right, 0);
    }

    private boolean crossesUnprotectedLine(double lineTime, double contactTime, double remaining,
                                            BallContact left, BallContact right){
        return lineTime <= remaining && lineTime <= contactTime + BallContact.EPSILON
                && paddlesMissAt(left, right, lineTime);
    }

    private boolean paddlesMissAt(BallContact left, BallContact right, double time){
        return paddleMissesAt(left, time) && paddleMissesAt(right, time);
    }

    private double resolveContactsAt(double time, double remaining,
                                     BallContact left, BallContact right, BallContact wall){
        boolean hitLeft = atTime(left, time);
        boolean hitRight = atTime(right, time);
        boolean hitWall = atTime(wall, time);
        boolean saved = hitLeft && reflect(left);
        if (hitRight){
            saved |= reflect(right);
        }
        if (hitWall){
            reflect(wall);
            if (hitLeft && approaching(left)){
                redirectBetweenContacts(wall, left);
            }
            if (hitRight && approaching(right)){
                redirectBetweenContacts(wall, right);
            }
        }
        if (saved && collidesWithBoundaryVertical() && !movingOutAcrossScoringLine()){
            paddleSavedBallAtLine = true;
        }

        // Separation consumes the same budget as travel.
        if (hitWall){
            remaining = separateWithinTick(wall, remaining);
        }
        if (hitLeft){
            remaining = separateWithinTick(left, remaining);
        }
        if (hitRight){
            remaining = separateWithinTick(right, remaining);
        }
        return remaining;
    }

    private void redirectBetweenContacts(BallContact wall, BallContact paddle){
        // Opposing flat surfaces leave only motion parallel to the wall.
        if (paddle.normalX == 0){
            ySpeed = 0;
            return;
        }

        // The sum of the outward normals points away from both surfaces.
        double outwardX = paddle.normalX;
        double outwardY = wall.normalY + paddle.normalY;
        double scale = Math.hypot(xSpeed, ySpeed) / Math.hypot(outwardX, outwardY);
        xSpeed = outwardX * scale;
        ySpeed = outwardY * scale;
    }

    private BallContact paddleOverlap(Paddle paddle){
        double centre = (playfield.left + (double) playfield.right) / 2;
        int fieldDirection = paddle.getCenterX() <= centre ? 1 : -1;
        return BallContact.paddleOverlap(xCenter, yCenter, radius, paddle, fieldDirection);
    }

    private BallContact paddleContact(Paddle paddle, double remaining){
        BallContact overlap = paddleOverlap(paddle);
        return overlap != null ? overlap
                : BallContact.sweptPaddle(xCenter, yCenter, xSpeed, ySpeed, radius, paddle, remaining);
    }

    private BallContact wallContact(double remaining){
        double top = playfield.top + (double) radius;
        double bottom = playfield.bottom - (double) radius;
        if (yCenter < top - BallContact.EPSILON){
            return new BallContact(0, 0, 1, top - yCenter);
        }
        if (yCenter > bottom + BallContact.EPSILON){
            return new BallContact(0, 0, -1, yCenter - bottom);
        }
        if (ySpeed != 0){
            double plane = ySpeed < 0 ? top : bottom;
            double time = (plane - yCenter) / ySpeed;
            if (time >= -BallContact.EPSILON && time <= remaining){
                return new BallContact(Math.max(0, time), 0, ySpeed < 0 ? 1 : -1, 0);
            }
        }
        return null;
    }

    private double timeToScoringLine(){
        if (xSpeed > 0){
            return (playfield.right - (double) radius - xCenter) / xSpeed;
        }
        if (xSpeed < 0){
            return (playfield.left + (double) radius - xCenter) / xSpeed;
        }
        return Double.POSITIVE_INFINITY;
    }

    private boolean movingOutAcrossScoringLine(){
        return (xSpeed < 0 && xCenter - radius <= playfield.left)
                || (xSpeed > 0 && xCenter + radius >= playfield.right);
    }

    private void translate(double duration){
        xCenter += xSpeed * duration;
        yCenter += ySpeed * duration;
    }

    private double separateWithinTick(BallContact contact, double remaining){
        if (contact.depth == 0){
            return remaining;
        }
        // Charge separation to the same tick as travel, at no more than six
        // pixels on either axis for a full tick.
        double axisComponent = Math.max(Math.abs(contact.normalX), Math.abs(contact.normalY));
        double duration = contact.depth * axisComponent / AXIS_LIMIT;
        double used = Math.min(remaining, duration);
        double distance = contact.depth * used / duration;
        xCenter += contact.normalX * distance;
        yCenter += contact.normalY * distance;
        return remaining - used;
    }

    private static double timeOf(BallContact contact){
        return contact == null ? Double.POSITIVE_INFINITY : contact.time;
    }

    private static boolean atTime(BallContact contact, double time){
        return contact != null && Math.abs(contact.time - time) <= BallContact.EPSILON;
    }

    private boolean paddleMissesAt(BallContact contact, double time){
        return !atTime(contact, time) || !approaching(contact);
    }

    private boolean approaching(BallContact contact){
        return xSpeed * contact.normalX + ySpeed * contact.normalY < -BallContact.EPSILON;
    }

    private boolean reflect(BallContact contact){
        double normalSpeed = xSpeed * contact.normalX + ySpeed * contact.normalY;
        if (normalSpeed >= -BallContact.EPSILON){
            return false;
        }
        xSpeed -= 2 * normalSpeed * contact.normalX;
        ySpeed -= 2 * normalSpeed * contact.normalY;
        return true;
    }
    /**
     * Checks whether the drawn circle overlaps a paddle.
     *
     * @param p the paddle to check
     * @return whether the drawn circle overlaps the paddle
     */
    public boolean collidesWithPaddle(Paddle p){
        return paddleOverlap(p) != null;
    }
    /**
     * Checks the top and bottom walls of this ball's playfield.
     *
     * @return whether the ball touches or extends beyond either wall
     */
    public boolean collidesWithBoundaryHorizontal(){
        return yCenter + radius >= playfield.bottom || yCenter - radius <= playfield.top;
    }
    /**
     * Checks the left and right scoring lines of this ball's playfield.
     *
     * @return whether the ball touches or extends beyond either scoring line
     */
    public boolean collidesWithBoundaryVertical(){
        return scoringLineAtPosition() != null;
    }

    ScoringLine scoringLineAtPosition(){
        if (xCenter - radius <= playfield.left){
            return ScoringLine.LEFT;
        }
        if (xCenter + radius >= playfield.right){
            return ScoringLine.RIGHT;
        }
        return null;
    }

}
