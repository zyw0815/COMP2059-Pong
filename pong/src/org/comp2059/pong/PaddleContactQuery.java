package org.comp2059.pong;

/** Preserves overlap-first circle/paddle queries for one obstacle. */
final class PaddleContactQuery implements ContactQuery {
    private final Paddle paddle;
    private final PlayfieldBounds playfield;

    PaddleContactQuery(Paddle paddle, PlayfieldBounds playfield) {
        this.paddle = paddle;
        this.playfield = playfield;
    }

    @Override
    public BallContact find(Motion motion) {
        BallContact overlap = overlap(motion.x, motion.y, motion.radius);
        return overlap != null ? overlap : BallContact.sweptPaddle(
                motion.x, motion.y, motion.dx, motion.dy, motion.radius, paddle, motion.remaining);
    }

    BallContact overlap(double x, double y, int radius) {
        double centre = (playfield.left + (double) playfield.right) / 2;
        int fieldDirection = paddle.getCenterX() <= centre ? 1 : -1;
        return BallContact.paddleOverlap(x, y, radius, paddle, fieldDirection);
    }
}
