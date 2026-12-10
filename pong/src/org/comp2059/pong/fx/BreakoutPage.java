package org.comp2059.pong.fx;

import java.util.Arrays;
import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.comp2059.pong.breakout.BreakoutController;
import org.comp2059.pong.breakout.BreakoutController.Input;
import org.comp2059.pong.breakout.BreakoutSession;
import org.comp2059.pong.breakout.BreakoutSession.State;
import org.comp2059.pong.breakout.BreakoutSnapshot;
import org.comp2059.pong.breakout.BreakoutSnapshot.Body;
import org.comp2059.pong.breakout.BreakoutSnapshot.Pickup;
import org.comp2059.pong.breakout.BreakoutSnapshot.Projectile;
import org.comp2059.pong.PowerUpEffects.Type;

/** Owns the Breakout renderer, frame timer, scene filters and explicitly disposed model controller. */
final class BreakoutPage extends FxPage {
    private final BreakoutController controller;
    private final GameSounds sounds = new GameSounds(this::playSound);
    private final CourtEffects courtEffects = new CourtEffects();
    private final Canvas canvas = new Canvas(BreakoutSession.WIDTH, BreakoutSession.HEIGHT);
    private final Label status = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label effects = MenuStyle.label("", 12, MenuStyle.MENU_MUTED, false);
    private final Label message = MenuStyle.label("", 36, MenuStyle.MENU_TEXT, true);
    private final Label core = MenuStyle.label("", 13, MenuStyle.MENU_MUTED, false);
    private final Label openingNumber = MenuStyle.label("3", 72, MenuStyle.MENU_TEXT, true);
    private final Label openingRules = MenuStyle.label("", 20, MenuStyle.MENU_TEXT, false);
    private final VBox opening = GameOverlays.ready(openingNumber, openingRules);
    private final Label go = MenuStyle.label("GO", 42, MenuStyle.MENU_MINT, true);
    private final BorderPane content = new BorderPane();
    private final GaussianBlur backdropBlur = new GaussianBlur(12);
    private int previousPhase;
    private boolean phaseTransition;
    private double transitionStartSeconds;
    private long goUntil;
    private final Button resume = new Button("Resume");
    private final Button retry = new Button("New Game");
    private final Button home = new Button("Exit to Main Menu");
    private final VBox overlay;
    private final StackPane modal;
    private final Runnable mainMenu;
    private final EventHandler<KeyEvent> pressed = event -> key(event, true);
    private final EventHandler<KeyEvent> released = event -> key(event, false);
    private final ChangeListener<Boolean> focus = (property, before, focused) -> {
        if (Boolean.FALSE.equals(focused)) {
            escapeDown = false;
            pause();
        }
    };
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) { controller.pulse(now); render(); }
    };
    private LocalRecords.Capture capture;
    private final Label recordNotice = MenuStyle.label("", 15, MenuStyle.MENU_MUTED, false);
    private Scene scene;
    private Stage stage;
    private MenuKeyboard keyboard;
    private State displayed;
    private boolean escapeDown;

    BreakoutPage(boolean cooperative, boolean items, Runnable newGame, Runnable mainMenu) {
        this(new StackPane(), cooperative, items, newGame, mainMenu);
    }

    private BreakoutPage(StackPane root, boolean cooperative, boolean items, Runnable newGame, Runnable mainMenu) {
        super(root);
        controller = new BreakoutController(new BreakoutSession(cooperative, items));
        this.mainMenu = mainMenu;
        content.setPadding(new Insets(24));
        status.setMinWidth(BreakoutSession.WIDTH / 2.0);
        core.setMinWidth(BreakoutSession.WIDTH / 2.0);
        core.setAlignment(Pos.CENTER_RIGHT);
        HBox header = new HBox(status, core);
        header.setMinHeight(24);
        header.setMaxWidth(BreakoutSession.WIDTH);
        BorderPane.setAlignment(header, Pos.CENTER);
        content.setTop(header);
        StackPane court = new StackPane(canvas, opening, go);
        court.setMinSize(BreakoutSession.WIDTH, BreakoutSession.HEIGHT);
        court.setPrefSize(BreakoutSession.WIDTH, BreakoutSession.HEIGHT);
        court.setMaxSize(BreakoutSession.WIDTH, BreakoutSession.HEIGHT);
        court.setClip(new Rectangle(BreakoutSession.WIDTH, BreakoutSession.HEIGHT));
        go.setTranslateY(-65);
        go.setMouseTransparent(true);
        content.setCenter(court);
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox footer = new HBox(12, effects, space,
                MenuStyle.label("Esc  ·  Pause", 12, MenuStyle.MENU_MUTED, false));
        footer.setAlignment(Pos.CENTER_RIGHT);
        content.setBottom(footer);
        overlay = GameOverlays.menu(resume, retry, home);
        // The same full-window container also presents terminal outcomes with Retry.
        overlay.getChildren().set(0, message);
        message.setText("GAME MENU");
        retry.setOnAction(event -> newGame.run());
        modal = new StackPane(overlay);
        modal.setVisible(false);
        modal.managedProperty().bind(modal.visibleProperty());
        root.getChildren().addAll(content, modal);
    }

    BreakoutPage(boolean cooperative, boolean items, Runnable newGame, Runnable mainMenu, LocalRecords.Capture capture) {
        this(cooperative, items, newGame, mainMenu);
        this.capture = capture;
        overlay.getChildren().add(recordNotice);
    }

    @Override
    void bind(Scene scene, Stage stage) {
        this.scene = scene;
        this.stage = stage;
        resume.setOnAction(event -> resume());
        home.setOnAction(event -> mainMenu.run());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, pressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, released);
        stage.focusedProperty().addListener(focus);
        render();
        timer.start();
    }

    private void key(KeyEvent event, boolean down) {
        if (event.getCode() == KeyCode.ESCAPE) {
            if (down && !escapeDown) {
                escapeDown = true;
                State state = controller.snapshot().state;
                if (state == State.PAUSED) resume();
                else if (state == State.WON || state == State.LOST) mainMenu.run();
                else pause();
            } else if (!down) {
                escapeDown = false;
            }
            event.consume();
            return;
        }
        Input input = action(event.getCode());
        if (input != null && !modal.isVisible()) {
            controller.input(input, down);
            event.consume();
        }
    }

    private Input action(KeyCode key) {
        Input[] inputs = {Input.REAR_UP, Input.REAR_DOWN, Input.FRONT_UP, Input.FRONT_DOWN};
        KeyCode[] keys = UiRuntime.settings(scene).keys;
        for (int i = 0; i < keys.length; i++) if (keys[i] == key) return inputs[i];
        return null;
    }

    private void pause() { controller.pause(); render(); }

    private void resume() { controller.resume(); render(); }

    private void playSound(SoundCue cue) { UiRuntime.sound(canvas, cue); }

    private void render() {
        BreakoutSnapshot state = controller.snapshot();
        sounds.boss(state);
        if (capture != null) { capture.boss(state.result); recordNotice.setText(capture.notice()); }
        if (state.state == State.SERVING || state.state == State.WON || state.state == State.LOST) {
            courtEffects.clear();
        } else {
            courtEffects.update(state.ball.x + state.ball.width / 2, state.ball.y + state.ball.height / 2,
                    state.impacts, state.activeNanos, state.state == State.PLAYING);
        }
        status.setText("Phase " + state.phase + " / 3  ·  Lives " + state.lives + "  ·  Score " + state.score);
        core.setText(state.phase == 3 ? "Core  " + state.bossHealth + " / " + BreakoutSession.CORE_HEALTH
                : "Boss  ·  Shielded");
        updateReady(state);
        effects.setText(effectText(state));
        draw(state);
        if (state.state != displayed) {
            displayed = state.state;
            updateOverlay(state);
        }
    }

    private String effectText(BreakoutSnapshot state) {
        StringBuilder text = new StringBuilder();
        for (int player = 0; player < (state.cooperative ? 2 : 1); player++) {
            String entry = playerEffect(state, player);
            if (entry.isEmpty()) continue;
            if (text.length() > 0) text.append("   ");
            text.append(entry);
        }
        if (state.flightSeconds > 0) text.append("   Ball: ")
                .append(state.flightMultiplier > 1 ? "FAST " : "SLOW ").append(seconds(state.flightSeconds)).append("s");
        return text.toString();
    }

    private String playerEffect(BreakoutSnapshot state, int player) {
        Type size = state.effects.getSizeType(player);
        Type shot = state.effects.getShotType(player);
        if (size == null && shot == null) return "";
        BackgroundSettings mapping = UiRuntime.settings(canvas);
        int offset = player * 2;
        StringBuilder text = new StringBuilder(mapping.keyName(offset) + "/" + mapping.keyName(offset + 1) + ": ");
        if (size != null) text.append(PowerUpIcons.name(size)).append(" ")
                .append(seconds(state.effects.getSizeRemainingNanos(player) / 1_000_000_000.0)).append("s");
        if (shot != null) {
            if (size != null) text.append(" / ");
            text.append(PowerUpIcons.name(shot)).append(" charged");
        }
        return text.toString();
    }

    private static long seconds(double remaining) { return (long) Math.ceil(remaining); }

    private void updateOverlay(BreakoutSnapshot state) {
        boolean visible = state.state == State.PAUSED || state.state == State.WON || state.state == State.LOST;
        modal.setVisible(visible);
        overlay.setVisible(visible);
        content.setEffect(visible && !UiRuntime.settings(canvas).reducedMotion ? backdropBlur : null);
        if (keyboard != null) { keyboard.close(); keyboard = null; }
        if (!visible || scene == null) return;
        boolean paused = state.state == State.PAUSED;
        resume.setVisible(paused);
        resume.setManaged(paused);
        retry.setText(paused ? "New Game" : "Retry");
        String result = state.state == State.WON ? "Core defeated" : "Out of lives";
        message.setText(paused ? "GAME MENU" : result);
        ((Label) overlay.getChildren().get(4)).setText(paused ? "Esc  ·  Close menu" : "Esc  ·  Main menu");
        keyboard = new MenuKeyboard(scene, Arrays.asList(resume, retry, home), paused ? resume : retry,
                paused ? this::resume : mainMenu);
    }

    private void draw(BreakoutSnapshot state) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(BackgroundTheme.courtColour(canvas));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setStroke(Color.web(MenuStyle.MENU_MUTED, .2));
        g.strokeRect(.5, .5, canvas.getWidth() - 1, canvas.getHeight() - 1);
        g.save();
        double transition = transitionProgress(state);
        g.setGlobalAlpha(phaseTransition && !UiRuntime.settings(canvas).reducedMotion ? .2 + .8 * transition : 1);
        for (Body brick : state.bricks) BossArtwork.shield(g, brick);
        BossArtwork.paint(g, state);
        g.restore();
        if (!UiRuntime.settings(canvas).reducedMotion) phasePulse(g, state, transition);
        if (!UiRuntime.settings(canvas).reducedMotion) courtEffects.paintTrail(g, state.ball.width / 2);
        for (int i = 0; i < state.paddles.size(); i++) {
            Body paddle = state.paddles.get(i);
            PowerUpIcons.paintPaddle(g, paddle.x, paddle.y, paddle.width, paddle.height,
                    i, state.effects.getShotType(i));
        }
        for (Pickup pickup : state.pickups) PowerUpIcons.paint(g, pickup.type,
                pickup.body.x + 12, pickup.body.y + 12, 24);
        drawHazards(g, state);
        g.setFill(PowerUpIcons.ballColour(state.flightMultiplier));
        g.fillOval(state.ball.x, state.ball.y, state.ball.width, state.ball.height);
        if (!UiRuntime.settings(canvas).reducedMotion) courtEffects.paintRipples(g);
    }

    private void updateReady(BreakoutSnapshot state) {
        if (previousPhase != 0 && state.phase != previousPhase) {
            phaseTransition = state.state == State.SERVING;
            transitionStartSeconds = state.serveSeconds;
        }
        previousPhase = state.phase;
        if (state.state == State.PLAYING && displayed == State.SERVING) {
            goUntil = state.activeNanos + 250_000_000L;
            phaseTransition = false;
        }
        opening.setVisible(state.state == State.SERVING);
        openingNumber.setText(Long.toString(seconds(state.serveSeconds)));
        BackgroundSettings keys = UiRuntime.settings(canvas);
        String one = keys.keyName(0) + " / " + keys.keyName(1);
        String two = keys.keyName(2) + " / " + keys.keyName(3);
        String controls;
        if (UiRuntime.settings(canvas).chinese) controls = state.cooperative ? "后拍：" + one + "     前拍：" + two : "移动：" + one;
        else controls = state.cooperative ? "Rear: " + one + "     Front: " + two : "Move: " + one;
        String phaseName = state.phase == 2 ? "PHASE 2  ·  SHIELDS REFORMING" : "PHASE 3  ·  CORE EXPOSED";
        openingRules.setText(phaseTransition ? phaseName : controls);
        go.setVisible(state.state == State.PLAYING && state.activeNanos < goUntil);
    }

    private double transitionProgress(BreakoutSnapshot state) {
        return Math.max(0, Math.min(1, (transitionStartSeconds - state.serveSeconds) / .75));
    }

    private void phasePulse(GraphicsContext g, BreakoutSnapshot state, double progress) {
        if (!phaseTransition || progress >= 1) return;
        double radius = 12 + 24 * progress;
        double x = state.boss.x + state.boss.width / 2;
        double y = state.boss.y + state.boss.height / 2;
        g.save();
        g.setStroke(Color.web(MenuStyle.MENU_TEXT, .22 * (1 - progress)));
        g.setLineWidth(1.3);
        g.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
        g.restore();
    }

    private static void drawHazards(GraphicsContext g, BreakoutSnapshot state) {
        for (Projectile hazard : state.hazards) {
            Body body = hazard.body;
            double tip = hazard.direction < 0 ? body.x : body.x + body.width;
            double tail = hazard.direction < 0 ? body.x + body.width : body.x;
            double shoulder = tip + (tail - tip) * .38;
            g.setFill(Color.web(MenuStyle.HAZARD_RED));
            g.fillPolygon(new double[] {tip, shoulder, tail, tail, shoulder},
                    new double[] {body.y + body.height / 2, body.y, body.y, body.y + body.height, body.y + body.height}, 5);
            g.setStroke(Color.web("#ffe3e6")); g.setLineWidth(1);
            g.strokeLine(tail, body.y + 2, tail, body.y + body.height - 2);
        }
        if (!Double.isNaN(state.warningY)) {
            g.setStroke(Color.web(MenuStyle.HAZARD_RED));
            g.setLineWidth(1.5);
            g.setLineDashes(5, 7);
            double edge = state.warningDirection < 0 ? 0 : BreakoutSession.WIDTH;
            g.strokeLine(edge, state.warningY, state.boss.x + state.boss.width / 2, state.warningY);
            g.setLineDashes();
            g.setFill(Color.web(MenuStyle.HAZARD_RED));
            g.fillText(state.warningDirection < 0 ? "← !" : "! →", state.boss.x - 5, state.warningY - 8);
        }
    }

    @Override
    void release() {
        timer.stop();
        courtEffects.clear();
        content.setEffect(null);
        if (keyboard != null) keyboard.close();
        if (scene != null) {
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, pressed);
            scene.removeEventFilter(KeyEvent.KEY_RELEASED, released);
        }
        if (stage != null) stage.focusedProperty().removeListener(focus);
        resume.setOnAction(null);
        retry.setOnAction(null);
        home.setOnAction(null);
        controller.close();
    }
}
