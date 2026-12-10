package org.comp2059.pong.fx;

import java.util.List;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PowerUpField;

/** Paints real classic positions inside a bounded menu court or playable canvas. */
final class PongArtwork {
    static final int WIDTH = 500;
    static final int HEIGHT = 280;
    private static final double SCALE = (WIDTH - 48.0) / PongView.FIELD_WIDTH;
    private static final double TOP = (HEIGHT - PongView.FIELD_HEIGHT * SCALE) / 2;

    private PongArtwork() { }

    static void paint(GraphicsContext graphics, GameSession.Snapshot state, List<Point2D> trail) {
        graphics.save();
        graphics.translate(24, TOP);
        graphics.scale(SCALE, SCALE);
        paintTrail(graphics, trail, 5);
        paintActors(graphics, state);
        graphics.restore();
    }

    static void paintTrail(GraphicsContext graphics, List<Point2D> trail, double radius) {
        for (int i = 0; i < trail.size(); i++) {
            Point2D point = trail.get(i);
            graphics.setFill(Color.web(MenuStyle.MENU_MINT, (i + 1) * 0.025));
            graphics.fillOval(point.getX() - radius, point.getY() - radius, radius * 2, radius * 2);
        }
    }

    static void paintActors(GraphicsContext graphics, GameSession.Snapshot state) {
        PowerUpIcons.paintPaddle(graphics, state, 0);
        PowerUpIcons.paintPaddle(graphics, state, 1);
        PowerUpField.Item item = state.getItem();
        if (item != null) PowerUpIcons.paint(graphics, item.getType(), item.getX(), item.getY(),
                PowerUpField.RADIUS * 2.0);
        int radius = state.getBallRadius();
        graphics.setFill(PowerUpIcons.ballColour(state.getBallFlightMultiplier()));
        graphics.fillOval(state.getBallX() - (double) radius, state.getBallY() - (double) radius,
                radius * 2.0, radius * 2.0);
    }

}
