package org.comp2059.pong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;

import org.comp2059.pong.GameSession.Control;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.ballTimer;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.inputTimer;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.read;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.session;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PongTableSessionTest {
    @Test
    @DisplayName("TC-015.1 Resetting a second table preserves the first table's bounds")
    void resettingSecondTablePreservesFirstTableBounds() throws Exception {
        AtomicReference<BallObservation> before = new AtomicReference<>();
        AtomicReference<BallObservation> after = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            PongTable first = new PongTable();
            first.setSize(790, 419);
            first.resetGame();
            before.set(new BallObservation(first.getBall()));

            PongTable second = new PongTable();
            second.setSize(400, 200);
            second.resetGame();
            after.set(new BallObservation(first.getBall()));
        });

        BallObservation beforeReset = before.get();
        BallObservation afterReset = after.get();
        assertAll(
                () -> assertEquals(new Point(395, 209), beforeReset.position, "first ball's starting position"),
                () -> assertFalse(beforeReset.touchesWall, "first ball touches a wall before the second reset"),
                () -> assertFalse(beforeReset.touchesScoringLine, "first ball touches a scoring line before the second reset"),
                () -> assertSame(beforeReset.ball, afterReset.ball, "the second reset replaces the first ball"),
                () -> assertEquals(beforeReset.position, afterReset.position, "the second reset moves the first ball"),
                () -> assertFalse(afterReset.touchesWall, "first ball touches a wall after the second reset"),
                () -> assertFalse(afterReset.touchesScoringLine, "first ball touches a scoring line after the second reset")
        );
    }

    @Test
    @DisplayName("TC-015.2 Input moves only the table that receives it")
    void movesOnlyTheTableThatReceivesInput() throws Throwable {
        withRunningSessions((first, second) -> {
            Paddle firstLeft = first.paddle(0);
            Paddle firstRight = first.paddle(1);
            Paddle secondLeft = second.paddle(0);
            Paddle secondRight = second.paddle(1);
            Rectangle firstStart = firstLeft.getBounds();
            Rectangle firstRightStart = firstRight.getBounds();
            Rectangle secondStart = secondLeft.getBounds();
            Rectangle secondRightStart = secondRight.getBounds();

            second.pressLeftDown();
            assertAll(
                    () -> assertEquals(firstStart, firstLeft.getBounds(), "first left paddle stays still"),
                    () -> assertEquals(firstRightStart, firstRight.getBounds(), "first right paddle stays still"),
                    () -> assertEquals(secondStart.y + 27, secondLeft.getY(), "smaller table's left step"),
                    () -> assertEquals(secondRightStart, secondRight.getBounds(), "second right paddle stays still")
            );

            Rectangle secondMoved = secondLeft.getBounds();
            first.pressLeftDown();
            assertAll(
                    () -> assertEquals(firstStart.y + 59, firstLeft.getY(), "larger table's left step"),
                    () -> assertEquals(firstRightStart, firstRight.getBounds(), "first right paddle stays still"),
                    () -> assertEquals(secondMoved, secondLeft.getBounds(), "second left paddle stays still"),
                    () -> assertEquals(secondRightStart, secondRight.getBounds(), "second right paddle stays still")
            );
        });
    }

    @Test
    @DisplayName("TC-015.3 Scoring and Reset update only their own table and score display")
    void keepsScoresAndResetLocalToEachTable() throws Throwable {
        withRunningSessions((first, second) -> {
            first.missAt(8, -6);
            first.assertScore(0, 1);
            second.assertScore(0, 0);

            second.missAt(392, 6);
            first.assertScore(0, 1);
            second.assertScore(1, 0);

            Ball firstBall = first.table.getBall();
            Point firstPosition = firstBall.getLocation();
            second.reset.doClick(0);
            first.assertScore(0, 1);
            second.assertScore(0, 0);
            assertAll(
                    () -> assertSame(firstBall, first.table.getBall(), "first ball survives the second reset"),
                    () -> assertEquals(firstPosition, firstBall.getLocation(), "first ball's position"),
                    () -> assertTrue(first.clock.isRunning(), "first table keeps its timer running"),
                    () -> assertFalse(second.clock.isRunning(), "second Reset stops its own timer")
            );
        });
    }

    @Test
    @DisplayName("TC-015.4 Removing the second table leaves the first table running")
    void keepsFirstTableRunningWhenSecondIsRemoved() throws Throwable {
        AtomicReference<SessionFixture> first = new AtomicReference<>();
        AtomicReference<SessionFixture> second = new AtomicReference<>();
        AtomicReference<Ball> firstBall = new AtomicReference<>();
        AtomicReference<Point> closedBallPosition = new AtomicReference<>();
        AtomicInteger closedTicks = new AtomicInteger();
        CountDownLatch firstTick = new CountDownLatch(1);
        try {
            onEdt(() -> {
                first.set(new SessionFixture(790, 419));
                second.set(new SessionFixture(400, 200));
                SessionFixture running = first.get();
                SessionFixture closing = second.get();
                running.start.doClick(0);
                closing.start.doClick(0);
                Ball ball = running.table.getBall();
                ball.setSpeed(0, 2);
                firstBall.set(ball);
                closing.pressLeftDown();
                assertTrue(closing.inputClock.isRunning(), "second table is repeating a held key");
                assertTrue(closing.clock.isRunning(), "second ball timer is running");
                closing.clock.addActionListener(event -> closedTicks.incrementAndGet());

                closing.table.removeNotify();
                closedBallPosition.set(closing.table.getBall().getLocation());
                running.clock.addActionListener(event -> firstTick.countDown());
            });

            assertTrue(firstTick.await(2, SECONDS), "first table receives a tick after second closes");
            onEdt(() -> {
                SessionFixture running = first.get();
                SessionFixture closing = second.get();
                assertAll(
                        () -> assertSame(firstBall.get(), running.table.getBall(), "first ball stays in play"),
                        () -> assertTrue(running.clock.isRunning(), "first ball timer stays running"),
                        () -> assertFalse(closing.clock.isRunning(), "second ball timer stops"),
                        () -> assertFalse(closing.inputClock.isRunning(), "second input timer stops"),
                        () -> assertEquals(false, session(closing.table).isHeld(Control.LEFT_DOWN), "held input clears"),
                        () -> assertEquals(0, closedTicks.get(), "second table receives no further ticks"),
                        () -> assertEquals(closedBallPosition.get(), closing.table.getBall().getLocation(),
                                "second ball stays stationary")
                );
            });
        } finally {
            onEdt(() -> {
                if (second.get() != null && closedBallPosition.get() == null) {
                    second.get().table.removeNotify();
                }
                if (first.get() != null) {
                    first.get().table.removeNotify();
                }
            });
        }
    }

    private static void withRunningSessions(BiConsumer<SessionFixture, SessionFixture> check) throws Throwable {
        onEdt(() -> {
            SessionFixture first = new SessionFixture(790, 419);
            SessionFixture second = new SessionFixture(400, 200);
            try {
                first.start.doClick(0);
                second.start.doClick(0);
                check.accept(first, second);
            } finally {
                second.table.removeNotify();
                first.table.removeNotify();
            }
        });
    }

    private static void onEdt(Runnable action) throws Throwable {
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }

    private static final class SessionFixture {
        private final ScorePanel scorePanel = new ScorePanel();
        private final PongTable table = new PongTable(scorePanel::updateScore);
        private final Timer clock = ballTimer(table);
        private final Timer inputClock = inputTimer(table);
        private final JButton start;
        private final JButton reset;

        private SessionFixture(int width, int height) {
            table.setSize(width, height);
            ControlPanel controls = new ControlPanel(table);
            start = (JButton) read(ControlPanel.class, controls, "start");
            reset = (JButton) read(ControlPanel.class, controls, "reset");
        }

        private Paddle paddle(int index) {
            return session(table).paddle(index);
        }

        private void pressLeftDown() {
            table.keyPressed(new KeyEvent(table, KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_A, 'a'));
        }

        private void missAt(int x, int vx) {
            Ball ball = table.getBall();
            ball.setLocation(x, 20);
            ball.setSpeed(vx, 0);
            table.ballAction();
        }

        private void assertScore(int left, int right) {
            JLabel leftLabel = (JLabel) read(ScorePanel.class, scorePanel, "playerScoreLeft");
            JLabel rightLabel = (JLabel) read(ScorePanel.class, scorePanel, "playerScoreRight");
            assertAll(left + ":" + right + " on the " + table.getWidth() + " pixel table",
                    () -> assertEquals(left, table.getScoreLeft(), "left score"),
                    () -> assertEquals(right, table.getScoreRight(), "right score"),
                    () -> assertEquals(Integer.toString(left), leftLabel.getText(), "left score display"),
                    () -> assertEquals(Integer.toString(right), rightLabel.getText(), "right score display")
            );
        }
    }

    private static final class BallObservation {
        private final Ball ball;
        private final Point position;
        private final boolean touchesWall;
        private final boolean touchesScoringLine;

        private BallObservation(Ball ball) {
            this.ball = ball;
            position = ball.getLocation();
            touchesWall = ball.collidesWithBoundaryHorizontal();
            touchesScoringLine = ball.collidesWithBoundaryVertical();
        }
    }
}
