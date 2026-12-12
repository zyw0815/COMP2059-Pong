package org.comp2059.pong;

/** Queries one obstacle without moving the ball or resolving the resulting contact. */
interface ContactQuery {
    /**
     * Finds this obstacle's first relevant contact without resolving it.
     * @param motion immutable ball trajectory and remaining tick budget
     * @return contact data, or null if the trajectory is clear
     */
    BallContact find(Motion motion);

    /** Immutable query input shared by the obstacles considered at one contact step. */
    final class Motion {
        /** Starting ball-centre X in pixels. */
        final double x;
        /** Starting ball-centre Y in pixels. */
        final double y;
        /** Horizontal displacement for a full ball tick, in pixels. */
        final double dx;
        /** Vertical displacement for a full ball tick, in pixels. */
        final double dy;
        /** Ball radius in pixels. */
        final int radius;
        /** Fraction of a full ball tick remaining in this query. */
        final double remaining;

        /**
         * Captures a trajectory for reuse by each obstacle query.
         * @param x starting ball-centre X in pixels
         * @param y starting ball-centre Y in pixels
         * @param dx horizontal displacement per full tick
         * @param dy vertical displacement per full tick
         * @param radius ball radius in pixels
         * @param remaining fraction of the tick still available
         */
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
