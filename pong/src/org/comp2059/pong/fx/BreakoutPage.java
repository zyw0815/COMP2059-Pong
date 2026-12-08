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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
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
    private final CourtEffects courtEffects = new CourtEffects();
    private final Canvas canvas = new Canvas(BreakoutSession.WIDTH, BreakoutSession.HEIGHT);
    private final Label status = MenuStyle.label("", 19, MenuStyle.MENU_TEXT, false);
    private final Label effects = MenuStyle.label("", 14, MenuStyle.MENU_MUTED, false);
    private final Label message = MenuStyle.label("", 30, MenuStyle.MENU_TEXT, false);
    private final Button resume = new Button("Resume");
    private final Button retry = new Button("New Game");
    private final Button home = new Button("Exit to Main Menu");
    private final VBox overlay;
    private final StackPane modal;
    private final Runnable mainMenu;
    private final EventHandler<KeyEvent> pressed = event -> key(event, true);
    private final EventHandler<KeyEvent> released = event -> key(event, false);
    private final ChangeListener<Boolean> focus = (property, before, focused) -> {
        if (Boolean.FALSE.equals(focused)) pause();
    };
    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) { controller.pulse(now); render(); }
    };
    private Scene scene;
    private Stage stage;
    private MenuKeyboard keyboard;
    private State displayed;
    private boolean escapeDown;

    BreakoutPage(boolean cooperative, boolean items, Runnable newGame, Runnable mainMenu) {
        this(new BorderPane(), cooperative, items, newGame, mainMenu);
    }

    private BreakoutPage(BorderPane root, boolean cooperative, boolean items, Runnable newGame, Runnable mainMenu) {
        super(root);
        controller = new BreakoutController(new BreakoutSession(cooperative, items));
        this.mainMenu = mainMenu;
        root.setPadding(new Insets(24, 40, 20, 40));
        Button pause = new Button("Pause / Esc");
        MenuStyle.gameButton(pause, false);
        pause.setOnAction(event -> pause());
        HBox header = new HBox(24, MenuStyle.label("Breakout", 28, MenuStyle.MENU_MINT, false), pause);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(14, header, status, canvas, effects,
                MenuStyle.label(cooperative ? "Rear (leftmost): Q / A     Front: ↑ / ↓     Esc: pause"
                        : "Move: Q / A     Esc: pause", 15, MenuStyle.MENU_MUTED, false));
        content.setAlignment(Pos.TOP_CENTER);
        MenuStyle.gameButton(resume, true);
        MenuStyle.gameButton(retry, false);
        MenuStyle.gameButton(home, false);
        retry.setOnAction(event -> newGame.run());
        overlay = new VBox(18, message, resume, retry, home);
        overlay.setAlignment(Pos.CENTER);
        overlay.setMaxSize(430, 310);
        overlay.setPadding(new Insets(24));
        MenuStyle.pageRoot(overlay);
        modal = new StackPane(overlay);
        modal.setStyle("-fx-background-color: rgba(21,26,33,0.85);");
        modal.setVisible(false);
        root.setCenter(new StackPane(content, modal));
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

    private static Input action(KeyCode key) {
        switch (key) {
            case Q: return Input.REAR_UP;
            case A: return Input.REAR_DOWN;
            case UP: return Input.FRONT_UP;
            case DOWN: return Input.FRONT_DOWN;
            default: return null;
        }
    }

    private void pause() { controller.pause(); render(); }

    private void resume() { controller.resume(); render(); }

    private void render() {
        BreakoutSnapshot state = controller.snapshot();
        if (state.state == State.SERVING || state.state == State.WON || state.state == State.LOST) {
            courtEffects.clear();
        } else {
            courtEffects.update(state.ball.x + state.ball.width / 2, state.ball.y + state.ball.height / 2,
                    state.impacts, state.activeNanos, state.state == State.PLAYING);
        }
        status.setText("Phase " + state.phase + " / 3   |   Lives " + state.lives
                + "   |   Score " + state.score + "   |   Core " + state.bossHealth + " / " + BreakoutSession.CORE_HEALTH);
        effects.setText(effectText(state));
        draw(state);
        if (state.state != displayed) {
            displayed = state.state;
            updateOverlay(state);
        }
    }

    private static String effectText(BreakoutSnapshot state) {
        StringBuilder text = new StringBuilder();
        for (int player = 0; player < (state.cooperative ? 2 : 1); player++) {
            text.append(player == 0 ? "Q/A: " : "   ↑/↓: ");
            Type size = state.effects.getSizeType(player);
            Type shot = state.effects.getShotType(player);
            text.append(size == null ? "normal size" : PowerUpIcons.name(size) + " "
                    + seconds(state.effects.getSizeRemainingNanos(player) / 1_000_000_000.0) + "s");
            if (shot != null) text.append(" / ").append(PowerUpIcons.name(shot)).append(" charged");
        }
        if (state.flightSeconds > 0) text.append("   Ball: ")
                .append(state.flightMultiplier > 1 ? "FAST " : "SLOW ").append(seconds(state.flightSeconds)).append("s");
        return text.toString();
    }

    private static long seconds(double remaining) { return (long) Math.ceil(remaining); }

    private void updateOverlay(BreakoutSnapshot state) {
        boolean visible = state.state == State.PAUSED || state.state == State.WON || state.state == State.LOST;
        modal.setVisible(visible);
        if (keyboard != null) { keyboard.close(); keyboard = null; }
        if (!visible || scene == null) return;
        boolean paused = state.state == State.PAUSED;
        resume.setVisible(paused);
        resume.setManaged(paused);
        retry.setText(paused ? "New Game" : "Retry");
        String result = state.state == State.WON ? "Core defeated" : "Out of lives";
        message.setText(paused ? "Paused" : result);
        keyboard = new MenuKeyboard(scene, Arrays.asList(resume, retry, home), paused ? resume : retry,
                paused ? this::resume : mainMenu);
    }

    private void draw(BreakoutSnapshot state) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web(MenuStyle.PREVIEW_BACKGROUND));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setStroke(Color.web(MenuStyle.MENU_MUTED, .2));
        g.strokeRect(.5, .5, canvas.getWidth() - 1, canvas.getHeight() - 1);
        for (Body brick : state.bricks) BossArtwork.shield(g, brick);
        BossArtwork.paint(g, state);
        courtEffects.paintTrail(g, state.ball.width / 2);
        for (int i = 0; i < state.paddles.size(); i++) rectangle(g, state.paddles.get(i),
                i == 0 ? MenuStyle.MENU_MINT : MenuStyle.MENU_APRICOT);
        for (Pickup pickup : state.pickups) PowerUpIcons.paint(g, pickup.type,
                pickup.body.x + 12, pickup.body.y + 12, 24);
        drawHazards(g, state);
        Color ballColour = PowerUpIcons.colour(state.flightMultiplier > 1 ? Type.FAST : Type.SLOW);
        g.setFill(state.flightMultiplier == 1 ? Color.web(MenuStyle.MENU_TEXT) : ballColour);
        g.fillOval(state.ball.x, state.ball.y, state.ball.width, state.ball.height);
        courtEffects.paintRipples(g);
        if (state.state == State.SERVING) {
            g.setFont(Font.font("Segoe UI", 24));
            g.setFill(Color.web(MenuStyle.MENU_TEXT));
            g.fillText("Ready  " + seconds(state.serveSeconds), BreakoutSession.WIDTH / 2.0 - 50, 245);
        }
    }

    private static void drawHazards(GraphicsContext g, BreakoutSnapshot state) {
        for (Projectile hazard : state.hazards) {
            Body body = hazard.body;
            rectangle(g, body, MenuStyle.MENU_APRICOT);
            g.setStroke(Color.web(MenuStyle.MENU_BACKGROUND));
            g.strokeLine(body.x + 3, body.y + 3, body.x + 12, body.y + 9);
        }
        if (!Double.isNaN(state.warningY)) {
            g.setStroke(Color.web(MenuStyle.MENU_APRICOT));
            g.setLineDashes(5, 7);
            double edge = state.warningDirection < 0 ? 0 : BreakoutSession.WIDTH;
            g.strokeLine(edge, state.warningY, state.boss.x + state.boss.width / 2, state.warningY);
            g.setLineDashes();
            g.setFill(Color.web(MenuStyle.MENU_APRICOT));
            g.fillText(state.warningDirection < 0 ? "← !" : "! →", state.boss.x - 5, state.warningY - 8);
        }
    }

    private static void rectangle(GraphicsContext g, Body body, String colour) {
        g.setFill(Color.web(colour));
        g.fillRoundRect(body.x, body.y, body.width, body.height, 4, 4);
    }

    @Override
    void release() {
        timer.stop();
        courtEffects.clear();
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
