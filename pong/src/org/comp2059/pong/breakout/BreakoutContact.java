package org.comp2059.pong.breakout;

import org.comp2059.pong.breakout.BreakoutSnapshot.Body;

/** Sweeps a circular ball against rectangle faces and rounded corners without polling overlap. */
final class BreakoutContact {
    private static final double EPSILON = 1e-8;
    final double time;
    final double nx;
    final double ny;
    final Body body;
    final int kind;

    BreakoutContact(double time, double nx, double ny, Body body, int kind) {
        this.time = time;
        this.nx = nx;
        this.ny = ny;
        this.body = body;
        this.kind = kind;
    }

    static BreakoutContact earliest(BreakoutContact first, BreakoutContact next) {
        return next != null && (first == null || next.time < first.time - EPSILON) ? next : first;
    }

    static final class Sweep {
        private final double x;
        private final double y;
        private final double vx;
        private final double vy;
        private final double radius;

        Sweep(double x, double y, double vx, double vy, double radius) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.radius = radius;
        }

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
