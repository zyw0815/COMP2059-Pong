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
    private final Canvas classic = new Canvas(MenuStyle.PREVIEW_WIDTH, MenuStyle.PREVIEW_HEIGHT);
    private final ModePreview encounter = new ModePreview(true, false);
    private final Label title = MenuStyle.label(TITLES[0], 19.5, MenuStyle.MENU_TEXT, true);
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
        super(11); setMaxSize(MenuStyle.PREVIEW_WIDTH, Region.USE_PREF_SIZE);
        HBox indicators = new HBox(0); indicators.setAlignment(Pos.CENTER_RIGHT);
        for (int i = 0; i < dots.length; i++) {
            final int at = i;
            Button dot = new Button(); dots[i] = dot;
            javafx.scene.shape.Circle circle = new javafx.scene.shape.Circle(3);
            circle.getStyleClass().add("slide-dot"); dot.setGraphic(circle);
            dot.setAccessibleText(TITLES[i]); dot.setMinSize(20, 24); dot.setMaxSize(20, 24);
            dot.setFocusTraversable(true); dot.setOnAction(e -> select(at, System.nanoTime())); indicators.getChildren().add(dot);
        }
        Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
        HBox heading = new HBox(8, title, space, indicators); heading.setAlignment(Pos.CENTER_LEFT);
        encounter.setWidth(MenuStyle.PREVIEW_WIDTH); encounter.setHeight(MenuStyle.PREVIEW_HEIGHT);
        javafx.scene.layout.StackPane court = new javafx.scene.layout.StackPane(classic, encounter);
        getChildren().addAll(heading, court); select(0, System.nanoTime());
    }
    private void select(int index, long now) {
        selected = index; next = now + 20_000_000_000L; title.setText(TITLES[index]);
        classic.setVisible(index < 2); encounter.setVisible(index >= 2);
        if (index < 2) { game.selectVariant(index == 1); game.setVisible(true); }
        else { game.setVisible(false); encounter.select(true, index == 3); }
        for (int i = 0; i < dots.length; i++) {
            dots[i].setStyle("-fx-padding: 0;");
            dots[i].getGraphic().setStyle("-fx-fill: " + (i == index ? "-ink" : "-edge") + ";");
        }
        paint();
    }
    private void paint() {
        GraphicsContext g = classic.getGraphicsContext2D();
        g.setFill(BackgroundTheme.courtColour(classic)); g.fillRect(0, 0, classic.getWidth(), classic.getHeight());
        g.setStroke(Color.web(BackgroundTheme.current(getScene()).edge)); g.strokeRoundRect(.5, .5, classic.getWidth() - 1, classic.getHeight() - 1, 5, 5);
        g.setStroke(Color.web(BackgroundTheme.current(getScene()).edge, .46));
        g.strokeRect(13, 12, classic.getWidth() - 26, classic.getHeight() - 24);
        g.setLineDashes(4, 6); g.strokeLine(classic.getWidth() / 2, 16, classic.getWidth() / 2, classic.getHeight() - 16); g.setLineDashes();
        PongArtwork.paintPreview(classic, game.snapshot(), Collections.emptyList());
    }
    void refreshAppearance() { paint(); }
    java.util.List<Button> controls() { return java.util.Arrays.asList(dots); }
    Region view() { return MenuStyle.centeredPreview(this); }
    void start() { if (closed) { throw new IllegalStateException("Preview closed"); }
        game.start(); timer.start(); }
    @Override public void close() { closed = true; timer.stop(); game.close(); encounter.close(); for (Button dot : dots) dot.setOnAction(null); }
}
