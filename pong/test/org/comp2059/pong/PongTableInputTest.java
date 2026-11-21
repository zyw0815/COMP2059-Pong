package org.comp2059.pong;

import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.stream.Stream;

import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.read;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PongTableInputTest {
    @ParameterizedTest(name = "TC-008.4 {0} moves only its assigned paddle")
    @MethodSource("directionKeys")
    void movesOnlyTheAssignedPaddle(String keyName, int key, int leftStep, int rightStep) throws Throwable {
        try {
            SwingUtilities.invokeAndWait(() -> checkPaddleMovement(key, leftStep, rightStep));
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static Stream<Arguments> directionKeys() {
        return Stream.of(
                Arguments.of("Q", KeyEvent.VK_Q, -59, 0),
                Arguments.of("A", KeyEvent.VK_A, 59, 0),
                Arguments.of("Up", KeyEvent.VK_UP, 0, -59),
                Arguments.of("Down", KeyEvent.VK_DOWN, 0, 59)
        );
    }

    private static void checkPaddleMovement(int key, int leftStep, int rightStep) {
        Runnable restoreBall = saveStatics(Ball.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
        Runnable restorePaddle = saveStatics(Paddle.class, "tableLeft", "tableRight", "tableTop", "tableBottom");
        PongTable table = new PongTable();
        Timer clock = (Timer) read(PongTable.class, table, "clock");
        try {
            table.setSize(790, 419);
            table.resetGame();
            table.startGame();

            List<?> paddles = (List<?>) read(PongTable.class, table, "p");
            Paddle left = (Paddle) paddles.get(0);
            Paddle right = (Paddle) paddles.get(1);
            Rectangle expectedLeft = left.getBounds();
            Rectangle expectedRight = right.getBounds();
            expectedLeft.translate(0, leftStep);
            expectedRight.translate(0, rightStep);

            table.keyPressed(new KeyEvent(table, KeyEvent.KEY_PRESSED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));

            assertAll(
                    () -> assertEquals(expectedLeft, left.getBounds(), "left paddle bounds"),
                    () -> assertEquals(expectedRight, right.getBounds(), "right paddle bounds")
            );
        } finally {
            clock.stop();
            restorePaddle.run();
            restoreBall.run();
        }
    }
}
