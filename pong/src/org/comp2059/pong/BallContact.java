package org.comp2059.pong;

/** The time, outward normal and separation distance of a ball contact. */
final class BallContact {
    /** Tolerance for contact-time, overlap and approach comparisons. */
    static final double EPSILON = 1e-9;

    /** Time from the query origin, measured as a fraction of one ball tick. */
    final double time;
    /** Horizontal component of the outward unit normal. */
    final double normalX;
    /** Vertical component of the outward unit normal. */
    final double normalY;
    /** Distance in pixels needed to separate an initial overlap along the normal. */
    final double depth;

    /**
     * Stores a contact without changing either participant.
     * @param time contact time in ball-tick units
     * @param normalX horizontal outward unit-normal component
     * @param normalY vertical outward unit-normal component
     * @param depth overlap separation distance in pixels; zero for a swept contact
     */
    BallContact(double time, double normalX, double normalY, double depth) {
        this.time = time;
        this.normalX = normalX;
        this.normalY = normalY;
        this.depth = depth;
    }

    /**
     * Finds a strict circle/paddle overlap; tangency alone is not an overlap.
     * An embedded centre prefers escape towards the playing field when the nearest
     * exit is horizontal.
     * @param x ball-centre X in pixels
     * @param y ball-centre Y in pixels
     * @param radius ball radius in pixels
     * @param paddle obstacle geometry
     * @param fieldDirection 1 if the field is to the paddle's right, otherwise -1
     * @return a zero-time separation contact, or null for no overlap or an empty paddle
     */
    static BallContact paddleOverlap(double x, double y, int radius, Paddle paddle, int fieldDirection) {
        if (paddle.isEmpty()) {
            return null;
        }
        double nearestX = Math.max(paddle.getMinX(), Math.min(x, paddle.getMaxX()));
        double nearestY = Math.max(paddle.getMinY(), Math.min(y, paddle.getMaxY()));
        double dx = x - nearestX;
        double dy = y - nearestY;
        double distance = Math.hypot(dx, dy);
        if (distance >= radius - EPSILON) {
            return null;
        }
        if (distance > EPSILON) {
            return new BallContact(0, dx / distance, dy / distance, radius - distance);
        }

        // An embedded centre has no nearest-point normal. Prefer the playing
        // field over the back of the paddle when exiting horizontally.
        double front = fieldDirection > 0 ? paddle.getMaxX() - x : x - paddle.getMinX();
        double top = y - paddle.getMinY();
        double bottom = paddle.getMaxY() - y;
        if (front <= Math.min(top, bottom)) {
            return new BallContact(0, fieldDirection, 0, radius + front);
        }
        return new BallContact(0, 0, top <= bottom ? -1 : 1, radius + Math.min(top, bottom));
    }

    /**
     * Finds the first face or rounded-corner contact along a ball trajectory.
     * @param x starting ball-centre X in pixels
     * @param y starting ball-centre Y in pixels
     * @param vx horizontal displacement per full ball tick
     * @param vy vertical displacement per full ball tick
     * @param radius ball radius in pixels
     * @param paddle obstacle geometry
     * @param remaining fraction of the tick still available
     * @return the earliest contact within that interval, or null
     */
    static BallContact sweptPaddle(double x, double y, double vx, double vy,
                                   int radius, Paddle paddle, double remaining) {
        if (paddle.isEmpty() || (vx == 0 && vy == 0)) {
            return null;
        }
        return new PaddleSweep(x, y, vx, vy, radius, paddle, remaining).firstContact();
    }

    /** One immutable trajectory and paddle-bounds snapshot for face and corner queries. */
    private static final class PaddleSweep {
        private final double x;
        private final double y;
        private final double vx;
        private final double vy;
        private final int radius;
        private final double remaining;
        private final double left;
        private final double right;
        private final double top;
        private final double bottom;

        private PaddleSweep(double x, double y, double vx, double vy,
                            int radius, Paddle paddle, double remaining) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.radius = radius;
            this.remaining = remaining;
            left = paddle.getMinX();
            right = paddle.getMaxX();
            top = paddle.getMinY();
            bottom = paddle.getMaxY();
        }

        private BallContact firstContact() {
            // Keep the original tie order: front/back face, short face, then corners.
            BallContact first = earlier(faceContact(true), faceContact(false));
            for (int sideX = -1; sideX <= 1; sideX += 2) {
                for (int sideY = -1; sideY <= 1; sideY += 2) {
                    first = earlier(first, cornerContact(sideX, sideY));
                }
            }
            return first;
        }

        private BallContact faceContact(boolean vertical) {
            double speed = vertical ? vx : vy;
            if (speed == 0) {
                return null;
            }
            int normal = speed > 0 ? -1 : 1;
            double minimum = vertical ? left : top;
            double maximum = vertical ? right : bottom;
            double face = speed > 0 ? minimum : maximum;
            double position = vertical ? x : y;
            double time = (face + normal * radius - position) / speed;
            double across = vertical ? y + vy * time : x + vx * time;
            double acrossMinimum = vertical ? top : left;
            double acrossMaximum = vertical ? bottom : right;
            if (!(inTick(time, remaining) && across >= acrossMinimum && across <= acrossMaximum)) {
                return null;
            }
            return new BallContact(Math.max(0, time), vertical ? normal : 0, vertical ? 0 : normal, 0);
        }

        private BallContact cornerContact(int sideX, int sideY) {
            // A quarter-circle around each corner detects crossings between clear samples.
            double cornerX = sideX < 0 ? left : right;
            double cornerY = sideY < 0 ? top : bottom;
            double dx = x - cornerX;
            double dy = y - cornerY;
            double speedSquared = vx * vx + vy * vy;
            double projection = dx * vx + dy * vy;
            double discriminant = projection * projection
                    - speedSquared * (dx * dx + dy * dy - radius * radius);
            if (discriminant <= 0) {
                return null;
            }
            double time = (-projection - Math.sqrt(discriminant)) / speedSquared;
            if (!inTick(time, remaining)) {
                return null;
            }
            double normalX = (dx + vx * time) / radius;
            double normalY = (dy + vy * time) / radius;
            if (normalX * sideX >= 0 && normalY * sideY >= 0) {
                return new BallContact(Math.max(0, time), normalX, normalY, 0);
            }
            return null;
        }

        private static boolean inTick(double time, double remaining) {
            return time >= -EPSILON && time <= remaining;
        }

        private static BallContact earlier(BallContact first, BallContact candidate) {
            if (candidate == null) {
                return first;
            }
            return first == null || candidate.time < first.time ? candidate : first;
        }
    }

}
