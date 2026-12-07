package org.comp2059.pong.fx;

import java.util.function.LongSupplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.effect.GaussianBlur;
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
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.PowerUpEffects;
import org.comp2059.pong.PowerUpEffects.Type;
import org.comp2059.pong.PowerUpField;

/** Draws immutable game data and owns the finite SCORE presentation, never scoring rules. */
final class PongView extends StackPane {
    static final int FIELD_WIDTH = 790;
    static final int FIELD_HEIGHT = 419;
    private static final long SCORE_NANOS = 3_000_000_000L;
    private static final long ENTER_NANOS = 200_000_000L;
    private static final long EXIT_NANOS = 300_000_000L;
    final Canvas canvas = new Canvas(FIELD_WIDTH, FIELD_HEIGHT);
    final Button resume = new Button("Resume");
    final Button newGame = new Button("New Game");
    final Button home = new Button("Exit to Main Menu");
    final Button continueGame = new Button("New Game");
    final Button mainMenu = new Button("Exit to Main Menu");
    private final BorderPane content = new BorderPane();
    private final Label leftEffects = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label rightEffects = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private PongOptions options = PongOptions.DEFAULT;
    private final GaussianBlur backdropBlur = new GaussianBlur(12);
    private final Label openingNumber = MenuStyle.label("3", 72, MenuStyle.MENU_TEXT, true);
    private final Label pointTitle = MenuStyle.label("SCORE", 15, MenuStyle.MENU_MINT, true);
    private final Label pointNumbers = MenuStyle.label("", 32, MenuStyle.MENU_TEXT, true);
    private final Label pointCountdown = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label resultTitle = MenuStyle.label("", 36, MenuStyle.MENU_MINT, true);
    private final Label resultWinner = MenuStyle.label("", 44, MenuStyle.MENU_TEXT, true);
    private final Label resultScore = MenuStyle.label("", 26, MenuStyle.MENU_TEXT, false);
    private final Label go = MenuStyle.label("GO", 42, MenuStyle.MENU_MINT, true);
    private final Label openingRules = MenuStyle.label("", 20, MenuStyle.MENU_TEXT, false);
    private final VBox opening = new VBox(8, MenuStyle.label("GET READY", 32, MenuStyle.MENU_MUTED, true),
            openingNumber, openingRules);
    private final VBox point = new VBox(3, pointTitle, pointNumbers, pointCountdown);
    private final VBox result = new VBox(20, resultTitle, resultWinner, resultScore,
            new HBox(18, continueGame, mainMenu));
    private final VBox menu = new VBox(18, MenuStyle.label("GAME MENU", 36, MenuStyle.MENU_TEXT, true),
            resume, newGame, home, MenuStyle.label("Esc  ·  Close menu", 15, MenuStyle.MENU_MUTED, false));
    private final LongSupplier clock;
    private long pausedAt;
    private long pausedNanos;
    private RoundResult activeResult;
    private long resultStarted;
    private long goUntil;
    private boolean wasWaiting;

    PongView() { this(System::nanoTime); }

    PongView(LongSupplier clock) {
        this.clock = clock;
        content.setPadding(new Insets(24));
        leftEffects.setMinWidth(FIELD_WIDTH / 2.0);
        rightEffects.setMinWidth(FIELD_WIDTH / 2.0);
        rightEffects.setAlignment(Pos.CENTER_RIGHT);
        HBox status = new HBox(leftEffects, rightEffects);
        status.setMinHeight(24);
        status.setMaxWidth(FIELD_WIDTH);
        BorderPane.setAlignment(status, Pos.CENTER);
        content.setTop(status);
        MenuStyle.gameButton(resume, true);
        MenuStyle.gameButton(newGame, false);
        MenuStyle.gameButton(home, false);
        MenuStyle.gameButton(continueGame, true);
        MenuStyle.gameButton(mainMenu, false);
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-background-color: rgba(13,18,25,0.84);");
        menu.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        menu.managedProperty().bind(menu.visibleProperty());
        menu.setVisible(false);
        for (Button action : new Button[] {resume, newGame, home}) action.setMinWidth(300);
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
        result.setPadding(new Insets(32));
        result.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        result.managedProperty().bind(result.visibleProperty());
        for (Button action : new Button[] {continueGame, mainMenu}) action.setMinWidth(300);
        ((HBox) result.getChildren().get(3)).setAlignment(Pos.CENTER);
        result.setStyle("-fx-background-color: rgba(13,18,25,0.84);");
        go.setMouseTransparent(true);
        go.setTranslateY(-65);
        StackPane court = new StackPane(canvas, opening, go, point);
        court.setClip(new Rectangle(FIELD_WIDTH, FIELD_HEIGHT));
        court.setMinSize(FIELD_WIDTH, FIELD_HEIGHT);
        court.setPrefSize(FIELD_WIDTH, FIELD_HEIGHT);
        court.setMaxSize(FIELD_WIDTH, FIELD_HEIGHT);
        StackPane.setAlignment(point, Pos.TOP_CENTER);
        StackPane.setMargin(point, new Insets(16, 0, 0, 0));
        content.setCenter(court);
        Label pauseHint = MenuStyle.label("Esc  ·  Pause", 12, MenuStyle.MENU_MUTED, false);
        BorderPane.setAlignment(pauseHint, Pos.CENTER_RIGHT);
        content.setBottom(pauseHint);
        getChildren().addAll(content, result, menu);
        clearPresentation();
    }

