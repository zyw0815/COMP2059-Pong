package org.comp2059.pong.fx;

import java.util.function.LongSupplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.comp2059.pong.GameSession;
import org.comp2059.pong.PlayfieldBounds;
import org.comp2059.pong.RoundResult;

/** Draws immutable game data and owns the finite SCORE presentation, never scoring rules. */
final class PongView extends BorderPane {
    static final int FIELD_WIDTH = 790;
    static final int FIELD_HEIGHT = 419;
    private static final long SCORE_NANOS = 3_000_000_000L;
    private static final long ENTER_NANOS = 200_000_000L;
    private static final long EXIT_NANOS = 300_000_000L;
    final Canvas canvas = new Canvas(FIELD_WIDTH, FIELD_HEIGHT);
    final Button start = new Button("Start Game");
    final Button reset = new Button("Reset");
    final Button leave = new Button("Leave Game");
    final Button continueGame = new Button("Next Game");
    final Button mainMenu = new Button("Main Menu");
    private final Label scores = MenuStyle.label("", 17, MenuStyle.MENU_TEXT, false);
    private final Label status = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label openingNumber = MenuStyle.label("3", 72, MenuStyle.MENU_TEXT, true);
    private final Label pointTitle = MenuStyle.label("SCORE", 15, MenuStyle.MENU_MINT, true);
    private final Label pointNumbers = MenuStyle.label("", 32, MenuStyle.MENU_TEXT, true);
    private final Label pointCountdown = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label resultTitle = MenuStyle.label("", 16, MenuStyle.MENU_MINT, true);
    private final Label resultWinner = MenuStyle.label("", 34, MenuStyle.MENU_TEXT, true);
    private final Label resultScore = MenuStyle.label("", 20, MenuStyle.MENU_TEXT, false);
    private final Label go = MenuStyle.label("GO", 42, MenuStyle.MENU_MINT, true);
    private final Label openingRules = MenuStyle.label("", 15, MenuStyle.MENU_TEXT, false);
    private final VBox opening = new VBox(8, MenuStyle.label("GET READY", 16, MenuStyle.MENU_MUTED, true),
            openingNumber, openingRules);
    private final VBox point = new VBox(3, pointTitle, pointNumbers, pointCountdown);
    private final VBox result = new VBox(14, resultTitle, resultWinner, resultScore,
            new HBox(14, continueGame, mainMenu));
    private final LongSupplier clock;
    private RoundResult activeResult;
    private long resultStarted;
    private long goUntil;
    private boolean wasWaiting;

    PongView() { this(System::nanoTime); }

    PongView(LongSupplier clock) {
        this.clock = clock;
        setPadding(new Insets(24));
        MenuStyle.gameButton(start, true);
        MenuStyle.gameButton(reset, false);
        MenuStyle.gameButton(leave, false);
        MenuStyle.gameButton(continueGame, true);
        MenuStyle.gameButton(mainMenu, false);
        HBox controls = new HBox(14, start, reset, leave, scores);
        controls.setAlignment(Pos.CENTER_LEFT);
        BorderPane.setMargin(controls, new Insets(0, 0, 10, 0));
        setTop(controls);
        canvas.setFocusTraversable(true);
        opening.setAlignment(Pos.CENTER);
        opening.setStyle("-fx-background-color: rgba(13,18,25,0.78);");
        opening.setMouseTransparent(true);
        point.setAlignment(Pos.CENTER);
        point.setPadding(new Insets(12, 32, 12, 32));
        point.setMaxSize(370, 116);
        point.setStyle("-fx-background-color: #18232f; -fx-background-radius: 10; "
                + "-fx-border-color: #79d8bc; -fx-border-radius: 10; -fx-border-width: 1;");
        point.setMouseTransparent(true);
        result.setAlignment(Pos.CENTER);
        ((HBox) result.getChildren().get(3)).setAlignment(Pos.CENTER);
        result.setStyle("-fx-background-color: rgba(13,18,25,0.94);");
        go.setMouseTransparent(true);
        go.setTranslateY(-65);
        StackPane court = new StackPane(canvas, opening, go, result, point);
        court.setClip(new Rectangle(FIELD_WIDTH, FIELD_HEIGHT));
        court.setMinSize(FIELD_WIDTH, FIELD_HEIGHT);
        court.setPrefSize(FIELD_WIDTH, FIELD_HEIGHT);
        court.setMaxSize(FIELD_WIDTH, FIELD_HEIGHT);
        StackPane.setAlignment(point, Pos.TOP_CENTER);
        StackPane.setMargin(point, new Insets(16, 0, 0, 0));
        setCenter(court);
        Label instructions = MenuStyle.label("Q / A: left paddle     Up / Down: right paddle", 12,
                MenuStyle.MENU_MUTED, false);
        VBox footer = new VBox(5, status, instructions);
        BorderPane.setMargin(footer, new Insets(10, 0, 0, 0));
        setBottom(footer);
        clearPresentation();
    }

