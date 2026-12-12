package org.comp2059.pong.fx;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.breakout.BreakoutSession;
import org.comp2059.pong.breakout.BreakoutSnapshot;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;
import org.comp2059.pong.breakout.BreakoutSnapshot.Pickup;
import org.comp2059.pong.breakout.BreakoutSnapshot.Projectile;

/** Actual encounter shapes shared by playable courts and menu previews. */
final class BreakoutArtwork {
    private BreakoutArtwork() { }
    /**
     * Paints undestroyed shield bricks and the mechanical Boss.
     * @param g drawing context in model coordinates
     * @param state immutable encounter geometry and phase
     */
    static void formation(GraphicsContext g, BreakoutSnapshot state) {
        for (Body brick : state.bricks) BossArtwork.shield(g, brick);
        BossArtwork.paint(g, state);
    }
    /**
     * Paints paddles, pickups, hazards and ball with shared game artwork.
     * @param g drawing context in model coordinates
     * @param state immutable encounter snapshot
     */
    static void actors(GraphicsContext g, BreakoutSnapshot state) {
        for (int i = 0; i < state.paddles.size(); i++) {
            Body paddle = state.paddles.get(i);
            PowerUpIcons.paintPaddle(g, paddle.x, paddle.y, paddle.width, paddle.height,
                    i, state.effects.getShotType(i));
        }
        for (Pickup pickup : state.pickups) PowerUpIcons.paint(g, pickup.type,
                pickup.body.x + 12, pickup.body.y + 12, 24);
        hazards(g, state);
        g.setFill(PowerUpIcons.ballColour(state.flightMultiplier));
        g.fillOval(state.ball.x, state.ball.y, state.ball.width, state.ball.height);
    }

    /**
     * Paints directed red projectiles and any pending red attack lane.
     * @param g drawing context in model coordinates
     * @param state immutable hazard and warning data
     */
    static void hazards(GraphicsContext g, BreakoutSnapshot state) {
        for (Projectile hazard : state.hazards) {
            Body body = hazard.body;
            double tip = hazard.direction < 0 ? body.x : body.x + body.width;
            double tail = hazard.direction < 0 ? body.x + body.width : body.x;
            double shoulder = tip + (tail - tip) * .38;
            g.setFill(Color.web(MenuStyle.HAZARD_RED));
            g.fillPolygon(new double[] {tip, shoulder, tail, tail, shoulder},
                    new double[] {body.y + body.height / 2, body.y, body.y, body.y + body.height, body.y + body.height}, 5);
            g.setStroke(Color.web("#ffe3e6")); g.setLineWidth(1);
            g.strokeLine(tail, body.y + 2, tail, body.y + body.height - 2);
        }
        if (!Double.isNaN(state.warningY)) {
            g.setStroke(Color.web(MenuStyle.HAZARD_RED));
            g.setLineWidth(1.5);
            g.setLineDashes(5, 7);
            double edge = state.warningDirection < 0 ? 0 : BreakoutSession.WIDTH;
            g.strokeLine(edge, state.warningY, state.boss.x + state.boss.width / 2, state.warningY);
            g.setLineDashes();
            g.setFill(Color.web(MenuStyle.HAZARD_RED));
            g.fillText(state.warningDirection < 0 ? "← !" : "! →", state.boss.x - 5, state.warningY - 8);
        }
    }

}
