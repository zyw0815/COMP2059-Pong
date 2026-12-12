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

/** Draws immutable game data and owns the finite SCORE presentation, never scoring rules. */
final class PongView extends StackPane {
    /** Classic playfield width in model pixels. */
    static final int FIELD_WIDTH = 790;
    /** Classic playfield height in model pixels. */
    static final int FIELD_HEIGHT = 419;
    private static final long SCORE_NANOS = 3_000_000_000L;
    private static final long ENTER_NANOS = 200_000_000L;
    private static final long EXIT_NANOS = 300_000_000L;
    /** Playable-court canvas, also used as the gameplay focus target. */
    final Canvas canvas = new Canvas(FIELD_WIDTH, FIELD_HEIGHT);
    /** Pause-menu action that resumes the current game. */
    final Button resume = new Button("Resume");
    /** Pause-menu action that replaces the current game. */
    final Button newGame = new Button("New Game");
    /** Pause-menu action that leaves for the main menu. */
    final Button home = new Button("Exit to Main Menu");
    /** Result-overlay action that starts a fresh game. */
    final Button continueGame = new Button("New Game");
    /** Result-overlay action that returns to the main menu. */
    final Button mainMenu = new Button("Exit to Main Menu");
    private final BorderPane content = new BorderPane();
    private final Label leftName = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label rightName = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label effects = MenuStyle.label("", 12, MenuStyle.MENU_MUTED, false);
    private String firstName = "Player 1";
    private String secondName = "Player 2";
    private final Label recordNotice = MenuStyle.label("", 15, MenuStyle.MENU_MUTED, false);
    private final GameSounds sounds = new GameSounds(cue -> UiRuntime.sound(this, cue));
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
    private final VBox opening = GameOverlays.ready(openingNumber, openingRules);
    private final VBox point = new VBox(3, pointTitle, pointNumbers, pointCountdown);
    private final VBox result = new VBox(20, resultTitle, resultWinner, resultScore,
            new HBox(18, continueGame, mainMenu));
    private final VBox menu = GameOverlays.menu(resume, newGame, home);
    private final LongSupplier clock;
    private final CourtEffects courtEffects = new CourtEffects();
    private long pausedAt;
    private long pausedNanos;
    private RoundResult activeResult;
    private long resultStarted;
    private long goUntil;
    private boolean wasWaiting;

    /** Creates a classic view with the system monotonic presentation clock. */
    PongView() { this(System::nanoTime); }

    /**
     * Creates court and overlays with an injectable presentation clock.
     * @param clock monotonic time source in nanoseconds; menu pauses are subtracted internally
     */
    PongView(LongSupplier clock) {
        this.clock = clock;
        result.getChildren().add(recordNotice);
        resultWinner.setWrapText(true); resultWinner.setMaxWidth(900);
        resultWinner.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        pointTitle.setWrapText(true); pointTitle.setMaxWidth(306);
        pointTitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        for (Label label : new Label[] {leftName, rightName, effects, resultWinner, pointTitle}) UiText.verbatim(label);
        content.setPadding(new Insets(24));
        leftName.setMinWidth(FIELD_WIDTH / 2.0);
        rightName.setMinWidth(FIELD_WIDTH / 2.0);
        rightName.setAlignment(Pos.CENTER_RIGHT);
        HBox status = new HBox(leftName, rightName);
        status.setMinHeight(24);
        status.setMaxWidth(FIELD_WIDTH);
        BorderPane.setAlignment(status, Pos.CENTER);
        content.setTop(status);
        MenuStyle.gameButton(continueGame, true);
        MenuStyle.gameButton(mainMenu, false);
        canvas.setFocusTraversable(true);
        point.setAlignment(Pos.CENTER);
        point.setPadding(new Insets(12, 32, 12, 32));
        point.setMaxSize(370, 116);
        point.setStyle("-fx-background-color: -court; -fx-background-radius: 10; "
                + "-fx-border-color: -accent; -fx-border-radius: 10; -fx-border-width: 1;");
        point.setMouseTransparent(true);
        result.setAlignment(Pos.CENTER);
        result.setPadding(new Insets(32));
        result.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        result.managedProperty().bind(result.visibleProperty());
        for (Button action : new Button[] {continueGame, mainMenu}) action.setMinWidth(300);
        ((HBox) result.getChildren().get(3)).setAlignment(Pos.CENTER);
        result.setStyle(GameOverlays.MODAL_BACKGROUND);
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
        effects.setMinWidth(0); effects.setMaxWidth(Double.MAX_VALUE); effects.setWrapText(true);
        HBox.setHgrow(effects, javafx.scene.layout.Priority.ALWAYS);
        HBox footer = new HBox(12, effects, pauseHint); footer.setAlignment(Pos.CENTER_LEFT); footer.setMinHeight(32);
        content.setBottom(footer);
        getChildren().addAll(content, result, menu);
        clearPresentation();
    }

