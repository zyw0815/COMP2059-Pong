package org.comp2059.pong.fx;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.comp2059.pong.breakout.BreakoutPreviewController;
import org.comp2059.pong.control.PongPreviewController;

/** Five silent, isolated live demonstrations; only the visible game advances. */
final class HomePreview extends VBox implements AutoCloseable {
    private static final double COURT_WIDTH = 615.6;
    private static final double COURT_HEIGHT = COURT_WIDTH * PongView.FIELD_HEIGHT / PongView.FIELD_WIDTH;
    private static final String[] TITLES = {"Classic Pong", "Classic Pong (Power-ups)", "Breakout (Solo)", "Breakout (Co-op)", "Boss Encounter"};
    private final PongPreviewController game = new PongPreviewController(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
    private final BreakoutPreviewController[] encounters = {new BreakoutPreviewController(false, false),
            new BreakoutPreviewController(true, false), new BreakoutPreviewController(false, true)};
    private final ModePreview court = new ModePreview(false, false);
    private final Label title = MenuStyle.label(TITLES[0], 19.5, MenuStyle.MENU_TEXT, true);
    private final Button[] dots = new Button[5];
    private int selected;
    private long next;
    private boolean closed;
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            if (next == 0) next = now + 20_000_000_000L;
            if (now >= next) select((selected + 1) % TITLES.length, now);
            if (selected < 2) { game.selectVariant(selected == 1); game.pulse(); }
            else encounters[selected - 2].pulse(now);
            refreshAppearance();
        }
    };
    /** Creates five silent, isolated demonstrations with manual dot selectors and a twenty-second cycle. */
    HomePreview() {
        super(11); setMaxSize(COURT_WIDTH, Region.USE_PREF_SIZE);
        HBox indicators = new HBox(0); indicators.setAlignment(Pos.CENTER_RIGHT);
        for (int i = 0; i < dots.length; i++) {
            final int at = i;
            Button dot = new Button(); dots[i] = dot; dot.getStyleClass().add("preview-dot");
            javafx.scene.shape.Circle circle = new javafx.scene.shape.Circle(3); dot.setGraphic(circle);
            dot.setAccessibleText(TITLES[i]); dot.setMinSize(20, 24); dot.setMaxSize(20, 24);
            dot.setFocusTraversable(true); dot.setOnAction(e -> select(at, System.nanoTime()));
            dot.focusedProperty().addListener((p, old, value) -> updateDots());
            dot.hoverProperty().addListener((p, old, value) -> updateDots()); indicators.getChildren().add(dot);
        }
        Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
        HBox heading = new HBox(8, title, space, indicators); heading.setAlignment(Pos.CENTER_LEFT);
        court.setWidth(COURT_WIDTH); court.setHeight(COURT_HEIGHT);
        getChildren().addAll(heading, court); select(0, System.nanoTime());
    }
    private void select(int index, long now) {
        selected = index; next = now + 20_000_000_000L; title.setText(TITLES[index]);
        if (index < 2) game.selectVariant(index == 1);
        game.setVisible(index < 2);
        for (int i = 0; i < encounters.length; i++) encounters[i].setVisible(index == i + 2);
        updateDots(); refreshAppearance();
    }
    private void updateDots() {
        for (int i = 0; i < dots.length; i++) {
            Button dot = dots[i]; if (dot == null) continue;
            javafx.scene.shape.Circle circle = (javafx.scene.shape.Circle) dot.getGraphic();
            circle.setRadius(i == selected || dot.isFocused() || dot.isHover() ? 4 : 3);
            BackgroundTheme theme = BackgroundTheme.current(getScene());
            String colour = dot.isFocused() || dot.isHover() ? theme.accent : theme.edge;
            if (i == selected) colour = "#f4f3ef";
            circle.setFill(Color.web(colour));
        }
    }
    /** Redraws the current real-game snapshot and dot states using the selected theme. */
    void refreshAppearance() {
        if (closed) return;
        updateDots();
        if (selected < 2) court.render(game.snapshot()); else court.render(encounters[selected - 2].snapshot());
    }
    /**
     * Returns the manual selectors in demonstration order.
     * @return the five dot buttons for menu keyboard navigation
     */
    java.util.List<Button> controls() { return java.util.Arrays.asList(dots); }
    /**
     * Wraps this preview at its preferred size in a centred content region.
     * @return a new expanding wrapper around this preview
     */
    Region view() { return MenuStyle.centeredPreview(this); }
    /**
     * Starts the classic demonstration and animation timer.
     * @throws IllegalStateException if this preview has been closed
     */
    void start() {
        if (closed) throw new IllegalStateException("Preview closed");
        game.start(); timer.start();
    }
    @Override public void close() {
        closed = true; timer.stop(); game.close(); court.close();
        for (BreakoutPreviewController encounter : encounters) encounter.close();
        for (Button dot : dots) dot.setOnAction(null);
    }
}
