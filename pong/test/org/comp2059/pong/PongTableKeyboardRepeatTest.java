package org.comp2059.pong;

import java.awt.Rectangle;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.read;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.setActiveTable;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PongTableKeyboardRepeatTest {
    private PongTable table;
    private Timer clock;
    private Timer observer;
    private Paddle left;
    private Paddle right;
    private Runnable[] restore;

    @BeforeEach
    void setUp() throws Throwable {
        onEdt(() -> {
            restore = new Runnable[] {
                    saveStatics(GameFrame.class, "myGame"),
                    saveStatics(ScorePanel.class, "playerLeft", "playerRight", "playerScoreLeft", "playerScoreRight"),
                    saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom"),
                    saveStatics(Paddle.class, "tableLeft", "tableRight", "tableTop", "tableBottom")
            };
            table = new PongTable();
            table.setSize(790, 419);
            table.resetGame();
            setActiveTable(table);
            new ScorePanel();
            table.startGame();
            clock = (Timer) read(PongTable.class, table, "clock");
            clock.stop();
            List<?> paddles = (List<?>) read(PongTable.class, table, "p");
            left = (Paddle) paddles.get(0);
            right = (Paddle) paddles.get(1);
        });
    }

    @AfterEach
    void tearDown() throws Throwable {
        onEdt(() -> {
            if (observer != null) {
                observer.stop();
            }
            if (table != null) {
                table.removeNotify();
            }
            if (restore != null) {
                for (Runnable action : restore) {
                    action.run();
                }
            }
        });
    }

    @ParameterizedTest(name = "TC-009.15 Held {0} continues after {1} is released")
    @CsvSource({"81, 38", "81, 40", "65, 38", "65, 40"})
    void remainingControlContinuesAfterOtherRelease(int leftKey, int rightKey) throws Throwable {
        CountDownLatch moved = new CountDownLatch(1);
        Rectangle[] stoppedRight = new Rectangle[1];
        onEdt(() -> {
            press(leftKey);
            press(rightKey);
            release(rightKey);
            assertAll(
                    () -> assertEquals(leftKey == KeyEvent.VK_Q, held("p1UpPress"), "left Up held state"),
                    () -> assertEquals(leftKey == KeyEvent.VK_A, held("p1DownPress"), "left Down held state"),
                    () -> assertFalse(held("p2UpPress"), "right Up is released"),
                    () -> assertFalse(held("p2DownPress"), "right Down is released")
            );
            Rectangle initialLeft = left.getBounds();
            stoppedRight[0] = right.getBounds();
            observe(() -> {
                if (!left.getBounds().equals(initialLeft)) {
                    moved.countDown();
                }
            });
        });
        assertTrue(moved.await(2, SECONDS), "the remaining key must move without another press");
        onEdt(() -> assertEquals(stoppedRight[0], right.getBounds(), "the released paddle stays stopped"));
    }

    @Test
    @DisplayName("TC-009.11 Focus loss clears held controls and stops repeated movement")
    void focusLossClearsHeldControls() throws Throwable {
        assertRepeatThenStop(true, () -> {
            FocusEvent lost = new FocusEvent(table, FocusEvent.FOCUS_LOST);
            for (FocusListener listener : table.getFocusListeners()) {
                listener.focusLost(lost);
            }
            assertAll(
                    () -> assertFalse(held("p1UpPress"), "focus loss releases Q immediately"),
                    () -> assertFalse(held("p1DownPress"), "focus loss releases A immediately"),
                    () -> assertFalse(held("p2UpPress"), "focus loss releases Up immediately"),
                    () -> assertFalse(held("p2DownPress"), "focus loss releases Down immediately")
            );
            Rectangle stoppedLeft = left.getBounds();
            Rectangle stoppedRight = right.getBounds();
            press(KeyEvent.VK_X);
            assertAll(
                    () -> assertEquals(stoppedLeft, left.getBounds(), "X does not replay left input"),
                    () -> assertEquals(stoppedRight, right.getBounds(), "X does not replay right input")
            );
        });
    }

    @Test
    @DisplayName("TC-009.17 Removal stops repeated movement")
    void removalStopsRepeatedMovement() throws Throwable {
        assertRepeatThenStop(false, () -> table.removeNotify());
        onEdt(() -> assertFalse(clock.isRunning(), "removal also stops the ball clock"));
    }

    @ParameterizedTest(name = "TC-009.18 Keys {0}/{1} repeat in direction {2} during the serve wait")
    @CsvSource({"81, 38, -1", "65, 40, 1"})
    void bothControlsRepeatDuringServeWait(int leftKey, int rightKey, int direction) throws Throwable {
        CountDownLatch movedBeforeServe = new CountDownLatch(1);
        boolean[] ballCallback = new boolean[1];
        onEdt(() -> {
            clock.addActionListener(event -> ballCallback[0] = true);
            table.scoreSequence();
            press(leftKey);
            press(rightKey);
            Rectangle initialLeft = left.getBounds();
            Rectangle initialRight = right.getBounds();
            observe(() -> {
                if (movedBeforeServe.getCount() > 0 && !ballCallback[0]
                        && direction * (left.y - initialLeft.y) > 0
                        && direction * (right.y - initialRight.y) > 0) {
                    System.out.printf("TC-009.18 keys=%d/%d, after presses y=%d/%d, repeated y=%d/%d%n",
                            leftKey, rightKey, initialLeft.y, initialRight.y, left.y, right.y);
                    movedBeforeServe.countDown();
                }
            });
        });
        assertTrue(movedBeforeServe.await(2, SECONDS),
                "both controls repeat in their assigned direction before the delayed ball callback");
    }

    private void assertRepeatThenStop(boolean bothPlayers, Runnable stop) throws Throwable {
        CountDownLatch repeated = new CountDownLatch(1);
        onEdt(() -> {
            press(KeyEvent.VK_Q);
            if (bothPlayers) {
                press(KeyEvent.VK_UP);
            }
            Rectangle initialLeft = left.getBounds();
            Rectangle initialRight = right.getBounds();
            observe(() -> {
                if (!left.getBounds().equals(initialLeft)
                        && (!bothPlayers || !right.getBounds().equals(initialRight))) {
                    repeated.countDown();
                }
            });
        });
        assertTrue(repeated.await(2, SECONDS), "held input must actually repeat before checking cleanup");
        CountDownLatch movedAfterStop = new CountDownLatch(1);
        onEdt(() -> {
            left.setLocation(left.x, 154);
            right.setLocation(right.x, 154);
            stop.run();
            Rectangle stoppedLeft = left.getBounds();
            Rectangle stoppedRight = right.getBounds();
            observe(() -> {
                if (!left.getBounds().equals(stoppedLeft) || !right.getBounds().equals(stoppedRight)) {
                    movedAfterStop.countDown();
                }
            });
        });
        assertFalse(movedAfterStop.await(200, MILLISECONDS), "cleanup stops future paddle movement");
    }

    private void observe(Runnable observation) {
        if (observer != null) {
            observer.stop();
        }
        observer = new Timer(10, event -> observation.run());
        observer.start();
    }

    private void press(int keyCode) {
        table.keyPressed(new KeyEvent(table, KeyEvent.KEY_PRESSED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
    }

    private void release(int keyCode) {
        table.keyReleased(new KeyEvent(table, KeyEvent.KEY_RELEASED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
    }

    private boolean held(String flag) {
        return (Boolean) read(PongTable.class, table, flag);
    }

    private static void onEdt(Runnable action) throws Throwable {
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InvocationTargetException failure) {
            throw failure.getCause();
        }
    }
}