    void render(GameSession.Snapshot state, boolean running, boolean waiting, int seconds) {
        options = state.getOptions();
        leftEffects.setText(playerName(1) + effectText(state.getEffects(), 0));
        String rightName = options.isComputer() ? "Computer / " + options.getDifficulty() : "Player 2";
        rightEffects.setText(rightName + effectText(state.getEffects(), 1));
        drawCourt(state);
        resume.setDisable(!running || state.getGameWinner() != 0);
        long now = presentationNow();
        if (wasWaiting && !waiting && running) goUntil = now + 250_000_000L;
        wasWaiting = waiting;
        opening.setVisible(running && waiting && state.getLastResult() == null);
        openingNumber.setText(seconds > 0 ? Integer.toString(seconds) : "GO");
        openingRules.setText("Single game  ·  First to 11, win by 2");
        updatePoint(now, seconds);
        go.setVisible(running && !waiting && now < goUntil);
        boolean completed = state.getGameWinner() != 0 && isScoreHidden();
        if (completed) showResult(state);
        else result.setVisible(false);
        updateBackdrop();
    }

    void showRound(RoundResult completed) {
        activeResult = completed;
        resultStarted = presentationNow();
        String action = options.isComputer() && completed.getScoringPlayer() == 1 ? " score" : " scores";
        pointTitle.setText("SCORE  ·  " + playerName(completed.getScoringPlayer()) + action);
        pointNumbers.setText(completed.getLeftScore() + " : " + completed.getRightScore());
        point.setVisible(true);
        point.setOpacity(0);
        point.setTranslateY(-116);
        result.setVisible(false);
        updateBackdrop();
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
        resultTitle.setText("GAME COMPLETE");
        String action = options.isComputer() && state.getGameWinner() == 1 ? " win" : " wins";
        resultWinner.setText(playerName(state.getGameWinner()) + action);
        resultScore.setText("Final score  " + state.getLeftScore() + " : " + state.getRightScore());
        result.setVisible(true);
        if (first && !menu.isVisible()) continueGame.requestFocus();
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
        updateBackdrop();
    }

    boolean isMenuVisible() { return menu.isVisible(); }

    void setMenuVisible(boolean visible) {
        if (visible == menu.isVisible()) return;
        if (visible) pausedAt = clock.getAsLong();
        else pausedNanos += Math.max(0, clock.getAsLong() - pausedAt);
        menu.setVisible(visible);
        updateBackdrop();
    }

    private void updateBackdrop() {
        boolean obscured = menu.isVisible() || result.isVisible();
        content.setEffect(obscured ? backdropBlur : null);
        content.setMouseTransparent(obscured);
    }

    private long presentationNow() {
        return (menu.isVisible() ? pausedAt : clock.getAsLong()) - pausedNanos;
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
        drawPaddle(graphics, state.getLeftPaddle(), state.getEffects().getShotType(0));
        graphics.setFill(Color.web(MenuStyle.MENU_APRICOT));
        drawPaddle(graphics, state.getRightPaddle(), state.getEffects().getShotType(1));
        PowerUpField.Item item = state.getItem();
        if (item != null) PowerUpIcons.paint(graphics, item.getType(), item.getX(), item.getY(),
                PowerUpField.RADIUS * 2.0);
        int radius = state.getBallRadius();
        graphics.setFill(Color.web(MenuStyle.MENU_TEXT));
        graphics.fillOval(state.getBallX() - (double) radius, state.getBallY() - (double) radius,
                radius * 2.0, radius * 2.0);
    }

    private String playerName(int player) {
        if (!options.isComputer()) return "Player " + player;
        return player == 1 ? "You" : "Computer";
    }

    private static String effectText(PowerUpEffects.Snapshot effects, int player) {
        String text = "";
        Type size = effects.getSizeType(player);
        Type shot = effects.getShotType(player);
        if (size != null) text += "  |  " + PowerUpIcons.name(size) + " "
                + seconds(effects.getSizeRemainingNanos(player)) + "s";
        if (shot != null) text += "  |  " + PowerUpIcons.name(shot) + " "
                + seconds(effects.getShotRemainingNanos(player)) + "s";
        return text;
    }

    private static long seconds(long nanos) { return (nanos + 999_999_999L) / 1_000_000_000L; }

    private void drawPaddle(GraphicsContext graphics, GameSession.PaddleState paddle, Type shot) {
        if (shot != null) graphics.setFill(PowerUpIcons.colour(shot));
        graphics.fillRect(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());
        if (shot == null) return;
        graphics.setStroke(Color.web(MenuStyle.MENU_TEXT));
        graphics.setLineWidth(1.5);
        graphics.strokeRect(paddle.getX() - 2.0, paddle.getY() - 2.0,
                paddle.getWidth() + 4.0, paddle.getHeight() + 4.0);
        double x = paddle.getX() + paddle.getWidth() / 2.0;
        double y = paddle.getY() + paddle.getHeight() / 2.0;
        if (shot == Type.FAST) {
            graphics.strokePolyline(new double[] {x + 2, x - 2, x + 2, x - 2},
                    new double[] {y - 10, y - 2, y + 2, y + 10}, 4);
        } else {
            graphics.strokeLine(x - 3, y - 4, x + 3, y - 4);
            graphics.strokeLine(x - 3, y + 4, x + 3, y + 4);
        }
    }
}
