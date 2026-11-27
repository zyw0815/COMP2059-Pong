package org.comp2059.pong;

/** The time, outward normal and separation distance of a ball contact. */
final class BallContact {
    static final double EPSILON = 1e-9;

    final double time;
    final double normalX;
    final double normalY;
    final double depth;

    BallContact(double time, double normalX, double normalY, double depth) {
        this.time = time;
        this.normalX = normalX;
        this.normalY = normalY;
        this.depth = depth;
    }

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

    static BallContact sweptPaddle(double x, double y, double vx, double vy,
                                   int radius, Paddle paddle, double remaining) {
        if (paddle.isEmpty() || (vx == 0 && vy == 0)) {
            return null;
        }

        double left = paddle.getMinX(), right = paddle.getMaxX();
        double top = paddle.getMinY(), bottom = paddle.getMaxY();
        BallContact first = null;
        if (vx != 0) {
            int normal = vx > 0 ? -1 : 1;
            double face = vx > 0 ? left : right;
            double time = (face + normal * radius - x) / vx;
            double contactY = y + vy * time;
            if (inTick(time, remaining) && contactY >= top && contactY <= bottom) {
                first = new BallContact(Math.max(0, time), normal, 0, 0);
            }
        }
        if (vy != 0) {
            int normal = vy > 0 ? -1 : 1;
            double face = vy > 0 ? top : bottom;
            double time = (face + normal * radius - y) / vy;
            double contactX = x + vx * time;
            if (inTick(time, remaining) && contactX >= left && contactX <= right) {
                first = earlier(first, new BallContact(Math.max(0, time), 0, normal, 0));
            }
        }

        // Between the flat faces, expand each paddle corner by a quarter
        // circle so that a crossing can be found between two clear samples.
        double speedSquared = vx * vx + vy * vy;
        for (int sideX = -1; sideX <= 1; sideX += 2) {
            for (int sideY = -1; sideY <= 1; sideY += 2) {
                double cornerX = sideX < 0 ? left : right;
                double cornerY = sideY < 0 ? top : bottom;
                double dx = x - cornerX;
                double dy = y - cornerY;
                double projection = dx * vx + dy * vy;
                double discriminant = projection * projection
                        - speedSquared * (dx * dx + dy * dy - radius * radius);
                if (discriminant <= 0) {
                    continue;
                }
                double time = (-projection - Math.sqrt(discriminant)) / speedSquared;
                if (!inTick(time, remaining)) {
                    continue;
                }
                double normalX = (dx + vx * time) / radius;
                double normalY = (dy + vy * time) / radius;
                if (normalX * sideX >= 0 && normalY * sideY >= 0) {
                    first = earlier(first, new BallContact(Math.max(0, time), normalX, normalY, 0));
                }
            }
        }
        return first;
    }

    private static boolean inTick(double time, double remaining) {
        return time >= -EPSILON && time <= remaining;
    }

    private static BallContact earlier(BallContact first, BallContact candidate) {
        return first == null || candidate.time < first.time ? candidate : first;
    }
}
