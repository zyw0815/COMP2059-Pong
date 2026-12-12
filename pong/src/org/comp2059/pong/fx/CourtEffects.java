package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.ImpactHistory.Impact;

/** View-owned, bounded trail and contact ripples, driven by the caller's pause-aware clock. */
final class CourtEffects {
    private static final long TRAIL_LIFETIME = 150_000_000L;
    private static final long RIPPLE_LIFETIME = 280_000_000L;
    private final List<Dot> trail = new ArrayList<>();
    private final List<Ripple> ripples = new ArrayList<>();
    private Point2D previous;
    private long sampledAt;
    private long lastImpact;
    private long now;

    /** Creates an empty, view-owned trail and ripple history. */
    CourtEffects() { }

    /**
     * Samples movement and consumes each new contact sequence once.
     * Expired trail dots and ripples are removed using the pause-aware presentation clock.
     * @param x current ball-centre X in pixels
     * @param y current ball-centre Y in pixels
     * @param contacts retained immutable model contacts
     * @param time current presentation time in nanoseconds
     * @param moving whether active ball motion should add trail samples
     */
    void update(double x, double y, List<Impact> contacts, long time, boolean moving) {
        now = time;
        Point2D position = new Point2D(x, y);
        if (moving && previous != null && previous.distance(position) > .5 && time - sampledAt >= 8_000_000L) {
            trail.add(new Dot(previous, time));
            if (trail.size() > 6) trail.remove(0);
            sampledAt = time;
        }
        previous = position;
        for (Impact contact : contacts) {
            if (contact.sequence <= lastImpact) continue;
            ripples.add(new Ripple(contact.x, contact.y, time));
            lastImpact = contact.sequence;
            if (ripples.size() > 8) ripples.remove(0);
        }
        trail.removeIf(dot -> time - dot.created >= TRAIL_LIFETIME);
        ripples.removeIf(ripple -> time - ripple.created >= RIPPLE_LIFETIME);
    }

    /**
     * Paints the retained ball trail behind the current actors.
     * @param graphics court drawing context
     * @param radius ball radius in pixels before the trail's size reduction
     */
    void paintTrail(GraphicsContext graphics, double radius) {
        List<Point2D> points = new ArrayList<>();
        for (Dot dot : trail) points.add(dot.point);
        PongArtwork.paintTrail(graphics, points, radius * .8);
    }

    /**
     * Paints expanding, fading ripples for recent resolved contacts.
     * @param graphics court drawing context
     */
    void paintRipples(GraphicsContext graphics) {
        graphics.save();
        graphics.setLineWidth(1.2);
        for (Ripple ripple : ripples) {
            double progress = Math.min(1, Math.max(0, (now - ripple.created) / (double) RIPPLE_LIFETIME));
            double radius = 3 + 23 * progress;
            graphics.setStroke(Color.WHITE.deriveColor(0, 1, 1, .28 * (1 - progress)));
            graphics.strokeOval(ripple.x - radius, ripple.y - radius, radius * 2, radius * 2);
            graphics.setFill(Color.WHITE.deriveColor(0, 1, 1, .12 * Math.max(0, 1 - progress * 3)));
            graphics.fillOval(ripple.x - 4, ripple.y - 4, 8, 8);
        }
        graphics.restore();
    }

    /** Clears samples and contact-sequence tracking for a new game or presentation. */
    void clear() {
        trail.clear();
        ripples.clear();
        previous = null;
        sampledAt = 0;
        lastImpact = 0;
    }

    private static final class Dot {
        private final Point2D point;
        private final long created;

        Dot(Point2D point, long created) { this.point = point; this.created = created; }
    }

    private static final class Ripple {
        private final double x;
        private final double y;
        private final long created;

        Ripple(double x, double y, long created) { this.x = x; this.y = y; this.created = created; }
    }
}
