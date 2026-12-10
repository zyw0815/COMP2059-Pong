package org.comp2059.pong.fx;

import java.util.Collections;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.comp2059.pong.control.PongPreviewController;

/** A five-mode selector: isolated live Classic variants and clearly named encounter illustrations. */
final class HomePreview extends VBox implements AutoCloseable {
    private static final String[] TITLES = {"Classic Pong", "Classic Pong (Power-ups)", "Breakout (Solo)", "Breakout (Co-op)", "Boss Encounter"};
    private final PongPreviewController game = new PongPreviewController(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
    private final Canvas classic = new Canvas(500, 280);
    private final ModePreview encounter = new ModePreview(true, false);
    private final Label title = MenuStyle.label(TITLES[0], 23, MenuStyle.MENU_TEXT, true);
    private final Button[] dots = new Button[5];
    private int selected;
    private long next;
    private boolean closed;
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            if (next == 0) next = now + 20_000_000_000L;
            if (now >= next) select((selected + 1) % TITLES.length, now);
            if (selected < 2) { game.selectVariant(selected == 1); game.pulse(); paint(); }
        }
    };
    HomePreview() {
        super(14); setMaxSize(500, Region.USE_PREF_SIZE);
        HBox indicators = new HBox(2); indicators.setAlignment(Pos.CENTER_RIGHT);
        for (int i = 0; i < dots.length; i++) {
            final int at = i;
            Button dot = new Button("●"); dots[i] = dot;
            dot.setAccessibleText(TITLES[i]); dot.setMinSize(22, 24); dot.setMaxSize(22, 24);
            dot.setFocusTraversable(true); dot.setOnAction(e -> select(at, System.nanoTime())); indicators.getChildren().add(dot);
        }
        Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
        HBox heading = new HBox(8, title, space, indicators); heading.setAlignment(Pos.CENTER_LEFT);
        encounter.setWidth(500); encounter.setHeight(280);
        javafx.scene.layout.StackPane court = new javafx.scene.layout.StackPane(classic, encounter);
        getChildren().addAll(heading, court); select(0, System.nanoTime());
    }
    private void select(int index, long now) {
        selected = index; next = now + 20_000_000_000L; title.setText(TITLES[index]);
        classic.setVisible(index < 2); encounter.setVisible(index >= 2);
        if (index < 2) { game.selectVariant(index == 1); game.setVisible(true); }
        else { game.setVisible(false); encounter.select(true, index == 3); }
        for (int i = 0; i < dots.length; i++) dots[i].setStyle("-fx-padding: 0; -fx-font-size: 12px; -fx-text-fill: "
                + (i == index ? "-accent" : "-edge") + ";");
        paint();
    }
    private void paint() {
        GraphicsContext g = classic.getGraphicsContext2D();
        g.setFill(BackgroundTheme.courtColour(classic)); g.fillRect(0, 0, 500, 280);
        g.setStroke(Color.web(BackgroundTheme.current(getScene()).edge)); g.strokeRect(.5, .5, 499, 279);
        g.setLineDashes(4, 6); g.strokeLine(250, 12, 250, 268); g.setLineDashes();
        PongArtwork.paint(g, game.snapshot(), Collections.emptyList());
    }
    java.util.List<Button> controls() { return java.util.Arrays.asList(dots); }
    Region view() { return MenuStyle.centeredPreview(this); }
    void start() { if (closed) { throw new IllegalStateException("Preview closed"); }
        game.start(); timer.start(); }
    @Override public void close() { closed = true; timer.stop(); game.close(); encounter.close(); for (Button dot : dots) dot.setOnAction(null); }
}
