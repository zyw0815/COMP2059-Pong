package org.comp2059.pong;

import java.awt.Point;
import java.util.function.IntToDoubleFunction;

/** Owns the ball centre, velocity and contact state within one playfield. */
public class Ball {
    private static final int AXIS_LIMIT = 6;
    // Bounds successive zero-time contacts in crowded or unsupported layouts.
    private static final int MAX_CONTACTS_PER_TICK = 8;

    private double xCenter;
    private double yCenter;
    private double xSpeed;
    private double ySpeed;
    private double rallySpeedIncrement;
    private double rallySpeedCap;
    private double flightMultiplier = 1;
    private int flightOwner = -1;
    private long flightNanos;
    private final int radius;
    private final PlayfieldBounds playfield;
    private ScoringLine pendingMiss;
    private boolean paddleSavedBallAtLine;
    private final ImpactHistory impacts = new ImpactHistory();

    /** Identifies the scoring line reached by a missed ball. */
    enum ScoringLine {
        /** Left scoring line, reached by a miss at the left paddle. */
        LEFT,
        /** Right scoring line, reached by a miss at the right paddle. */
        RIGHT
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
    }
    private static double wholePixelMidpoint(int minimum, int maximum){
        long halfSpan = ((long) maximum - minimum) / 2;
        return minimum + (double) halfSpan;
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

    /**
     * Returns horizontal velocity used by the next ball tick.
     * @return signed pixels per tick; positive means right
     */
    double velocityX() { return xSpeed; }

    /**
     * Returns vertical velocity used by the next ball tick.
     * @return signed pixels per tick; positive means down
     */
    double velocityY() { return ySpeed; }

    /**
     * Returns the speed scaling applied to the current flight.
     * @return 1 for ordinary flight, 1.5 for Fast or 0.5 for Slow
     */
    double flightScale() { return flightMultiplier; }

    /**
     * Returns the horizontal drawing coordinate of the centre.
     * @return centre X truncated to whole pixels
     */
    int centreX(){
        return (int) xCenter;
    }

    /**
     * Returns the vertical drawing coordinate of the centre.
     * @return centre Y truncated to whole pixels
     */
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
     * Sets velocity components; movement applies this ball's configured speed limit.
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
    /**
     * Configures live-rally acceleration and applies the current magnitude cap.
     * @param increment ordinary speed added after each paddle return, in pixels per tick
     * @param cap ordinary speed-magnitude ceiling in pixels per tick; a non-positive
     *        value retains the legacy per-axis limit
     */
    void configureRallySpeed(double increment, double cap) {
        rallySpeedIncrement = increment;
        rallySpeedCap = cap;
        speedLimitCheck();
    }

    private void setMagnitude(double magnitude) {
        double speed = Math.hypot(xSpeed, ySpeed);
        if (speed > BallContact.EPSILON) {
            xSpeed *= magnitude / speed;
            ySpeed *= magnitude / speed;
        }
    }

    private void accelerateAfterPaddle() {
        if (rallySpeedCap > 0) {
            double ordinarySpeed = Math.hypot(xSpeed, ySpeed) / flightMultiplier;
            setMagnitude(Math.min(rallySpeedCap, ordinarySpeed + rallySpeedIncrement) * flightMultiplier);
        }
    }

    /** Removes in-flight speed scaling, retaining the underlying ordinary speed. */
    void clearFlightEffect() {
        if (flightOwner < 0) return;
        setMagnitude(Math.hypot(xSpeed, ySpeed) / flightMultiplier);
        flightMultiplier = 1;
        flightOwner = -1;
        flightNanos = 0;
    }

    private void advanceFlightClock() {
        if (flightNanos == 0) return;
        flightNanos = Math.max(0, flightNanos - GameSession.TICK_MILLIS * 1_000_000L);
        if (flightNanos == 0) clearFlightEffect();
    }

    private void applyPaddleSpeed(int player, double scale) {
        if (flightOwner >= 0 && flightOwner != player) clearFlightEffect();
        accelerateAfterPaddle();
        if (Math.abs(scale - 1) > BallContact.EPSILON) {
            double ordinarySpeed = Math.hypot(xSpeed, ySpeed) / flightMultiplier;
            flightMultiplier = Math.max(.5, Math.min(1.5, scale));
            flightOwner = player;
            flightNanos = PowerUpEffects.DURATION_NANOS;
            setMagnitude(ordinarySpeed * flightMultiplier);
        }
        speedLimitCheck();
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
     * Applies the current flight magnitude cap without rotating its velocity.
     * Unconfigured controlled balls retain the independent six-pixel component
     * bound used by the low-level movement and geometry checks.
     */
    private void speedLimitCheck(){
        if (rallySpeedCap > 0) {
            double cap = rallySpeedCap * flightMultiplier;
            if (Math.hypot(xSpeed, ySpeed) > cap) setMagnitude(cap);
            return;
        }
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
     * Advances the ball through one table tick. A miss reached during this
     * movement is reported at the beginning of the next tick.
     *
     * @param left the left paddle
     * @param right the right paddle
     */
    void advanceTick(Paddle left, Paddle right){
        advanceTick(left, right, player -> 1, player -> 0);
    }

    /**
     * Advances one tick with paddle charges and motion-dependent deflection.
     * A newly crossed scoring line is retained for the next tick; a pending miss
     * is returned without advancing the ball.
     * @param left left paddle
     * @param right right paddle
     * @param shotMultiplier supplies and consumes the hitting paddle's shot multiplier;
     *        player indices are 0 for left and 1 for right
     * @param paddleVelocity supplies actual vertical paddle velocity in pixels per second,
     *        using the same player indices
     * @return the missed scoring line when due for reporting, or null
     */
    ScoringLine advanceTick(Paddle left, Paddle right, IntToDoubleFunction shotMultiplier,
                           IntToDoubleFunction paddleVelocity){
        if (pendingMiss != null){
            return pendingMiss;
        }
        advanceFlightClock();
        if (playfield.bottom - (double) playfield.top <= 2.0 * radius){
            return null;
        }

        speedLimitCheck();
        double remaining = 1;
        ContactQuery leftQuery = new PaddleContactQuery(left, playfield);
        ContactQuery rightQuery = new PaddleContactQuery(right, playfield);
        ContactQuery wallQuery = new WallContactQuery(playfield);
        for (int count = 0; count < MAX_CONTACTS_PER_TICK && remaining > BallContact.EPSILON; count++){
            ScoringLine lineAtStart = prepareScoringLine();

            ContactQuery.Motion motion = new ContactQuery.Motion(
                    xCenter, yCenter, xSpeed, ySpeed, radius, remaining);
            BallContact leftContact = leftQuery.find(motion);
            BallContact rightContact = rightQuery.find(motion);
            BallContact wall = wallQuery.find(motion);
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
            remaining = resolveContactsAt(contactTime, remaining - contactTime,
                    leftContact, rightContact, wall, shotMultiplier, paddleVelocity);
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
                                     BallContact left, BallContact right, BallContact wall,
                                     IntToDoubleFunction shotMultiplier, IntToDoubleFunction paddleVelocity){
        boolean hitLeft = atTime(left, time);
        boolean hitRight = atTime(right, time);
        boolean hitWall = atTime(wall, time);
        boolean savedLeft = hitLeft && reflect(left, ImpactHistory.Kind.PADDLE);
        boolean savedRight = hitRight && reflect(right, ImpactHistory.Kind.PADDLE);
        boolean saved = savedLeft || savedRight;
        if (hitWall) reflectWallContact(wall, left, right, hitLeft, hitRight);
        if (saved) {
            applySavedPaddleResponse(savedLeft, hitWall, left, right, wall, shotMultiplier, paddleVelocity);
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

    private void applySavedPaddleResponse(boolean savedLeft, boolean hitWall,
                                          BallContact left, BallContact right, BallContact wall,
                                          IntToDoubleFunction shotMultiplier, IntToDoubleFunction paddleVelocity) {
        int player = savedLeft ? 0 : 1;
        applyPaddleSpeed(player, shotMultiplier.applyAsDouble(player));
        applyPaddleMotion(paddleVelocity.applyAsDouble(player), savedLeft ? left : right, hitWall ? wall : null);
    }

    private void applyPaddleMotion(double velocity, BallContact paddle, BallContact wall) {
        double horizontal = xSpeed / flightMultiplier;
        double vertical = ySpeed / flightMultiplier;
        double movement = velocity * GameSession.TICK_MILLIS / 1000.0;
        double adjustedX = PaddleDeflection.horizontal(horizontal, vertical, movement) * flightMultiplier;
        double adjustedY = PaddleDeflection.vertical(horizontal, vertical, movement) * flightMultiplier;
        if (pointsInto(paddle, adjustedX, adjustedY) || pointsInto(wall, adjustedX, adjustedY)) return;
        xSpeed = adjustedX;
        ySpeed = adjustedY;
    }

    private static boolean pointsInto(BallContact contact, double horizontal, double vertical) {
        return contact != null && horizontal * contact.normalX + vertical * contact.normalY < -BallContact.EPSILON;
    }

    private void reflectWallContact(BallContact wall, BallContact left, BallContact right,
                                    boolean hitLeft, boolean hitRight) {
        reflect(wall, ImpactHistory.Kind.WALL);
        if (hitLeft && approaching(left)) redirectBetweenContacts(wall, left);
        if (hitRight && approaching(right)) redirectBetweenContacts(wall, right);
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

    private boolean reflect(BallContact contact, ImpactHistory.Kind kind){
        double normalSpeed = xSpeed * contact.normalX + ySpeed * contact.normalY;
        if (normalSpeed >= -BallContact.EPSILON){
            return false;
        }
        impacts.addContact(xCenter - contact.normalX * radius, yCenter - contact.normalY * radius, kind);
        xSpeed -= 2 * normalSpeed * contact.normalX;
        ySpeed -= 2 * normalSpeed * contact.normalY;
        return true;
    }

    /**
     * Captures the retained resolved contacts for presentation.
     * @return an immutable list of up to 32 contacts in occurrence order
     */
    java.util.List<ImpactHistory.Impact> impactSnapshot() { return impacts.snapshot(); }
    /**
     * Checks whether the drawn circle overlaps a paddle.
     *
     * @param p the paddle to check
     * @return whether the drawn circle overlaps the paddle
     */
    public boolean collidesWithPaddle(Paddle p){
        return new PaddleContactQuery(p, playfield).overlap(xCenter, yCenter, radius) != null;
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

    /**
     * Checks the current circle against the scoring lines, testing left first.
     * @return the touched or crossed line, or null while clear of both lines
     */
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
