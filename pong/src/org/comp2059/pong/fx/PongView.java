package org.comp2059.pong.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PlayfieldBounds;

/** Draws immutable session data without modifying game rules or geometry. */
final class PongView extends BorderPane {
    static final int FIELD_WIDTH = 790;
    static final int FIELD_HEIGHT = 419;
    final Canvas canvas = new Canvas(FIELD_WIDTH, FIELD_HEIGHT);
    final Button start = new Button("Start Game");
    final Button reset = new Button("Reset");
    final Button leave = new Button("Leave Game");
    private final Label scores = new Label();
    private final Label status = new Label();

    PongView() {
        setPadding(new Insets(12));
        HBox controls = new HBox(14, start, reset, leave, scores);
        controls.setAlignment(Pos.CENTER_LEFT);
        BorderPane.setMargin(controls, new Insets(0, 0, 10, 0));
        setTop(controls);
        canvas.setFocusTraversable(true);
        setCenter(canvas);
        Label instructions = new Label("Q / A: left paddle     Up / Down: right paddle");
        VBox footer = new VBox(5, status, instructions);
        BorderPane.setMargin(footer, new Insets(10, 0, 0, 0));
        setBottom(footer);
    }

    void render(GameSession.Snapshot state, boolean running, boolean waiting) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.BLACK);
        graphics.fillRect(0, 0, FIELD_WIDTH, FIELD_HEIGHT);
        PlayfieldBounds bounds = state.getPlayfield();
        graphics.setStroke(Color.GREEN);
        graphics.setLineWidth(2);
        graphics.strokeRect(bounds.getLeft(), bounds.getTop(),
                bounds.getRight() - (double) bounds.getLeft(), bounds.getBottom() - (double) bounds.getTop());
        graphics.setFill(Color.WHITE);
        drawPaddle(graphics, state.getLeftPaddle());
        drawPaddle(graphics, state.getRightPaddle());
        int radius = state.getBallRadius();
        graphics.fillOval(state.getBallX() - (double) radius, state.getBallY() - (double) radius,
                radius * 2.0, radius * 2.0);
        start.setDisable(running);
        reset.setDisable(!running);
        status.setText(statusText(running, waiting));
    }

    void showScores(int left, int right) {
        scores.setText("Player 1: " + left + "     Player 2: " + right);
    }

    private static String statusText(boolean running, boolean waiting) {
        if (!running) {
            return "Ready - press Start Game";
        }
        return waiting ? "Waiting for the next serve - paddles remain active" : "Playing";
    }

    private void drawPaddle(GraphicsContext graphics, GameSession.PaddleState paddle) {
        graphics.fillRect(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());
    }
}
