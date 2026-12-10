package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyEvent;

/** Owns keyboard navigation for one menu scene; it never handles gameplay input. */
final class MenuKeyboard implements AutoCloseable {
    private final Scene scene;
    private final List<Node> controls;
    private final EventHandler<KeyEvent> handler = this::pressed;
    private Runnable back;
    private boolean closed;

    MenuKeyboard(Scene scene, List<? extends Node> controls,
                 Node initialFocus, Runnable back) {
        this.scene = scene;
        this.controls = new ArrayList<>(controls);
        this.back = back;
        scene.addEventFilter(KeyEvent.KEY_PRESSED, handler);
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
                Node focused = scene.getFocusOwner();
                if (focused instanceof ButtonBase && controls.contains(focused)) {
                    event.consume();
                    ((ButtonBase) focused).fire();
                } else if (focused instanceof TextInputControl) { event.consume(); move(1); }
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
            controls.clear();
            back = null;
        }
    }
}
