package org.comp2059.pong;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PongTableLifecycleTest {
    private static final String[] KEY_FLAGS = {"p1UpPress", "p1DownPress", "p2UpPress", "p2DownPress"};

    private PongTable table;
    private Timer clock;
    private List<?> paddles;
    private Runnable restoreBall;
    private Runnable restorePaddles;

    @BeforeEach
    void setUp() throws Throwable {
        onEdt(() -> {
            restoreBall = saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
            restorePaddles = saveStatics(Paddle.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
            table = new PongTable();
            table.setSize(790, 419);
            table.resetGame();
            table.getBall().setLocation(395, 209);
            table.getBall().setSpeed(0, 2);
            clock = (Timer) read(PongTable.class, table, "clock");
            paddles = (List<?>) read(PongTable.class, table, "p");
        });
    }

    @AfterEach
    void tearDown() throws Throwable {
        onEdt(() -> {
            if (clock != null) {
                clock.stop();
            }
            if (restorePaddles != null) {
                restorePaddles.run();
            }
            if (restoreBall != null) {
                restoreBall.run();
            }
        });
    }

    @Test
    @DisplayName("TC-010.8 Hierarchy removal stops callbacks and ball movement")
    void stopsTimerAndMovementWhenRemoved() throws Throwable {
        CountDownLatch beforeRemoval = new CountDownLatch(3);
        CountDownLatch afterRemoval = new CountDownLatch(1);
        AtomicBoolean removed = new AtomicBoolean();
        AtomicReference<Point> stoppedPosition = new AtomicReference<>();

        onEdt(() -> {
            clock.addActionListener(event -> {
                if (removed.get()) {
                    afterRemoval.countDown();
                } else {
                    beforeRemoval.countDown();
                }
            });
            table.startGame();
        });
        assertTrue(beforeRemoval.await(2, SECONDS), "the timer must actually fire before cleanup");
        onEdt(() -> {
            table.removeNotify();
            removed.set(true);
            stoppedPosition.set(table.getBall().getLocation());
        });

        boolean firedAfterRemoval = afterRemoval.await(150, MILLISECONDS);
        onEdt(() -> assertAll(
                () -> assertFalse(clock.isRunning(), "timer stops on hierarchy removal"),
                () -> assertFalse(firedAfterRemoval, "no callbacks after hierarchy removal"),
                () -> assertEquals(stoppedPosition.get(), table.getBall().getLocation(), "ball stays stopped")
        ));
    }

    @ParameterizedTest(name = "TC-010.9 Cleanup releases {0}")
    @CsvSource({"Q, 81, p1UpPress", "A, 65, p1DownPress", "Up, 38, p2UpPress", "Down, 40, p2DownPress"})
    void clearsHeldKeysWhenRemoved(String keyName, int keyCode, String heldFlag) throws Throwable {
        onEdt(() -> {
            table.startGame();
            press(keyCode);
            assertTrue((Boolean) read(PongTable.class, table, heldFlag), keyName + " is held before cleanup");
            table.removeNotify();
            Rectangle left = paddle(0).getBounds();
            Rectangle right = paddle(1).getBounds();
            table.keyAction();

            assertAll(
                    () -> {
                        for (String flag : KEY_FLAGS) {
                            assertFalse((Boolean) read(PongTable.class, table, flag), flag + " is cleared");
                        }
                    },
                    () -> assertEquals(left, paddle(0).getBounds(), "left paddle stays stopped"),
                    () -> assertEquals(right, paddle(1).getBounds(), "right paddle stays stopped")
            );
        });
    }

    @Test
    @DisplayName("TC-010.10 A restarted table does not reuse a held key")
    void restartsWithoutHeldInputFromPreviousRun() throws Throwable {
        onEdt(() -> {
            table.startGame();
            press(KeyEvent.VK_Q);
            table.removeNotify();
            Rectangle left = paddle(0).getBounds();
            Rectangle right = paddle(1).getBounds();
            table.startGame();
            press(KeyEvent.VK_X);

            assertAll(
                    () -> assertTrue(clock.isRunning(), "start can resume the timer"),
                    () -> assertEquals(left, paddle(0).getBounds(), "old Q input is not replayed"),
                    () -> assertEquals(right, paddle(1).getBounds(), "right paddle remains unchanged")
            );
        });
    }

    private void press(int keyCode) {
        table.keyPressed(new KeyEvent(table, KeyEvent.KEY_PRESSED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
    }

    private Paddle paddle(int index) {
        return (Paddle) paddles.get(index);
    }

    private static void onEdt(Runnable check) throws Throwable {
        try {
            SwingUtilities.invokeAndWait(check);
        } catch (InvocationTargetException failure) {
            throw failure.getCause();
        }
    }
}
