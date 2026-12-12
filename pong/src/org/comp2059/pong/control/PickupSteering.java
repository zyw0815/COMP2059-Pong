package org.comp2059.pong.control;

import org.comp2059.pong.GameSession;
import org.comp2059.pong.GameSession.PaddleState;
import org.comp2059.pong.GameSession.Snapshot;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.PowerUpField;
import org.comp2059.pong.PowerUpField.Item;

/** Conservative item targets shared by the playable computer and isolated demonstrations. */
final class PickupSteering {
    // Includes steering dead zones and a small pixel/clock reserve, not an extra reaction delay.
    private static final double CLEARANCE = 12;
    private static final double TIME_RESERVE = .12;
    private final Snapshot state;
    private final PaddleState paddle;
    private final int side;
    private final double ballTarget;
    private final int speed;
    private final double lag;

    private PickupSteering(Snapshot state, PaddleState paddle, int side,
                           double ballTarget, int speed, int delayMillis) {
        this.state = state;
        this.paddle = paddle;
        this.side = side;
        this.ballTarget = ballTarget;
        this.speed = speed;
        lag = delayMillis / 1000.0;
    }

    /**
     * Adjusts a ball-tracking target for a reachable pickup without sacrificing the return.
     * Beneficial items are pursued only with sufficient travel time; harmful items
     * are avoided only when ball coverage remains safe.
     * @param state observed game snapshot
     * @param paddle current geometry of the paddle being steered
     * @param side 0 for left or 1 for right
     * @param ballTarget desired paddle-centre Y for ball tracking, in pixels
     * @param speed paddle travel speed in pixels per second
     * @param delayMillis observation reaction delay in milliseconds
     * @return the adjusted centre Y, or ballTarget when no safe adjustment exists
     */
    static double target(Snapshot state, PaddleState paddle, int side,
                         double ballTarget, int speed, int delayMillis) {
        Item item = state.getItem();
        if (item == null) return ballTarget;
        return new PickupSteering(state, paddle, side, ballTarget, speed, delayMillis).target(item);
    }

    private double target(Item item) {
        double mid = (state.getPlayfield().getLeft() + (double) state.getPlayfield().getRight()) / 2;
        boolean ourItem = side == 0 ? item.getX() < mid : item.getX() > mid;
        if (!ourItem) return ballTarget;
        double contact = itemArrival(item, false) - lag;
        double clear = itemArrival(item, true) - lag;
        if (clear <= 0) return ballTarget;
        if (item.getType().getMultiplier() > 1) {
            double goal = clamp(item.getY());
            return contact > 0 && moveTime(goal) <= contact && timeToReturn(contact) ? goal : ballTarget;
        }
        return avoid(item, Math.max(0, contact), clear);
    }

    private double avoid(Item item, double contact, double clear) {
        double distance = paddle.getHeight() / 2.0 + PowerUpField.RADIUS + CLEARANCE;
        double goal = ballTarget;
        double best = Double.POSITIVE_INFINITY;
        for (double candidate : new double[] {clamp(item.getY() - distance), clamp(item.getY() + distance),
                clamp(ballTarget), centre()}) {
            double deviation = Math.abs(candidate - ballTarget);
            if (canAvoid(candidate, item, contact, clear) && deviation < best) {
                goal = candidate;
                best = deviation;
            }
        }
        return goal;
    }

    private boolean canAvoid(double candidate, Item item, double contact, double clear) {
        // Once safely outside the item, hold there until its trailing edge has passed.
        double padding = moveTime(candidate) < .0001 ? 4 : CLEARANCE;
        double separation = paddle.getHeight() / 2.0 + PowerUpField.RADIUS + padding;
        if (Math.abs(candidate - item.getY()) < separation || moveTime(candidate) > contact) return false;
        if (!incoming()) return timeToReturn(clear);
        double coverage = Math.max(0, paddle.getHeight() / 2.0 - state.getBallRadius() - CLEARANCE);
        return Math.abs(candidate - ballTarget) <= coverage
                && moveTime(candidate) + TIME_RESERVE <= ballArrival() - lag;
    }

    private boolean timeToReturn(double contact) {
        double fullTravel = (state.getPlayfield().getBottom() - (double) state.getPlayfield().getTop()
                - paddle.getHeight()) / speed;
        return contact + Math.max(0, fullTravel) + lag + TIME_RESERVE <= ballArrival() - lag;
    }

    private double itemArrival(Item item, boolean leaving) {
        double left = (double) paddle.getX() - PowerUpField.RADIUS;
        double right = (double) paddle.getX() + paddle.getWidth() + PowerUpField.RADIUS;
        double edge;
        if (side == 0) edge = leaving ? left : right;
        else edge = leaving ? right : left;
        double remaining = side == 0 ? item.getX() - edge : edge - item.getX();
        return remaining / PowerUpField.PIXELS_PER_SECOND;
    }

    private double ballArrival() {
        double horizontalSpeed = Math.abs(state.getBallVelocityX()) * 1000 / GameSession.TICK_MILLIS;
        if (horizontalSpeed < .0001) return Double.POSITIVE_INFINITY;
        double ownFace = face(paddle, side);
        if (incoming()) return Math.max(0, Math.abs(ownFace - state.getBallX()) / horizontalSpeed);
        PaddleState other = side == 0 ? state.getRightPaddle() : state.getLeftPaddle();
        double otherFace = face(other, 1 - side);
        double fastestReturn = GameSession.RALLY_SPEED_CAP * Type.FAST.getMultiplier()
                * 1000 / GameSession.TICK_MILLIS;
        return Math.abs(state.getBallX() - otherFace) / horizontalSpeed
                + Math.abs(ownFace - otherFace) / fastestReturn;
    }

    private double face(PaddleState value, int player) {
        return player == 0 ? value.getX() + value.getWidth() + (double) state.getBallRadius()
                : value.getX() - (double) state.getBallRadius();
    }

    private boolean incoming() {
        return side == 0 ? state.getBallVelocityX() < 0 : state.getBallVelocityX() > 0;
    }

    private double moveTime(double target) {
        return Math.abs(target - centre()) / speed;
    }

    private double centre() { return paddle.getY() + paddle.getHeight() / 2.0; }

    private double clamp(double target) {
        double half = paddle.getHeight() / 2.0;
        return Math.max(state.getPlayfield().getTop() + half,
                Math.min(state.getPlayfield().getBottom() - half, target));
    }
}
