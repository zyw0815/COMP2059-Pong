package org.comp2059.pong;

import java.awt.Rectangle;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.read;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PongTableKeyboardStateTest {
    @Test
    @DisplayName("TC-009.9 Unrelated keys do not advance a held control")
    void unrelatedKeyDoesNotAdvanceHeldControl() throws Throwable {
        verify(true, state -> {
            state.press(KeyEvent.VK_Q);
            Rectangle left = state.left.getBounds();
            Rectangle right = state.right.getBounds();
            state.press(KeyEvent.VK_X);
            assertAll(
                    () -> assertEquals(left, state.left.getBounds(), "X does not advance the left paddle"),
                    () -> assertEquals(right, state.right.getBounds(), "X does not advance the right paddle"),
                    () -> assertTrue(state.held("p1UpPress"), "X does not release Q")
            );
        });
    }

    @ParameterizedTest(name = "TC-009.10 {0}/{1} remain independent")
    @CsvSource({"81, 38, -59", "81, 40, 59", "65, 38, -59", "65, 40, 59"})
    void secondPlayerPressDoesNotAdvanceFirstPlayer(int leftKey, int rightKey, int rightStep) throws Throwable {
        verify(true, state -> {
            state.press(leftKey);
            Rectangle left = state.left.getBounds();
            Rectangle right = state.right.getBounds();
            right.translate(0, rightStep);
            state.press(rightKey);
            assertAll(
                    () -> assertEquals(left, state.left.getBounds(), "right input does not advance the left paddle"),
                    () -> assertEquals(right, state.right.getBounds(), "right input moves its assigned paddle")
            );
        });
    }

    @Test
    @DisplayName("TC-009.11 Focus loss clears held controls")
    void focusLossClearsHeldControls() throws Throwable {
        verify(true, state -> {
            state.press(KeyEvent.VK_Q);
            state.press(KeyEvent.VK_UP);
            FocusEvent lost = new FocusEvent(state.table, FocusEvent.FOCUS_LOST);
            for (FocusListener listener : state.table.getFocusListeners()) {
                listener.focusLost(lost);
            }
            Rectangle left = state.left.getBounds();
            Rectangle right = state.right.getBounds();
            state.press(KeyEvent.VK_X);
            assertAll(
                    () -> assertFalse(state.held("p1UpPress"), "focus loss releases Q"),
                    () -> assertFalse(state.held("p1DownPress"), "focus loss releases A"),
                    () -> assertFalse(state.held("p2UpPress"), "focus loss releases Up"),
                    () -> assertFalse(state.held("p2DownPress"), "focus loss releases Down"),
                    () -> assertEquals(left, state.left.getBounds(), "X does not replay left input"),
                    () -> assertEquals(right, state.right.getBounds(), "X does not replay right input")
            );
        });
    }

    @Test
    @DisplayName("TC-009.12 Repeating a right control does not advance the left paddle")
    void repeatedRightKeyDoesNotAdvanceLeftControl() throws Throwable {
        verify(true, state -> {
            state.press(KeyEvent.VK_Q);
            state.press(KeyEvent.VK_UP);
            Rectangle left = state.left.getBounds();
            state.press(KeyEvent.VK_UP);
            assertEquals(left, state.left.getBounds(), "right-key repetition does not add a left step");
        });
    }

    @ParameterizedTest(name = "TC-009.13 Reset rejects {0} before Start Game")
    @CsvSource({"Q, 81", "A, 65", "Up, 38", "Down, 40"})
    void resetRejectsControlBeforeStart(String keyName, int keyCode) throws Throwable {
        verify(false, state -> {
            Rectangle left = state.left.getBounds();
            Rectangle right = state.right.getBounds();
            state.press(keyCode);
            assertAll(
                    () -> assertEquals(left, state.left.getBounds(), keyName + " does not move the left paddle"),
                    () -> assertEquals(right, state.right.getBounds(), keyName + " does not move the right paddle")
            );
        });
    }

    @Test
    @DisplayName("TC-009.14 Releasing the right control preserves the left held state")
    void releasingRightControlRetainsLeftHeldState() throws Throwable {
        verify(true, state -> {
            state.press(KeyEvent.VK_Q);
            state.press(KeyEvent.VK_UP);
            state.table.keyReleased(new KeyEvent(state.table, KeyEvent.KEY_RELEASED, 0, 0,
                    KeyEvent.VK_UP, KeyEvent.CHAR_UNDEFINED));
            assertAll(
                    () -> assertTrue(state.held("p1UpPress"), "Q remains held"),
                    () -> assertFalse(state.held("p2UpPress"), "Up is released"),
                    () -> assertFalse(state.held("p1DownPress"), "A remains released"),
                    () -> assertFalse(state.held("p2DownPress"), "Down remains released")
            );
        });
    }

    private static void verify(boolean start, Consumer<State> check) throws Throwable {
        try {
            SwingUtilities.invokeAndWait(() -> {
                Runnable restoreBall = saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
                Runnable restorePaddles = saveStatics(Paddle.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
                PongTable table = new PongTable();
                try {
                    table.setSize(790, 419);
                    table.resetGame();
                    if (start) {
                        table.startGame();
                    }
                    check.accept(new State(table));
                } finally {
                    table.removeNotify();
                    restorePaddles.run();
                    restoreBall.run();
                }
            });
        } catch (InvocationTargetException failure) {
            throw failure.getCause();
        }
    }

    private static final class State {
        final PongTable table;
        final Paddle left;
        final Paddle right;

        State(PongTable table) {
            this.table = table;
            List<?> paddles = (List<?>) read(PongTable.class, table, "p");
            left = (Paddle) paddles.get(0);
            right = (Paddle) paddles.get(1);
        }

        void press(int keyCode) {
            table.keyPressed(new KeyEvent(table, KeyEvent.KEY_PRESSED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
        }

        boolean held(String flag) {
            return (Boolean) read(PongTable.class, table, flag);
        }
    }
}
