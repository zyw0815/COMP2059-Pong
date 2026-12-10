package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.GameSession.Snapshot;
import org.comp2059.pong.breakout.BreakoutSession;
import org.comp2059.pong.breakout.BreakoutSnapshot;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;
import org.comp2059.pong.control.PongPreviewController;

/** Bounded menu artwork; only its visible classic demonstration owns an active clock. */
final class ModePreview extends Canvas implements AutoCloseable {
    private PongPreviewController classic;
    private final List<Point2D> trail = new ArrayList<>();
    private Snapshot previous;
    private boolean breakout;
    private boolean cooperative;
    private boolean started;
    private boolean closed;
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) { classic.pulse(); drawClassic(); }
    };

    ModePreview(boolean breakout, boolean cooperative) {
        super(508, 256);
        this.breakout = breakout;
        this.cooperative = cooperative;
        setMouseTransparent(true);
        renderSelection();
    }

    void select(boolean boss, boolean coop) {
        if (closed) return;
        stopClassic();
        breakout = boss;
        cooperative = coop;
        renderSelection();
        if (started && !breakout) startClassic();
    }

    void start() {
        if (closed) throw new IllegalStateException("The mode preview is closed");
        if (started) return;
        started = true;
        if (!breakout) startClassic();
    }

    void refreshAppearance() {
        if (breakout) {
            try (BreakoutSession sample = new BreakoutSession(cooperative, false)) { drawBreakout(sample.snapshot()); }
        } else drawClassic();
    }

    private void startClassic() {
        classic.start();
        timer.start();
    }

    private void renderSelection() {
        if (breakout) {
            setAccessibleText("Breakout encounter illustration; shields and Boss on the right");
            try (BreakoutSession sample = new BreakoutSession(cooperative, false)) {
                drawBreakout(sample.snapshot());
            }
        } else {
            setAccessibleText("Independent automatic Classic Pong demonstration");
            classic = new PongPreviewController(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
            drawClassic();
        }
    }

    private GraphicsContext background() {
        GraphicsContext g = getGraphicsContext2D();
        g.setFill(BackgroundTheme.courtColour(this));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setStroke(Color.web(MenuStyle.BOSS_ARMOUR, .13));
        g.setLineWidth(.5);
        for (int x = 24; x < getWidth(); x += 24) g.strokeLine(x, 0, x, getHeight());
        for (int y = 24; y < getHeight(); y += 24) g.strokeLine(0, y, getWidth(), y);
        g.setStroke(Color.web(MenuStyle.BOSS_ARMOUR));
        g.setLineWidth(1);
        g.strokeRect(.5, .5, getWidth() - 1, getHeight() - 1);
        return g;
    }

    private void drawClassic() {
        Snapshot state = classic.snapshot();
        if (previous != null) {
            if (previous.getLeftScore() != state.getLeftScore()
                    || previous.getRightScore() != state.getRightScore()
                    || previous.getOptions().hasPowerUps() != state.getOptions().hasPowerUps()) trail.clear();
            else if (previous.getBallX() != state.getBallX() || previous.getBallY() != state.getBallY()) {
                trail.add(new Point2D(previous.getBallX(), previous.getBallY()));
                if (trail.size() > 6) trail.remove(0);
            }
        }
        GraphicsContext g = background();
        g.setStroke(Color.web(MenuStyle.MENU_MUTED, .5));
        g.setLineDashes(6, 9);
        g.strokeLine(getWidth() / 2, 12, getWidth() / 2, getHeight() - 12);
        g.setLineDashes();
        g.save();
        double scale = (getHeight() - 20) / PongView.FIELD_HEIGHT;
        g.translate((getWidth() - PongView.FIELD_WIDTH * scale) / 2, 10);
        g.scale(scale, scale);
        if (!UiRuntime.settings(this).reducedMotion) PongArtwork.paintTrail(g, trail, state.getBallRadius());
        PongArtwork.paintActors(g, state);
        g.restore();
        previous = state;
    }

    private void drawBreakout(BreakoutSnapshot state) {
        GraphicsContext g = background();
        g.save();
        double scale = (getHeight() - 20) / BreakoutSession.HEIGHT;
        g.translate((getWidth() - BreakoutSession.WIDTH * scale) / 2, 10);
        g.scale(scale, scale);
        for (Body brick : state.bricks) BossArtwork.shield(g, brick);
        BossArtwork.paint(g, state);
        for (int i = 0; i < state.paddles.size(); i++) {
            Body paddle = state.paddles.get(i);
            g.setFill(Color.web(i == 0 ? MenuStyle.MENU_MINT : MenuStyle.MENU_APRICOT));
            g.fillRoundRect(paddle.x, paddle.y, paddle.width, paddle.height, 4, 4);
        }
        g.setFill(Color.web(MenuStyle.MENU_TEXT));
        g.fillOval(state.ball.x, state.ball.y, state.ball.width, state.ball.height);
        g.restore();
    }

    private void stopClassic() {
        timer.stop();
        if (classic != null) { classic.close(); classic = null; }
        trail.clear();
        previous = null;
    }

    @Override public void close() {
        if (!closed) { closed = true; stopClassic(); }
    }
}
