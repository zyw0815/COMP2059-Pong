package org.comp2059.pong.fx;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Point2D;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PowerUpField;

/** Caches bounded court artwork and paints real model positions inside it. */
final class PongArtwork {
    static final int WIDTH = 500;
    static final int HEIGHT = 280;
    private static final double SCALE = (WIDTH - 48.0) / PongView.FIELD_WIDTH;
    private static final double TOP = (HEIGHT - PongView.FIELD_HEIGHT * SCALE) / 2;
    private static final Map<String, Image> PADDLE_IMAGES = new HashMap<>();
    private static Image background;
    private static Image court;

    private PongArtwork() { }

    static ImageView background() {
        if (background == null) background = createBackground();
        return new ImageView(background);
    }

    static ImageView image() {
        if (court == null) {
            Canvas canvas = new Canvas(WIDTH, HEIGHT);
            GraphicsContext graphics = canvas.getGraphicsContext2D();
            graphics.drawImage(background().getImage(), 0, 0);
            GameSession sample = new GameSession();
            sample.reset(PongView.FIELD_WIDTH, PongView.FIELD_HEIGHT);
            paint(graphics, sample.snapshot(), Collections.emptyList());
            court = snapshot(canvas);
        }
        ImageView image = new ImageView(court);
        image.setAccessibleText("Classic Pong court illustration");
        return image;
    }

    static Region staticPreview() {
        ImageView illustration = image();
        illustration.setPreserveRatio(true);
        VBox content = new VBox(18, MenuStyle.label(ClassicPongPreview.MODE_NAME, 28,
                MenuStyle.MENU_TEXT, false), illustration);
        content.setMouseTransparent(true);
        return MenuStyle.centeredPreview(content);
    }

    static ImageView paddleImage(String colour) {
        Image cached = PADDLE_IMAGES.get(colour);
        if (cached == null) {
            Canvas canvas = new Canvas(10, 29);
            GraphicsContext graphics = canvas.getGraphicsContext2D();
            graphics.setFill(Color.web(colour));
            graphics.fillRoundRect(0, 0, 10, 29, 4, 4);
            cached = snapshot(canvas);
            PADDLE_IMAGES.put(colour, cached);
        }
        ImageView image = new ImageView(cached);
        image.setMouseTransparent(true);
        return image;
    }

    static void paint(GraphicsContext graphics, GameSession.Snapshot state, List<Point2D> trail) {
        graphics.save();
        graphics.translate(24, TOP);
        graphics.scale(SCALE, SCALE);
        paintTrail(graphics, trail, 5);
        paintActors(graphics, state);
        graphics.restore();
    }

    static void paintTrail(GraphicsContext graphics, List<Point2D> trail, double radius) {
        for (int i = 0; i < trail.size(); i++) {
            Point2D point = trail.get(i);
            graphics.setFill(Color.web(MenuStyle.MENU_MINT, (i + 1) * 0.025));
            graphics.fillOval(point.getX() - radius, point.getY() - radius, radius * 2, radius * 2);
        }
    }

    static void paintActors(GraphicsContext graphics, GameSession.Snapshot state) {
        PowerUpIcons.paintPaddle(graphics, state, 0);
        PowerUpIcons.paintPaddle(graphics, state, 1);
        PowerUpField.Item item = state.getItem();
        if (item != null) PowerUpIcons.paint(graphics, item.getType(), item.getX(), item.getY(),
                PowerUpField.RADIUS * 2.0);
        int radius = state.getBallRadius();
        graphics.setFill(PowerUpIcons.ballColour(state.getBallFlightMultiplier()));
        graphics.fillOval(state.getBallX() - (double) radius, state.getBallY() - (double) radius,
                radius * 2.0, radius * 2.0);
    }

    private static Image createBackground() {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.web(MenuStyle.PREVIEW_BACKGROUND));
        graphics.fillRect(0, 0, WIDTH, HEIGHT);
        graphics.setStroke(Color.web("#405268", 0.16));
        graphics.setLineWidth(0.5);
        for (int x = 24; x <= WIDTH - 24; x += 32) graphics.strokeLine(x, 20, x, HEIGHT - 20.0);
        for (int y = 20; y <= HEIGHT - 20; y += 32) graphics.strokeLine(24, y, WIDTH - 24.0, y);
        graphics.setStroke(Color.web("#6c8095", 0.42));
        graphics.setLineWidth(1);
        graphics.setLineDashes(6, 9);
        graphics.strokeLine(WIDTH / 2.0, 20, WIDTH / 2.0, HEIGHT - 20.0);
        graphics.setLineDashes();
        graphics.setStroke(Color.web("#344456"));
        graphics.strokeRect(0.5, 0.5, WIDTH - 1.0, HEIGHT - 1.0);
        return snapshot(canvas);
    }

    private static Image snapshot(Canvas canvas) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null);
    }
}