    void render(GameSession.Snapshot state, boolean running, boolean waiting, int seconds) {
        drawCourt(state);
        scores.setText("P1  " + state.getLeftScore() + " : " + state.getRightScore()
                + "  P2     Games " + state.getLeftGames() + " : " + state.getRightGames());
        start.setDisable(running || state.getGameWinner() != 0);
        reset.setDisable(!running && state.getLeftScore() + state.getRightScore()
                + state.getLeftGames() + state.getRightGames() == 0);
        long now = clock.getAsLong();
        if (wasWaiting && !waiting && running) goUntil = now + 250_000_000L;
        wasWaiting = waiting;
        opening.setVisible(running && waiting && state.getLastResult() == null);
        openingNumber.setText(seconds > 0 ? Integer.toString(seconds) : "GO");
        openingRules.setText("First to 11, win by 2  ·  Best of " + state.getBestOf());
        updatePoint(now, seconds);
        go.setVisible(running && !waiting && now < goUntil);
        boolean completed = state.getGameWinner() != 0 && isScoreHidden();
        if (completed) showResult(state);
        else result.setVisible(false);
        status.setText(statusText(state, running, waiting, seconds));
    }

    void showRound(RoundResult completed) {
        activeResult = completed;
        resultStarted = clock.getAsLong();
        pointTitle.setText("SCORE  ·  Player " + completed.getScoringPlayer() + " scores");
        pointNumbers.setText(completed.getLeftScore() + " : " + completed.getRightScore());
        point.setVisible(true);
        point.setOpacity(0);
        point.setTranslateY(-116);
        result.setVisible(false);
    }

    private void updatePoint(long now, int seconds) {
        if (activeResult == null || !point.isVisible()) return;
        long elapsed = Math.max(0, now - resultStarted);
        if (elapsed >= SCORE_NANOS) {
            point.setVisible(false);
            return;
        }
        double progress = Math.min(1, Math.min(elapsed / (double) ENTER_NANOS,
                (SCORE_NANOS - elapsed) / (double) EXIT_NANOS));
        point.setOpacity(progress);
        point.setTranslateY(-116 * (1 - progress));
        if (activeResult.isGameComplete()) pointCountdown.setText("Game complete");
        else if (seconds > 0) pointCountdown.setText("Next serve in " + seconds);
        else pointCountdown.setText("GO");
    }

    private void showResult(GameSession.Snapshot state) {
        boolean first = !result.isVisible();
        boolean matchComplete = state.getMatchWinner() != 0;
        resultTitle.setText(matchComplete ? "MATCH COMPLETE" : "GAME COMPLETE");
        resultWinner.setText("Player " + state.getGameWinner() + " wins");
        resultScore.setText("Points  " + state.getLeftScore() + " : " + state.getRightScore()
                + "     Games  " + state.getLeftGames() + " : " + state.getRightGames());
        continueGame.setText(matchComplete ? "Play Again" : "Next Game");
        result.setVisible(true);
        if (first) continueGame.requestFocus();
    }

    boolean isScoreHidden() { return !point.isVisible(); }
    boolean isResultVisible() { return result.isVisible(); }

    void clearPresentation() {
        activeResult = null;
        point.setVisible(false);
        result.setVisible(false);
        opening.setVisible(false);
        go.setVisible(false);
        wasWaiting = false;
        goUntil = 0;
    }

    void showScores(int left, int right) {
        scores.setText("P1  " + left + " : " + right + "  P2");
    }

    private static String statusText(GameSession.Snapshot state, boolean running, boolean waiting, int seconds) {
        if (state.getGameWinner() != 0) return "Game complete - choose how to continue";
        if (!running) return "Ready - press Start Game";
        if (waiting) return "Next serve in " + seconds + " - paddles remain active";
        return "Playing";
    }

    private void drawCourt(GameSession.Snapshot state) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.web(MenuStyle.PREVIEW_BACKGROUND));
        graphics.fillRect(0, 0, FIELD_WIDTH, FIELD_HEIGHT);
        PlayfieldBounds bounds = state.getPlayfield();
        graphics.setStroke(Color.web("#405268", 0.16));
        graphics.setLineWidth(0.5);
        for (int x = 24; x < FIELD_WIDTH; x += 32) graphics.strokeLine(x, bounds.getTop(), x, bounds.getBottom());
        for (int y = 20; y < FIELD_HEIGHT; y += 32) graphics.strokeLine(bounds.getLeft(), y, bounds.getRight(), y);
        graphics.setStroke(Color.web("#6c8095", 0.42));
        graphics.setLineWidth(1);
        graphics.setLineDashes(6, 9);
        double centre = (bounds.getLeft() + (double) bounds.getRight()) / 2;
        graphics.strokeLine(centre, bounds.getTop(), centre, bounds.getBottom());
        graphics.setLineDashes();
        graphics.setStroke(Color.web("#344456"));
        graphics.strokeRect(bounds.getLeft(), bounds.getTop(),
                bounds.getRight() - (double) bounds.getLeft(), bounds.getBottom() - (double) bounds.getTop());
        graphics.setFill(Color.web(MenuStyle.MENU_MINT));
        drawPaddle(graphics, state.getLeftPaddle());
        graphics.setFill(Color.web(MenuStyle.MENU_APRICOT));
        drawPaddle(graphics, state.getRightPaddle());
        int radius = state.getBallRadius();
        graphics.setFill(Color.web(MenuStyle.MENU_TEXT));
        graphics.fillOval(state.getBallX() - (double) radius, state.getBallY() - (double) radius,
                radius * 2.0, radius * 2.0);
    }

    private void drawPaddle(GraphicsContext graphics, GameSession.PaddleState paddle) {
        graphics.fillRect(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());
    }
}
