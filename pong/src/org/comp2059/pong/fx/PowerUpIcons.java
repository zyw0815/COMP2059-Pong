package org.comp2059.pong.fx;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.GameSession;

/** Compact code-drawn pickup symbols shared by the court and the settings legend. */
final class PowerUpIcons {
    private PowerUpIcons() { }

    static Canvas icon(Type type) {
        int size = 28;
        Canvas canvas = new Canvas(size, size);
        paint(canvas.getGraphicsContext2D(), type, size / 2.0, size / 2.0, size);
        canvas.setAccessibleText(name(type));
        canvas.setMouseTransparent(true);
        return canvas;
    }

    static String name(Type type) {
        switch (type) {
            case GROW: return "Long paddle";
            case SHRINK: return "Short paddle";
            case FAST: return "Fast shot";
            case SLOW: return "Slow shot";
            default: throw new IllegalArgumentException("Unknown pickup");
        }
    }

    static Color colour(Type type) {
        switch (type) {
            case GROW: return Color.web("#83b7ff");
            case SHRINK: return Color.web("#ce9dff");
            case FAST: return Color.web("#f5e66d");
            case SLOW: return Color.web("#f48bb7");
            default: throw new IllegalArgumentException("Unknown pickup");
        }
    }

    static void paintPaddle(GraphicsContext graphics, GameSession.Snapshot state, int side) {
        GameSession.PaddleState paddle = side == 0 ? state.getLeftPaddle() : state.getRightPaddle();
        Type size = state.getEffects().getSizeType(side);
        Type shot = state.getEffects().getShotType(side);
        Color base = Color.web(side == 0 ? MenuStyle.MENU_MINT : MenuStyle.MENU_APRICOT);
        graphics.setFill(shot == null ? base : colour(shot));
        graphics.fillRoundRect(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight(), 4, 4);
        if (size != null) {
            graphics.setStroke(colour(size));
            graphics.setLineWidth(2);
            graphics.strokeRect(paddle.getX() - 4.0, paddle.getY() - 2.0,
                    paddle.getWidth() + 8.0, paddle.getHeight() + 4.0);
        }
        if (shot == null) return;
        graphics.setStroke(Color.web(MenuStyle.MENU_TEXT));
        graphics.setLineWidth(1.5);
        graphics.strokeRect(paddle.getX() - 2.0, paddle.getY() - 2.0,
                paddle.getWidth() + 4.0, paddle.getHeight() + 4.0);
        graphics.setStroke(Color.web(MenuStyle.MENU_BACKGROUND));
        double x = paddle.getX() + paddle.getWidth() / 2.0;
        double y = paddle.getY() + paddle.getHeight() / 2.0;
        if (shot == Type.FAST) {
            graphics.strokePolyline(new double[] {x + 2, x - 2, x + 2, x - 2},
                    new double[] {y - 10, y - 2, y + 2, y + 10}, 4);
        } else {
            graphics.strokeLine(x - 3, y - 4, x + 3, y - 4);
            graphics.strokeLine(x - 3, y + 4, x + 3, y + 4);
        }
    }

    static void paint(GraphicsContext graphics, Type type, double x, double y, double size) {
        graphics.save();
        graphics.translate(x - size / 2, y - size / 2);
        graphics.scale(size / 24, size / 24);
        graphics.setFill(Color.web(MenuStyle.PREVIEW_BACKGROUND));
        graphics.fillRoundRect(.75, .75, 22.5, 22.5, 6, 6);
        graphics.setStroke(colour(type));
        graphics.setFill(colour(type));
        graphics.setLineWidth(1.7);
        graphics.strokeRoundRect(.75, .75, 22.5, 22.5, 6, 6);
        if (type.isPaddle()) {
            graphics.fillRoundRect(6, 5, 4, 14, 2, 2);
            graphics.strokeLine(16, 5, 16, 19);
            if (type == Type.GROW) {
                graphics.strokePolyline(new double[] {13, 16, 19}, new double[] {8, 5, 8}, 3);
                graphics.strokePolyline(new double[] {13, 16, 19}, new double[] {16, 19, 16}, 3);
            } else {
                graphics.strokePolyline(new double[] {13, 16, 19}, new double[] {5, 8, 5}, 3);
                graphics.strokePolyline(new double[] {13, 16, 19}, new double[] {19, 16, 19}, 3);
            }
        } else {
            graphics.fillOval(4, 9, 6, 6);
            graphics.strokeLine(12, 12, 20, 12);
            if (type == Type.FAST) graphics.strokeLine(16, 8, 16, 16);
        }
        graphics.restore();
    }
}
