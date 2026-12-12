package org.comp2059.pong.fx;

import java.util.Collections;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.breakout.BreakoutSession;
import org.comp2059.pong.breakout.BreakoutSnapshot;

/** Shared actual-game renderer; menu/setup samples are immutable and own no animation clock. */
final class ModePreview extends Canvas implements AutoCloseable {
    private GameSession.Snapshot classic;
    private BreakoutSnapshot encounter;
    private boolean closed;
    /**
     * Creates a static preview from game-model geometry.
     * @param breakout true for the Boss/brick court; false for classic Pong
     * @param cooperative whether the Boss sample includes both same-side paddles
     */
    ModePreview(boolean breakout, boolean cooperative) {
        super(MenuStyle.PREVIEW_WIDTH, MenuStyle.PREVIEW_HEIGHT);
        setMouseTransparent(true);
        widthProperty().addListener((p, old, value) -> refreshAppearance());
        heightProperty().addListener((p, old, value) -> refreshAppearance());
        sceneProperty().addListener((p, old, value) -> refreshAppearance());
        select(breakout, cooperative);
    }
    /**
     * Replaces the static sample with a fresh model snapshot.
     * Does nothing after the preview closes.
     * @param breakout true for the Boss/brick court; false for classic Pong
     * @param cooperative whether the Boss sample includes both same-side paddles
     */
    void select(boolean breakout, boolean cooperative) {
        if (closed) return;
        if (breakout) {
            try (BreakoutSession sample = new BreakoutSession(cooperative, false)) { encounter = sample.snapshot(); }
            classic = null; setAccessibleText("Static Breakout court preview");
        } else {
            GameSession sample = new GameSession(); sample.reset(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
            classic = sample.snapshot(); encounter = null; setAccessibleText("Static Classic Pong court preview");
        }
        refreshAppearance();
    }
    /**
     * Draws a supplied classic snapshot without advancing its game.
     * @param state classic game snapshot
     */
    void render(GameSession.Snapshot state) { classic = state; encounter = null; refreshAppearance(); }
    /**
     * Draws a supplied Boss snapshot without advancing its game.
     * @param state encounter snapshot
     */
    void render(BreakoutSnapshot state) { encounter = state; classic = null; refreshAppearance(); }
    /** Redraws the snapshot using the current theme and canvas size. */
    void refreshAppearance() {
        if (closed) return;
        GraphicsContext g = getGraphicsContext2D();
        g.setFill(BackgroundTheme.courtColour(this)); g.fillRect(0, 0, getWidth(), getHeight());
        Color edge = Color.web(BackgroundTheme.current(getScene()).edge);
        g.setStroke(edge); g.setLineWidth(1);
        g.strokeRoundRect(.5, .5, getWidth() - 1, getHeight() - 1, 5, 5);
        g.setStroke(edge.deriveColor(0, 1, 1, .46));
        g.strokeRect(13, 12, getWidth() - 26, getHeight() - 24);
        if (classic != null) {
            g.setLineDashes(4, 6); g.strokeLine(getWidth() / 2, 16, getWidth() / 2, getHeight() - 16); g.setLineDashes();
            PongArtwork.paintPreview(this, classic, Collections.emptyList());
        } else if (encounter != null) {
            g.save(); g.transform(PongArtwork.previewTransform(getWidth(), getHeight()));
            BreakoutArtwork.formation(g, encounter); BreakoutArtwork.actors(g, encounter); g.restore();
        }
    }
    @Override public void close() { closed = true; }
}
