package org.comp2059.pong.fx;

import java.util.List;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PowerUpField;

/** Paints real classic positions inside a bounded menu court or playable canvas. */
final class PongArtwork {
    private static final double HORIZONTAL_INSET = 24;
    private static final double VERTICAL_INSET = 12;

    private PongArtwork() { }

    static void paintPreview(Canvas canvas, GameSession.Snapshot state, List<Point2D> trail) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.save();
        graphics.transform(previewTransform(canvas.getWidth(), canvas.getHeight()));
        paintTrail(graphics, trail, state.getBallRadius());
        paintActors(graphics, state);
        graphics.restore();
    }

    static Affine previewTransform(double width, double height) {
        return new Affine((width - HORIZONTAL_INSET * 2) / PongView.FIELD_WIDTH, 0, HORIZONTAL_INSET,
                0, (height - VERTICAL_INSET * 2) / PongView.FIELD_HEIGHT, VERTICAL_INSET);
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
