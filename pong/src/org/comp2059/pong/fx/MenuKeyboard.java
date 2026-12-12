package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Window;

/** Owns keyboard navigation for one menu scene; it never handles gameplay input. */
final class MenuKeyboard implements AutoCloseable {
    private final Scene scene;
    private final List<Node> controls;
    private final EventHandler<KeyEvent> handler = this::pressed;
    private final EventHandler<KeyEvent> release = this::released;
    private final EventHandler<MouseEvent> pointer = this::pointed;
    private final ChangeListener<Node> focus = (p, before, after) -> cancelConfirmation();
    private final ChangeListener<Boolean> windowFocus = (p, before, focused) -> {
        if (!Boolean.TRUE.equals(focused)) cancelConfirmation();
    };
    private final ChangeListener<Window> window = (p, before, after) -> watchWindow(before, after);
    private final boolean confirmOnRelease;
    private ButtonBase confirmation;
    private Runnable back;
    private boolean closed;

    /**
     * Installs menu navigation with immediate Enter activation.
     * @param scene scene to receive keyboard filters
     * @param controls eligible controls in navigation order
     * @param initialFocus control to focus initially
     * @param back Escape action, or null when there is no Back action
     */
    MenuKeyboard(Scene scene, List<? extends Node> controls,
                 Node initialFocus, Runnable back) {
        this(scene, controls, initialFocus, back, false);
    }
    /**
     * Installs keyboard navigation and optional press/release confirmation.
     * Release confirmation also links pointer movement to the single focus highlight
     * and cancels armed actions on focus loss.
     * @param scene scene to receive filters and focus listeners
     * @param controls eligible controls in navigation order
     * @param initialFocus control to focus initially
     * @param back Escape action, or null when there is no Back action
     * @param confirmOnRelease true to arm on Enter press and fire on release
     */
    MenuKeyboard(Scene scene, List<? extends Node> controls,
                 Node initialFocus, Runnable back, boolean confirmOnRelease) {
        this.scene = scene;
        this.controls = new ArrayList<>(controls);
        this.back = back;
        this.confirmOnRelease = confirmOnRelease;
        scene.addEventFilter(KeyEvent.KEY_PRESSED, handler);
        if (confirmOnRelease) {
            scene.addEventFilter(KeyEvent.KEY_RELEASED, release);
            scene.focusOwnerProperty().addListener(focus); scene.windowProperty().addListener(window);
            watchWindow(null, scene.getWindow());
            for (Node control : controls) control.addEventHandler(MouseEvent.MOUSE_MOVED, pointer);
        }
        initialFocus.requestFocus();
    }

    private void pressed(KeyEvent event) {
        if (Boolean.TRUE.equals(scene.getProperties().get("keyCapture"))) return;
        if (closed || event.isConsumed() || event.isAltDown() || event.isControlDown() || event.isMetaDown()) return;
        Node owner = scene.getFocusOwner();
        if (nativeControlKey(owner, event)) return;
        switch (event.getCode()) {
            case TAB:
                event.consume();
                move(event.isShiftDown() ? -1 : 1);
                break;
            case UP:
            case LEFT:
                event.consume();
                move(-1);
                break;
            case DOWN:
            case RIGHT:
                event.consume();
                move(1);
                break;
            case ENTER:
                activate(event);
                break;
            case ESCAPE:
                if (back != null) {
                    event.consume();
                    back.run();
                }
                break;
            default:
                break;
        }
    }

    private void activate(KeyEvent event) {
        Node focused = scene.getFocusOwner();
        if (focused instanceof ButtonBase && controls.contains(focused)) {
            event.consume();
            if (confirmOnRelease) {
                confirmation = (ButtonBase) focused; confirmation.arm();
            } else ((ButtonBase) focused).fire();
        } else if (focused instanceof TextInputControl) { event.consume(); move(1); }
    }

    private void pointed(MouseEvent event) {
        if (!(event.getTarget() instanceof Node)) return;
        for (Node node = (Node) event.getTarget(); node != null; node = node.getParent()) {
            if (controls.contains(node)) { node.requestFocus(); return; }
        }
    }

    private void released(KeyEvent event) {
        if (event.getCode() != javafx.scene.input.KeyCode.ENTER || confirmation == null) return;
        ButtonBase chosen = confirmation;
        cancelConfirmation(); event.consume();
        if (!chosen.isDisabled() && chosen.isVisible()) chosen.fire();
    }
    private void cancelConfirmation() {
        if (confirmation == null) return;
        confirmation.disarm(); confirmation = null;
    }
    private void watchWindow(Window before, Window after) {
        if (before != null) before.focusedProperty().removeListener(windowFocus);
        cancelConfirmation();
        if (after != null) after.focusedProperty().addListener(windowFocus);
    }

    private static boolean nativeControlKey(Node owner, KeyEvent event) {
        javafx.scene.input.KeyCode code = event.getCode();
        if (owner instanceof TextInputControl) return code != javafx.scene.input.KeyCode.TAB
                && code != javafx.scene.input.KeyCode.ESCAPE && code != javafx.scene.input.KeyCode.ENTER;
        if (owner instanceof javafx.scene.control.Slider) return code == javafx.scene.input.KeyCode.LEFT
                || code == javafx.scene.input.KeyCode.RIGHT;
        if (owner instanceof javafx.scene.control.ComboBox || owner instanceof javafx.scene.control.TableView)
            return code != javafx.scene.input.KeyCode.ESCAPE && code != javafx.scene.input.KeyCode.TAB;
        return false;
    }

    private void move(int direction) {
        int index = controls.indexOf(scene.getFocusOwner());
        for (int attempt = 0; attempt < controls.size(); attempt++) {
            if (index < 0) {
                index = direction < 0 ? controls.size() - 1 : 0;
            } else {
                index = Math.floorMod(index + direction, controls.size());
            }
            Node candidate = controls.get(index);
            if (candidate.isVisible() && !candidate.isDisabled() && candidate.isFocusTraversable()) {
                candidate.requestFocus();
                return;
            }
        }
    }

    /** Detaches this scene's filter and navigation callbacks exactly once. */
    @Override
    public void close() {
        if (!closed) {
            closed = true;
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, handler);
            if (confirmOnRelease) {
                scene.removeEventFilter(KeyEvent.KEY_RELEASED, release);
                scene.focusOwnerProperty().removeListener(focus); scene.windowProperty().removeListener(window);
                watchWindow(scene.getWindow(), null);
                for (Node control : controls) control.removeEventHandler(MouseEvent.MOUSE_MOVED, pointer);
            }
            controls.clear();
            back = null;
        }
    }
}