    /**
     * Renders immutable game state and updates countdown, score and result overlays.
     * Also consumes new sound events and resolved contacts on the JavaFX thread.
     * @param state current classic game snapshot
     * @param running whether the controller is running
     * @param waiting whether the controller is waiting to serve
     * @param seconds whole countdown seconds remaining
     */
    void render(GameSession.Snapshot state, boolean running, boolean waiting, int seconds) {
        options = state.getOptions();
        sounds.classic(state);
        leftName.setText(playerName(1));
        String level = options.getDifficulty() == PongOptions.Difficulty.EASY ? "Easy" : "Hard";
        rightName.setText(options.isComputer() ? UiText.text(this, "Computer / " + level) : secondName);
        effects.setText(effectText(state));
        long now = presentationNow();
        if (waiting || !running || state.getGameWinner() != 0) courtEffects.clear();
        else courtEffects.update(state.getBallX(), state.getBallY(), state.getImpacts(), now, !isMenuVisible());
        drawCourt(state);
        resume.setDisable(!running || state.getGameWinner() != 0);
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

    /**
     * Starts the finite SCORE presentation for one completed rally.
     * @param completed immutable result delivered by the round observer
     */
    void showRound(RoundResult completed) {
        courtEffects.clear();
        activeResult = completed;
        resultStarted = presentationNow();
        String action = options.isComputer() && completed.getScoringPlayer() == 1 ? " score" : " scores";
        pointTitle.setText(UiRuntime.settings(this).chinese ? "得分  ·  " + playerName(completed.getScoringPlayer()) + " 得分" : "SCORE  ·  " + playerName(completed.getScoringPlayer()) + action);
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
        if (UiRuntime.settings(this).reducedMotion) progress = 1;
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
        resultWinner.setText(playerName(state.getGameWinner()) + (UiRuntime.settings(this).chinese ? " 获胜" : action));
        resultScore.setText("Final score  " + state.getLeftScore() + " : " + state.getRightScore());
        result.setVisible(true);
        if (first && !menu.isVisible()) continueGame.requestFocus();
    }

    /**
     * Reports whether SCORE has finished or has not yet started.
     * @return true when the point overlay is hidden
     */
    boolean isScoreHidden() { return !point.isVisible(); }
    /**
     * Reports whether the terminal game result is displayed.
     * @return visibility of the result overlay
     */
    boolean isResultVisible() { return result.isVisible(); }

    /** Clears ball effects, score/result overlays and opening feedback for a new presentation. */
    void clearPresentation() {
        courtEffects.clear();
        activeResult = null;
        point.setVisible(false);
        result.setVisible(false);
        opening.setVisible(false);
        go.setVisible(false);
        wasWaiting = false;
        goUntil = 0;
        updateBackdrop();
    }

    /**
     * Reports whether the pause menu is displayed.
     * @return visibility of the game menu
     */
    boolean isMenuVisible() { return menu.isVisible(); }

    /**
     * Shows or hides the pause menu and freezes or resumes presentation time.
     * @param visible whether to display the menu
     */
    void setMenuVisible(boolean visible) {
        if (visible == menu.isVisible()) return;
        if (visible) pausedAt = clock.getAsLong();
        else pausedNanos += Math.max(0, clock.getAsLong() - pausedAt);
        menu.setVisible(visible);
        updateBackdrop();
    }

    private void updateBackdrop() {
        boolean obscured = menu.isVisible() || result.isVisible();
        content.setEffect(obscured && !UiRuntime.settings(this).reducedMotion ? backdropBlur : null);
        content.setMouseTransparent(obscured);
    }

    private long presentationNow() {
        return (menu.isVisible() ? pausedAt : clock.getAsLong()) - pausedNanos;
    }

    private void drawCourt(GameSession.Snapshot state) {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(BackgroundTheme.courtColour(canvas));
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
        graphics.setStroke(Color.web(BackgroundTheme.current(getScene()).edge));
        graphics.strokeRect(bounds.getLeft(), bounds.getTop(),
                bounds.getRight() - (double) bounds.getLeft(), bounds.getBottom() - (double) bounds.getTop());
        if (!UiRuntime.settings(this).reducedMotion) courtEffects.paintTrail(graphics, state.getBallRadius());
        PongArtwork.paintActors(graphics, state);
        if (!UiRuntime.settings(this).reducedMotion) courtEffects.paintRipples(graphics);
    }

    /**
     * Stores participant display names without translating their contents.
     * @param first player-one name
     * @param second player-two name, used when the opponent is not a computer
     */
    void setNames(String first, String second) { firstName = first; secondName = second; }

    /**
     * Updates result-overlay storage feedback.
     * @param text save or retry notice, or an empty string to clear it
     */
    void setRecordNotice(String text) { recordNotice.setText(text); }

    private String playerName(int player) { return player == 1 ? firstName : secondName; }

    private String effectText(GameSession.Snapshot state) {
        StringBuilder text = new StringBuilder();
        for (int player = 0; player < 2; player++) {
            String entry = playerEffect(state.getEffects(), player);
            if (entry.isEmpty()) continue;
            if (text.length() > 0) text.append("   ");
            text.append(entry);
        }
        double flight = state.getBallFlightMultiplier();
        if (Math.abs(flight - 1) > 1e-9) {
            if (text.length() > 0) text.append("   ");
            text.append(UiText.text(this, "Ball:")).append(" ")
                    .append(UiText.text(this, flight > 1 ? "FAST" : "SLOW"));
        }
        return text.toString();
    }
    private String playerEffect(PowerUpEffects.Snapshot state, int player) {
        Type size = state.getSizeType(player);
        Type shot = state.getShotType(player);
        if (size == null && shot == null) return "";
        BackgroundSettings mapping = UiRuntime.settings(this);
        int offset = player * 2;
        String owner = options.isComputer() && player == 1 ? UiText.text(this, "Computer")
                : mapping.keyName(offset) + "/" + mapping.keyName(offset + 1);
        StringBuilder text = new StringBuilder(owner + ": ");
        if (size != null) text.append(UiText.text(this, PowerUpIcons.name(size))).append(" ")
                .append(seconds(state.getSizeRemainingNanos(player))).append("s");
        if (shot != null) {
            if (size != null) text.append(" / ");
            text.append(UiText.text(this, PowerUpIcons.name(shot))).append(" ").append(UiText.text(this, "charged"));
        }
        return text.toString();
    }

    private static long seconds(long nanos) { return (nanos + 999_999_999L) / 1_000_000_000L; }

}
