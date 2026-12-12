package org.comp2059.pong.breakout;

import org.comp2059.pong.breakout.BreakoutSnapshot.Body;

/** Sweeps a circular ball against rectangle faces and rounded corners without polling overlap. */
final class BreakoutContact {
    private static final double EPSILON = 1e-8;
    /** Elapsed seconds from the start of the queried trajectory to contact. */
    final double time;
    /** Horizontal component of the outward unit normal. */
    final double nx;
    /** Vertical component of the outward unit normal. */
    final double ny;
    /** Immutable obstacle bounds at the time of the query. */
    final Body body;
    /** Caller-supplied obstacle tag: 1 for paddle, 2 for brick or 3 for core. */
    final int kind;

    /**
     * Stores a resolved sweep candidate without changing the obstacle.
     * @param time contact time in seconds
     * @param nx horizontal outward unit-normal component
     * @param ny vertical outward unit-normal component
     * @param body contacted obstacle bounds
     * @param kind caller-supplied obstacle tag
     */
    BreakoutContact(double time, double nx, double ny, Body body, int kind) {
        this.time = time;
        this.nx = nx;
        this.ny = ny;
        this.body = body;
        this.kind = kind;
    }

    /**
     * Chooses the earlier candidate, retaining the first for ties within tolerance.
     * @param first candidate already retained, or null
     * @param next candidate to compare, or null
     * @return the earliest non-null candidate, or null if both are absent
     */
    static BreakoutContact earliest(BreakoutContact first, BreakoutContact next) {
        return next != null && (first == null || next.time < first.time - EPSILON) ? next : first;
    }

    /** Immutable ball trajectory reused for face and rounded-corner contact queries. */
    static final class Sweep {
        private final double x;
        private final double y;
        private final double vx;
        private final double vy;
        private final double radius;

        /**
         * Captures a circular ball's continuous trajectory.
         * @param x starting centre X in pixels
         * @param y starting centre Y in pixels
         * @param vx horizontal velocity in pixels per second
         * @param vy vertical velocity in pixels per second
         * @param radius circle radius in pixels
         */
        Sweep(double x, double y, double vx, double vy, double radius) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.radius = radius;
        }

        /**
         * Finds the first approaching face or corner contact in the given interval.
         * @param body rectangular obstacle bounds
         * @param duration available travel time in seconds
         * @param kind obstacle tag to retain in the result
         * @return the earliest contact within the interval, or null
         */
        BreakoutContact against(Body body, double duration, int kind) {
            BreakoutContact best = null;
            if (vx > 0) best = face((body.x - radius - x) / vx, -1, 0, body, duration, kind);
            if (vx < 0) best = face((body.x + body.width + radius - x) / vx, 1, 0,
                    body, duration, kind);
            if (vy > 0) best = earliest(best, face((body.y - radius - y) / vy, 0, -1,
                    body, duration, kind));
            if (vy < 0) best = earliest(best, face((body.y + body.height + radius - y) / vy, 0, 1,
                    body, duration, kind));
            for (int side = 0; side < 4; side++) {
                double cx = body.x + (side % 2) * body.width;
                double cy = body.y + (side < 2 ? 0 : body.height);
                best = earliest(best, corner(cx, cy, body, duration, kind));
            }
            return best;
        }

        private BreakoutContact face(double time, double nx, double ny, Body body, double duration, int kind) {
            if (time < -EPSILON || time > duration + EPSILON) return null;
            double along = nx == 0 ? x + vx * time : y + vy * time;
            double low = nx == 0 ? body.x : body.y;
            double high = low + (nx == 0 ? body.width : body.height);
            return along >= low && along <= high
                    ? new BreakoutContact(Math.max(0, time), nx, ny, body, kind) : null;
        }

        private BreakoutContact corner(double cx, double cy, Body body, double duration, int kind) {
            double dx = x - cx;
            double dy = y - cy;
            double a = vx * vx + vy * vy;
            double b = dx * vx + dy * vy;
            double c = dx * dx + dy * dy - radius * radius;
            double discriminant = b * b - a * c;
            if (a == 0 || discriminant < 0) return null;
            double time = (-b - Math.sqrt(discriminant)) / a;
            if (time < -EPSILON || time > duration + EPSILON) return null;
            double hitX = x + vx * time;
            double hitY = y + vy * time;
            if ((cx == body.x ? hitX > cx : hitX < cx)
                    || (cy == body.y ? hitY > cy : hitY < cy)) return null;
            double nx = (hitX - cx) / radius;
            double ny = (hitY - cy) / radius;
            return vx * nx + vy * ny < -EPSILON
                    ? new BreakoutContact(Math.max(0, time), nx, ny, body, kind) : null;
        }
    }
}
