package org.comp2059.pong.fx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import org.comp2059.pong.breakout.BreakoutSession;
import org.comp2059.pong.breakout.BreakoutSnapshot;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;

/** Code-drawn blue shield panels and an armoured mechanical iris within the model's hit bounds. */
final class BossArtwork {
    private static final Color BLUE = Color.web(MenuStyle.SHIELD_BLUE);
    private static final Color EDGE = Color.web(MenuStyle.SHIELD_EDGE);
    private static final Color ARMOUR = Color.web(MenuStyle.BOSS_ARMOUR);
    private static final Color LIGHT = Color.web(MenuStyle.BOSS_LIGHT);
    private static final Color RECESS = Color.web(MenuStyle.MENU_BACKGROUND);
    private static final LinearGradient SHIELD = new LinearGradient(0, 0, 1, 1, true,
            CycleMethod.NO_CYCLE, new Stop(0, BLUE.brighter()), new Stop(1, BLUE));

    private BossArtwork() { }

    /**
     * Paints one shield panel within its model hit bounds.
     * @param g drawing context in model coordinates
     * @param body shield-brick rectangle in pixels
     */
    static void shield(GraphicsContext g, Body body) {
        g.save();
        g.setFill(SHIELD);
        g.fillRoundRect(body.x, body.y, body.width, body.height, 3, 3);
        g.setStroke(EDGE);
        g.setLineWidth(.9);
        g.strokeRoundRect(body.x + .5, body.y + .5, body.width - 1, body.height - 1, 3, 3);
        g.setStroke(LIGHT.deriveColor(0, 1, 1, .25));
        g.strokeLine(body.x + 4, body.y + 4, body.x + body.width - 4, body.y + 4);
        g.setStroke(RECESS.deriveColor(0, 1, 1, .5));
        g.strokeLine(body.x + 4, body.y + body.height - 5, body.x + body.width - 4, body.y + body.height - 5);
        g.restore();
    }

    /**
     * Paints the mechanical core, phase label and segmented health indicator.
     * @param g drawing context in model coordinates
     * @param state current Boss geometry, phase and health
     */
    static void paint(GraphicsContext g, BreakoutSnapshot state) {
        Body body = state.boss;
        double x = body.x;
        double y = body.y;
        double w = body.width;
        double h = body.height;
        Color accent = state.phase == 3 ? Color.web(MenuStyle.MENU_APRICOT) : EDGE.brighter();
        g.save();
        double[] xs = {x + 5, x + w - 5, x + w, x + w, x + w - 5, x + 5, x, x};
        double[] ys = {y, y, y + 8, y + h - 8, y + h, y + h, y + h - 8, y + 8};
        g.setFill(ARMOUR);
        g.fillPolygon(xs, ys, xs.length);
        g.setStroke(LIGHT);
        g.setLineWidth(1);
        g.strokePolygon(xs, ys, xs.length);
        g.setFill(RECESS);
        g.fillRect(x + 4, y + 6, w - 8, h - 12);
        panel(g, x + 4, y + 7, w - 8, 25);
        panel(g, x + 4, y + h - 32, w - 8, 25);
        double cx = x + w / 2;
        double cy = y + h / 2;
        g.setStroke(accent);
        g.setLineWidth(1.5);
        g.strokeOval(cx - 11, cy - 11, 22, 22);
        g.setFill(accent.deriveColor(0, 1, 1, .18));
        g.fillOval(cx - 8, cy - 8, 16, 16);
        g.setStroke(LIGHT);
        g.strokeOval(cx - 7, cy - 7, 14, 14);
        g.setFill(Color.web(MenuStyle.MENU_TEXT));
        g.fillPolygon(new double[] {cx, cx + 4, cx, cx - 4},
                new double[] {cy - 6, cy, cy + 6, cy}, 4);
        g.setStroke(accent);
        g.strokeLine(cx, y + 32, cx, cy - 14);
        g.strokeLine(cx, cy + 14, cx, y + h - 32);
        g.setFill(LIGHT);
        g.setFont(Font.font("Barlow", 12));
        g.fillText(UiText.translate(state.phase == 3 ? "CORE" : "SHIELD", UiRuntime.settings(g.getCanvas()).chinese), x - 8, y - 8);
        health(g, state, accent);
        g.restore();
    }

    private static void panel(GraphicsContext g, double x, double y, double width, double height) {
        g.setFill(ARMOUR);
        g.fillPolygon(new double[] {x + 3, x + width - 3, x + width, x + width - 3, x + 3, x},
                new double[] {y, y, y + height / 2, y + height, y + height, y + height / 2}, 6);
        g.setStroke(RECESS);
        g.setLineWidth(1.3);
        for (int slot = 0; slot < 3; slot++) {
            double lineY = y + 7 + slot * 5.0;
            g.strokeLine(x + 5, lineY, x + width - 5, lineY);
        }
    }

    private static void health(GraphicsContext g, BreakoutSnapshot state, Color accent) {
        int filled = (int) Math.ceil(state.bossHealth * 10.0 / BreakoutSession.CORE_HEALTH);
        for (int segment = 0; segment < 10; segment++) {
            g.setFill(segment < filled ? accent : ARMOUR);
            g.fillRect(state.boss.x + segment * 3.0, state.boss.y + state.boss.height + 6, 2, 3);
        }
    }
}
