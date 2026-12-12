package org.comp2059.pong.fx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.GameSession;

/** Compact code-drawn pickup symbols shared by the playable courts and live demonstrations. */
final class PowerUpIcons {
    private PowerUpIcons() { }

    /**
     * Returns the English interface name of a pickup effect.
     * @param type pickup effect
     * @return source copy for translation and labels
     */
    static String name(Type type) {
        switch (type) {
            case GROW: return "Long paddle";
            case SHRINK: return "Short paddle";
            case FAST: return "Fast shot";
            case SLOW: return "Slow shot";
            default: throw new IllegalArgumentException("Unknown pickup");
        }
    }

    /**
     * Chooses the shared effect colour without relying on colour alone for identity.
     * @param type pickup effect
     * @return blue for an increasing multiplier or yellow for a decreasing multiplier
     */
    static Color colour(Type type) {
        return Color.web(type.getMultiplier() > 1 ? "#83b7ff" : "#f5e66d");
    }

    /**
     * Chooses the ball colour for its active flight scaling.
     * @param multiplier current shot-speed multiplier
     * @return ordinary ink, Fast blue or Slow yellow
     */
    static Color ballColour(double multiplier) {
        if (multiplier == 1) return Color.web(MenuStyle.MENU_TEXT);
        return colour(multiplier > 1 ? Type.FAST : Type.SLOW);
    }

    /**
     * Paints a classic paddle and its unused-shot outline from a snapshot.
     * @param graphics court drawing context
     * @param state immutable classic game snapshot
     * @param side 0 for left or 1 for right
     */
    static void paintPaddle(GraphicsContext graphics, GameSession.Snapshot state, int side) {
        GameSession.PaddleState paddle = side == 0 ? state.getLeftPaddle() : state.getRightPaddle();
        paintPaddle(graphics, paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight(),
                side, state.getEffects().getShotType(side));
    }

    /**
     * Paints a paddle in the shared player colour with an optional charged-shot outline.
     * @param graphics court drawing context
     * @param x left edge in pixels
     * @param y top edge in pixels
     * @param width paddle width in pixels
     * @param height paddle height in pixels
     * @param side 0 for player one or 1 for player two
     * @param shot unused Fast or Slow charge, or null when uncharged
     */
    static void paintPaddle(GraphicsContext graphics, double x, double y, double width, double height,
                            int side, Type shot) {
        graphics.save();
        graphics.setFill(Color.web(side == 0 ? MenuStyle.MENU_MINT : MenuStyle.MENU_APRICOT));
        graphics.fillRoundRect(x, y, width, height, 4, 4);
        if (shot != null) {
            Color highlight = colour(shot);
            graphics.setStroke(highlight.deriveColor(0, 1, 1, .25));
            graphics.setLineWidth(7);
            outline(graphics, x, y, width, height);
            graphics.setStroke(highlight);
            graphics.setLineWidth(2.5);
            outline(graphics, x, y, width, height);
        }
        graphics.restore();
    }

    private static void outline(GraphicsContext graphics, double x, double y, double width, double height) {
        graphics.strokeRoundRect(x - 2, y - 2, width + 4, height + 4, 6, 6);
    }

    /**
     * Paints a compact pickup with a type-specific symbol at the requested centre.
     * @param graphics court drawing context
     * @param type effect represented by the icon
     * @param x centre X in pixels
     * @param y centre Y in pixels
     * @param size icon width and height in pixels
     */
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
