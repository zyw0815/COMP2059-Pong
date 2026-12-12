package org.comp2059.pong;

/** Queries the existing top/bottom wall planes, including initial overlap. */
final class WallContactQuery implements ContactQuery {
    private final PlayfieldBounds playfield;

    /**
     * Creates a query for the playfield's top and bottom walls.
     * @param playfield owning table's immutable bounds
     */
    WallContactQuery(PlayfieldBounds playfield) {
        this.playfield = playfield;
    }

    @Override
    public BallContact find(Motion motion) {
        double top = playfield.top + (double) motion.radius;
        double bottom = playfield.bottom - (double) motion.radius;
        if (motion.y < top - BallContact.EPSILON) {
            return new BallContact(0, 0, 1, top - motion.y);
        }
        if (motion.y > bottom + BallContact.EPSILON) {
            return new BallContact(0, 0, -1, motion.y - bottom);
        }
        if (motion.dy != 0) {
            double plane = motion.dy < 0 ? top : bottom;
            double time = (plane - motion.y) / motion.dy;
            if (time >= -BallContact.EPSILON && time <= motion.remaining) {
                return new BallContact(Math.max(0, time), 0, motion.dy < 0 ? 1 : -1, 0);
            }
        }
        return null;
    }
}
