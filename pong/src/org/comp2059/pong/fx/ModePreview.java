package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.GameSession.Snapshot;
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
        super(MenuStyle.PREVIEW_WIDTH, MenuStyle.PREVIEW_HEIGHT);
        this.breakout = breakout;
        this.cooperative = cooperative;
        setMouseTransparent(true);
        widthProperty().addListener((p, old, value) -> refreshAppearance());
        heightProperty().addListener((p, old, value) -> refreshAppearance());
        sceneProperty().addListener((p, old, value) -> refreshAppearance());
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
            drawBreakout();
        } else if (classic != null) drawClassic();
    }

    private void startClassic() {
        classic.start();
        timer.start();
    }

    private void renderSelection() {
        if (breakout) {
            setAccessibleText("Breakout encounter illustration; shields and Boss on the right");
            drawBreakout();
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
        Color edge = Color.web(BackgroundTheme.current(getScene()).edge);
        g.setStroke(edge); g.setLineWidth(1);
        g.strokeRoundRect(.5, .5, getWidth() - 1, getHeight() - 1, 5, 5);
        g.setStroke(edge.deriveColor(0, 1, 1, .46));
        g.strokeRect(getWidth() * 15 / 640, getHeight() * 14 / 310,
                getWidth() * 610 / 640, getHeight() * 282 / 310);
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
        PongArtwork.paintPreview(this, state, UiRuntime.settings(this).reducedMotion ? Collections.emptyList() : trail);
        previous = state;
    }

    private void drawBreakout() {
        GraphicsContext g = background(); g.save();
        g.scale(getWidth() / 640, getHeight() / 310);
        for (int x = 0; x < 4; x++) for (int y = 0; y < 6; y++) {
            g.setFill(Color.web(MenuStyle.SHIELD_BLUE)); g.setStroke(Color.web(MenuStyle.SHIELD_EDGE));
            g.fillRoundRect(456.0 + x * 22, 48.0 + y * 31, 17, 24, 2, 2);
            g.strokeRoundRect(456.0 + x * 22, 48.0 + y * 31, 17, 24, 2, 2);
        }
        g.setFill(Color.web(MenuStyle.BOSS_ARMOUR)); g.setStroke(Color.web(MenuStyle.BOSS_LIGHT));
        g.beginPath(); g.moveTo(582, 138); g.lineTo(600, 138); g.lineTo(608, 146);
        g.lineTo(608, 216); g.lineTo(600, 224); g.lineTo(582, 224); g.closePath(); g.fill(); g.stroke();
        g.setFill(Color.web(MenuStyle.MENU_TEXT)); g.fillOval(589, 173, 12, 12);
        g.setFill(Color.web(MenuStyle.BOSS_ARMOUR)); g.fillOval(593, 177, 4, 4);
        g.setFill(Color.web(MenuStyle.MENU_MINT)); g.fillRoundRect(27, 127, 7, 56, 2, 2);
        if (cooperative) { g.setFill(Color.web(MenuStyle.MENU_APRICOT)); g.fillRoundRect(56, 91, 7, 56, 2, 2); }
        g.setFill(Color.web(MenuStyle.MENU_TEXT)); g.fillOval(259, 156, 8, 8);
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
