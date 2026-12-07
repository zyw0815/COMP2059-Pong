package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.Group;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.comp2059.pong.GameSession.Snapshot;
import org.comp2059.pong.control.PongPreviewController;

/** Renders an isolated automatic classic game; one home page owns its lifetime. */
final class ClassicPongPreview extends VBox implements MenuPreview {
    static final String MODE_NAME = "Classic Pong";
    private final PongPreviewController game;
    private final Label title = MenuStyle.label(MODE_NAME, 28, MenuStyle.MENU_TEXT, false);
    private final Canvas actors = new Canvas(PongArtwork.WIDTH, PongArtwork.HEIGHT);
    private final List<Point2D> trail = new ArrayList<>();
    private final AnimationTimer animation = new AnimationTimer() {
        @Override
        public void handle(long now) {
            game.pulse();
            render();
        }
    };
    private Snapshot previous;
    private boolean closed;

    ClassicPongPreview() {
        this(new PongPreviewController(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT));
    }

    ClassicPongPreview(PongPreviewController game) {
        super(18);
        this.game = game;
        StackPane court = new StackPane(PongArtwork.background(), actors);
        court.setMinSize(PongArtwork.WIDTH, PongArtwork.HEIGHT);
        court.setMaxSize(PongArtwork.WIDTH, PongArtwork.HEIGHT);
        Group scaled = new Group(court);
        StackPane frame = new StackPane(scaled);
        frame.setAlignment(Pos.TOP_LEFT);
        frame.setMinSize(0, 0);
        frame.prefHeightProperty().bind(widthProperty().multiply(
                PongArtwork.HEIGHT / (double) PongArtwork.WIDTH));
        scaled.scaleXProperty().bind(widthProperty().divide(PongArtwork.WIDTH));
        scaled.scaleYProperty().bind(scaled.scaleXProperty());
        // Scale around the top-left so both variants keep exactly the same layout baseline.
        scaled.translateXProperty().bind(widthProperty().subtract(PongArtwork.WIDTH).divide(2));
        scaled.translateYProperty().bind(frame.prefHeightProperty().subtract(PongArtwork.HEIGHT).divide(2));
        getChildren().addAll(title, frame);
        setMinWidth(0);
        setMaxWidth(Double.MAX_VALUE);
        setMouseTransparent(true);
        render();
    }

    @Override
    public Region view() {
        return this;
    }

    @Override
    public String modeName() {
        return game.snapshot().getOptions().hasPowerUps() ? MODE_NAME + " (Power-ups)" : MODE_NAME;
    }

    @Override
    public void start() {
        if (closed) throw new IllegalStateException("The preview view is closed");
        game.start();
        animation.start();
    }

    private void render() {
        Snapshot state = game.snapshot();
        title.setText(modeName());
        actors.setAccessibleText(modeName() + " automatic demonstration");
        if (previous != null && previous.getOptions().hasPowerUps() != state.getOptions().hasPowerUps()) {
            trail.clear();
        }
        if (previous != null) {
            if (previous.getLeftScore() != state.getLeftScore()
                    || previous.getRightScore() != state.getRightScore()) trail.clear();
            else if (previous.getBallX() != state.getBallX() || previous.getBallY() != state.getBallY()) {
                trail.add(new Point2D(previous.getBallX(), previous.getBallY()));
                if (trail.size() > 6) trail.remove(0);
            }
        }
        actors.getGraphicsContext2D().clearRect(0, 0, actors.getWidth(), actors.getHeight());
        PongArtwork.paint(actors.getGraphicsContext2D(), state, trail);
        previous = state;
    }

    /** Stops animation and disposes the isolated model exactly once. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            animation.stop();
            game.close();
            trail.clear();
        }
    }
}
