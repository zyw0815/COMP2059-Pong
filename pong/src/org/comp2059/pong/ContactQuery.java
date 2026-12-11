package org.comp2059.pong;

/** Queries one obstacle without moving the ball or resolving the resulting contact. */
interface ContactQuery {
    BallContact find(Motion motion);

    /** Immutable query input shared by the obstacles considered at one contact step. */
    final class Motion {
        final double x;
        final double y;
        final double dx;
        final double dy;
        final int radius;
        final double remaining;

        Motion(double x, double y, double dx, double dy, int radius, double remaining) {
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
            this.radius = radius;
            this.remaining = remaining;
        }
    }
}
