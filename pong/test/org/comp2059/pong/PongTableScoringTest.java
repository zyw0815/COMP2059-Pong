package org.comp2059.pong;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.read;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.saveStatics;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.setActiveTable;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.velocity;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PongTableScoringTest {
    private static final int MISS_Y = 70;
    private static final int LEFT_MISS_X = 8;
    private static final int RIGHT_MISS_X = 782;
    private static final int SERVE_DELAY_MS = 1500;
    private static final int REPEAT_DELAY_MS = 10;
    private static final int CALLBACK_TIMEOUT_MS = 5000;
    private static final String[] KEY_FLAGS = {"p1UpPress", "p1DownPress", "p2UpPress", "p2DownPress"};

    private PongTable table;
    private Timer clock;
    private ScorePanel scorePanel;
    private JButton start;
    private JButton reset;
    private List<?> paddles;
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
            createTable();
            table.resetGame();
            scorePanel = new ScorePanel();
            ControlPanel controls = new ControlPanel();
            start = (JButton) read(ControlPanel.class, controls, "start");
            reset = (JButton) read(ControlPanel.class, controls, "reset");
        });
    }

    private void createTable() {
        table = new PongTable();
        clock = (Timer) read(PongTable.class, table, "clock");
        paddles = (List<?>) read(PongTable.class, table, "p");
        table.setSize(790, 419);
        setActiveTable(table);
    }

    @AfterEach
    void tearDown() throws Throwable {
        onEdt(() -> {
            if (clock != null) {
                clock.stop();
            }
            if (restore != null) {
                for (Runnable action : restore) {
                    action.run();
                }
            }
        });
    }

    @ParameterizedTest(name = "TC-007.{0} Cross the {1} scoring line between ticks")
    @CsvSource({"1, left, 10, -6, 4, 0:1", "2, right, 780, 6, 786, 1:0"})
    void scoresOnTickAfterCrossing(int caseNumber, String side, int x, int dx, int afterX, String expectedScore)
            throws Throwable {
        onEdt(() -> {
            Ball incoming = placeBall(x, dx);
            controlledTick();
            assertAll(
                    () -> assertSame(incoming, table.getBall(), "first tick keeps the original ball"),
                    () -> assertEquals(new Point(afterX, MISS_Y), incoming.getLocation(), "first tick position"),
                    () -> assertEquals("0:0", score(), "first tick score")
            );
            controlledTick();
            assertScored(expectedScore, incoming, "TC-007." + caseNumber + " " + side + " crossing");
        });
    }

    @ParameterizedTest(name = "TC-007.{0} {1}")
    @CsvSource({
            "3, Left tangency, 9, -6, 0:1",
            "4, Right tangency, 781, 6, 1:0",
            "5, One pixel across the left line, 8, -6, 0:1",
            "6, One pixel across the right line, 782, 6, 1:0",
            "7, Whole ball beyond the left line, -4, -6, 0:1",
            "8, Whole ball beyond the right line, 794, 6, 1:0",
            "9, Left miss with inward velocity, -4, 6, 0:1",
            "10, Right miss with inward velocity, 794, -6, 1:0",
            "11, Left miss with zero velocity, -4, 0, 0:1",
            "12, Right miss with zero velocity, 794, 0, 1:0"
    })
    void awardsPointToOpponentOfMiss(int caseNumber, String scenario, int x, int dx, String expectedScore)
            throws Throwable {
        onEdt(() -> {
            Ball incoming = placeBall(x, dx);
            controlledTick();
            assertScored(expectedScore, incoming, "TC-007." + caseNumber + " " + scenario);
        });
    }

    @Test
    @DisplayName("TC-007.13 Add two points to the left player's score")
    void accumulatesLeftScore() throws Throwable {
        onEdt(() -> {
            scoreMiss(RIGHT_MISS_X, 6, "1:0");
            scoreMiss(RIGHT_MISS_X, 6, "2:0");
        });
    }

    @Test
    @DisplayName("TC-007.14 Add two points to the right player's score")
    void accumulatesRightScore() throws Throwable {
        onEdt(() -> {
            scoreMiss(LEFT_MISS_X, -6, "0:1");
            scoreMiss(LEFT_MISS_X, -6, "0:2");
        });
    }

    @Test
    @DisplayName("TC-007.15 Preserve the other player's score on alternating misses")
    void accumulatesScoresIndependently() throws Throwable {
        onEdt(this::scoreAlternatingPoints);
    }

    @Test
    @DisplayName("TC-007.16 Count one point across subsequent ticks")
    void doesNotCountSameMissTwice() throws Throwable {
        onEdt(() -> {
            scoreMiss(RIGHT_MISS_X, 6, "1:0");
            Ball replacement = table.getBall();
            for (int tick = 1; tick <= 3; tick++) {
                controlledTick();
                assertSame(replacement, table.getBall(), "active ball after tick " + tick);
                assertEquals("1:0", score(), "score after tick " + tick);
            }
        });
    }

    @Test
    @DisplayName("TC-007.17 Update both displayed scores after each point")
    void updatesLabelsAfterEachPoint() throws Throwable {
        onEdt(() -> {
            JLabel leftName = (JLabel) scorePanel.getComponent(1);
            JLabel rightName = (JLabel) scorePanel.getComponent(3);
            assertEquals("Player 1:", leftName.getText().trim());
            assertEquals("Player 2:", rightName.getText().trim());
            assertEquals("0:0", displayedScore());
            scoreMiss(RIGHT_MISS_X, 6, "1:0");
            assertEquals("1:0", displayedScore());
            scoreMiss(LEFT_MISS_X, -6, "1:1");
            assertEquals("1:1", displayedScore());
            scoreMiss(RIGHT_MISS_X, 6, "2:1");
            assertEquals("2:1", displayedScore());
        });
    }

    @Test
    @DisplayName("TC-007.18 Replace the scored ball with a fresh serve ball")
    void createsBallWithNormalServeSpeed() throws Throwable {
        onEdt(() -> {
            scoreMiss(RIGHT_MISS_X, 6, "1:0");
            Ball replacement = table.getBall();
            Point2D.Double speed = velocity(replacement);
            assertAll(
                    () -> assertEquals(12, replacement.getAsRectangle().width, "diameter"),
                    () -> assertEquals(12, replacement.getAsRectangle().height, "diameter"),
                    () -> assertEquals(6.0, Math.abs(speed.x), "horizontal speed"),
                    () -> assertEquals(6.0, Math.abs(speed.y), "vertical speed")
            );
        });
    }

    @Test
    @DisplayName("TC-007.19 Preserve both paddles after a point")
    void keepsPaddlePositionsAndEnabledStates() throws Throwable {
        onEdt(() -> {
            Paddle left = paddle(0);
            Paddle right = paddle(1);
            left.moveDown();
            right.moveUp();
            right.setEnabled(false);
            Rectangle beforeLeft = left.getBounds();
            Rectangle beforeRight = right.getBounds();
            scoreMiss(RIGHT_MISS_X, 6, "1:0");
            assertAll(
                    () -> assertEquals(beforeLeft, paddle(0).getBounds(), "left bounds"),
                    () -> assertEquals(beforeRight, paddle(1).getBounds(), "right bounds"),
                    () -> assertTrue((Boolean) read(Paddle.class, paddle(0), "enabled"), "left enabled"),
                    () -> assertFalse((Boolean) read(Paddle.class, paddle(1), "enabled"), "right disabled")
            );
        });
    }

    @Test
    @DisplayName("TC-007.20 Record replacement ball displacement in the scoring tick")
    void recordsMovementBeforeServeDelay() throws Throwable {
        onEdt(() -> {
            Point launch = table.getBall().getLocation();
            scoreMiss(RIGHT_MISS_X, 6, "1:0");
            Ball replacement = table.getBall();
            Point afterScore = replacement.getLocation();
            Point movement = new Point(afterScore.x - launch.x, afterScore.y - launch.y);
            Point singleStep = new Point(6 * replacement.getDirectionX(), 6 * replacement.getDirectionY());
            System.out.printf(
                    "TC-007.20 launch=%s, after score=%s, direction=(%d,%d), displacement=%s, equals one move=%b%n",
                    launch, afterScore, replacement.getDirectionX(), replacement.getDirectionY(),
                    movement, movement.equals(singleStep));
        });
    }

    @Test
    @DisplayName("TC-007.21 Schedule the post-point delay with the normal repeat interval")
    void setsServeAndRepeatDelays() throws Throwable {
        onEdt(() -> {
            placeBall(LEFT_MISS_X, -6);
            table.ballAction();
            assertEquals("0:1", score());
            assertServePending();
        });
    }

    @Test
    @DisplayName("TC-007.22 Continue the same ball on scheduled ticks after the serve delay")
    void continuesAfterRealTimerScores() throws Throwable {
        TickObserver observer = new TickObserver();
        onEdt(() -> {
            observer.install(3);
            start.doClick(0);
            placeBall(LEFT_MISS_X, -6);
        });

        Tick point = observer.await("scoring");
        Tick firstServe = observer.await("first serve");
        Tick secondServe = observer.await("second serve");

        long firstDelay = elapsedMillis(point, firstServe);
        long repeatInterval = elapsedMillis(firstServe, secondServe);
        System.out.printf("TC-007.22 scoring ball=%s, first serve tick=%d ms (%s -> %s), "
                        + "next tick after %d ms (%s -> %s)%n",
                point.afterPosition, firstDelay, firstServe.beforePosition, firstServe.afterPosition,
                repeatInterval, secondServe.beforePosition, secondServe.afterPosition);
        assertNotSame(point.beforeBall, point.afterBall, "scoring callback replaces the ball");
        assertEquals("0:1", point.score, "score after the scoring callback");
        assertTrue(firstDelay >= SERVE_DELAY_MS - 75, "first callback after score: " + firstDelay + " ms");
        assertEquals(point.afterPosition, firstServe.beforePosition, "ball stays at post-score position until callback");
        assertContinuedServe(point.afterBall, firstServe, "0:1");
        assertEquals(firstServe.afterPosition, secondServe.beforePosition, "ball position before second callback");
        assertContinuedServe(point.afterBall, secondServe, "0:1");
    }

    @Test
    @DisplayName("TC-007.23 Clear both counters and displayed scores on Reset")
    void resetClearsBothScores() throws Throwable {
        onEdt(() -> {
            start.doClick(0);
            scoreAlternatingPoints();
            assertEquals("2:1", displayedScore(), "pre-reset label values");
            reset.doClick(0);
            assertEquals("0:0", score(), "reset counters");
            assertEquals("0:0", displayedScore(), "reset labels");
        });
    }

    @Test
    @DisplayName("TC-007.24 Restore the initial layout and stop the clock on Reset")
    void resetRestoresBallAndPaddles() throws Throwable {
        onEdt(() -> {
            start.doClick(0);
            Point launch = table.getBall().getLocation();
            Rectangle left = paddle(0).getBounds();
            Rectangle right = paddle(1).getBounds();
            Ball previousBall = placeBall(200, 6);
            paddle(0).moveDown();
            paddle(1).moveUp();

            reset.doClick(0);

            assertAll(
                    () -> assertNotSame(previousBall, table.getBall(), "fresh ball"),
                    () -> assertEquals(launch, table.getBall().getLocation(), "restored launch position"),
                    () -> assertEquals(left, paddle(0).getBounds(), "left reset position"),
                    () -> assertEquals(right, paddle(1).getBounds(), "right reset position"),
                    () -> assertFalse(clock.isRunning(), "timer stopped")
            );
        });
    }

    @ParameterizedTest(name = "TC-007.25 Reset clears {0} without a release")
    @MethodSource("directionKeys")
    void resetClearsPressedKeys(String keyName, int key, String pressedFlag) throws Throwable {
        onEdt(() -> {
            start.doClick(0);
            table.keyPressed(new KeyEvent(table, KeyEvent.KEY_PRESSED, 0, 0, key, KeyEvent.CHAR_UNDEFINED));
            assertTrue(isPressed(pressedFlag), keyName + " sets its flag before reset");
            reset.doClick(0);
            for (String flag : KEY_FLAGS) {
                assertFalse(isPressed(flag), keyName + " held across Reset: " + flag);
            }
        });
    }

    private static Stream<Arguments> directionKeys() {
        return Stream.of(
                Arguments.of("Q", KeyEvent.VK_Q, "p1UpPress"),
                Arguments.of("A", KeyEvent.VK_A, "p1DownPress"),
                Arguments.of("Up", KeyEvent.VK_UP, "p2UpPress"),
                Arguments.of("Down", KeyEvent.VK_DOWN, "p2DownPress")
        );
    }

    @Test
    @DisplayName("TC-007.26 Switch available buttons between ready and active play")
    void switchesStartAndResetAvailability() throws Throwable {
        onEdt(() -> {
            assertButtons(true, false);
            start.doClick(0);
            assertButtons(false, true);
            reset.doClick(0);
            assertButtons(true, false);
        });
    }

    @Test
    @DisplayName("TC-007.27 Cancel the pending serve callback on Reset")
    void resetCancelsPendingServe() throws Throwable {
        TickObserver observer = new TickObserver();
        Point[] resetPosition = new Point[1];
        onEdt(() -> {
            observer.install(1);
            start.doClick(0);
            placeBall(RIGHT_MISS_X, 6);
            table.ballAction();
            assertEquals("1:0", score());
            assertServePending();
            reset.doClick(0);
            resetPosition[0] = table.getBall().getLocation();
        });

        assertNull(observer.poll(SERVE_DELAY_MS + 250),
                "no callback from the previous serve should reach the reset game");
        onEdt(() -> assertAll(
                () -> assertEquals(resetPosition[0], table.getBall().getLocation(), "ball remains at reset position"),
                () -> assertEquals("0:0", score(), "score remains cleared"),
                () -> assertFalse(clock.isRunning(), "timer stopped"),
                () -> assertEquals(0, clock.getInitialDelay(), "reset delay")
        ));
    }

    @Test
    @DisplayName("TC-007.28 Start normally after Reset and schedule a new post-point delay")
    void restartsAfterResetDuringServeDelay() throws Throwable {
        TickObserver observer = new TickObserver();
        onEdt(() -> {
            observer.install(1);
            start.doClick(0);
            placeBall(RIGHT_MISS_X, 6);
            table.ballAction();
            assertEquals("1:0", score());
            reset.doClick(0);
            assertEquals("0:0", score(), "new game starts at zero");
            start.doClick(0);
            assertEquals(0, clock.getInitialDelay(), "normal start delay");
        });

        Tick first = observer.await("first callback after restart");
        assertContinuedServe(first.beforeBall, first, "0:0");
        onEdt(() -> {
            Ball incoming = placeBall(LEFT_MISS_X, -6);
            table.ballAction();
            assertScored("0:1", incoming);
            assertServePending();
        });
    }

    @Test
    @DisplayName("TC-007.29 Ignore Start Game while the next serve is pending")
    void cannotStartAgainDuringPostPointDelay() throws Throwable {
        onEdt(() -> {
            start.doClick(0);
            placeBall(RIGHT_MISS_X, 6);
            table.ballAction();
            assertEquals("1:0", score());
            Ball replacement = table.getBall();
            Point position = replacement.getLocation();

            assertButtons(false, true);
            assertServePending();
            boolean[] clicked = {false};
            start.addActionListener(event -> clicked[0] = true);
            start.doClick(0);

            assertFalse(clicked[0], "disabled button does not dispatch a click");
            assertButtons(false, true);
            assertServePending();
            assertEquals("1:0", score(), "score stays unchanged");
            assertSame(replacement, table.getBall(), "replacement ball stays in play");
            assertEquals(position, replacement.getLocation(), "ball stays at post-score position");
        });
    }

    @Test
    @DisplayName("TC-007.30 First Start Game initializes a table and starts its clock")
    void initializesFreshTableOnFirstStart() throws Throwable {
        TickObserver observer = new TickObserver();
        AtomicReference<Ball> initializedBall = new AtomicReference<>();
        onEdt(() -> {
            // A fresh launch has not yet set the shared field bounds.
            Ball.setTableBounds(0, 0, 0, 0);
            Paddle.setTableBounds(0, 0, 0, 0);
            createTable();
            Ball placeholder = table.getBall();
            observer.install(1);

            try {
                start.doClick(0);
                Ball serve = table.getBall();
                Rectangle left = paddle(0).getBounds();
                Rectangle right = paddle(1).getBounds();
                int paddleTop = table.getHeight() / 2 - 55;
                Rectangle ballBounds = serve.getAsRectangle();
                assertAll(
                        () -> assertNotSame(placeholder, serve, "first Start replaces the placeholder ball"),
                        () -> assertEquals(new Dimension(12, 12), ballBounds.getSize(), "ball diameter"),
                        () -> assertFalse(serve.collidesWithBoundaryHorizontal(), "serve starts clear of the walls"),
                        () -> assertFalse(serve.collidesWithBoundaryVertical(), "serve starts clear of the scoring lines"),
                        () -> assertEquals(new Rectangle(5, paddleTop, 10, 110), left, "left paddle layout"),
                        () -> assertTrue(right.x >= table.getWidth() / 2, "right paddle on the right half"),
                        () -> assertEquals(new Rectangle(right.x, paddleTop, 10, 110), right, "right paddle layout"),
                        () -> assertEquals("0:0", score(), "initial score"),
                        () -> assertTrue(clock.isRunning(), "Start starts the ball timer")
                );
                initializedBall.set(serve);
            } catch (RuntimeException | Error failure) {
                clock.stop();
                throw failure;
            }
        });

        Tick first = observer.await("first callback after the initial Start Game");
        assertContinuedServe(initializedBall.get(), first, "0:0");
    }

    private void scoreAlternatingPoints() {
        scoreMiss(RIGHT_MISS_X, 6, "1:0");
        scoreMiss(LEFT_MISS_X, -6, "1:1");
        scoreMiss(RIGHT_MISS_X, 6, "2:1");
    }

    private void scoreMiss(int x, int dx, String expectedScore) {
        Ball incoming = placeBall(x, dx);
        controlledTick();
        assertScored(expectedScore, incoming);
    }

    private Ball placeBall(int x, int dx) {
        Ball ball = table.getBall();
        ball.setLocation(x, MISS_Y);
        ball.setSpeed(dx, 0);
        return ball;
    }

    private void controlledTick() {
        try {
            table.ballAction();
        } finally {
            clock.stop();
        }
    }

    private void assertScored(String expectedScore, Ball incoming) {
        assertScored(expectedScore, incoming, "Scoring tick");
    }

    private void assertScored(String expectedScore, Ball incoming, String scenario) {
        assertAll(scenario,
                () -> assertEquals(expectedScore, score(), "score (left:right)"),
                () -> assertNotSame(incoming, table.getBall(), "replace the missed ball")
        );
    }

    private String score() {
        return table.getScoreLeft() + ":" + table.getScoreRight();
    }

    private String displayedScore() {
        JLabel left = (JLabel) scorePanel.getComponent(2);
        JLabel right = (JLabel) scorePanel.getComponent(4);
        return left.getText() + ":" + right.getText();
    }

    private Paddle paddle(int index) {
        return (Paddle) paddles.get(index);
    }

    private boolean isPressed(String flag) {
        return (Boolean) read(PongTable.class, table, flag);
    }

    private void assertServePending() {
        assertAll(
                () -> assertTrue(clock.isRunning(), "post-point timer is running"),
                () -> assertEquals(SERVE_DELAY_MS, clock.getInitialDelay(), "initial delay"),
                () -> assertEquals(REPEAT_DELAY_MS, clock.getDelay(), "repeat delay")
        );
    }

    private void assertButtons(boolean startEnabled, boolean resetEnabled) {
        assertAll(
                () -> assertEquals(startEnabled, start.isEnabled(), "Start Game enabled"),
                () -> assertEquals(resetEnabled, reset.isEnabled(), "Reset enabled")
        );
    }

    private static void assertContinuedServe(Ball expected, Tick tick, String expectedScore) {
        assertAll(
                () -> assertSame(expected, tick.beforeBall, "ball at callback start"),
                () -> assertSame(expected, tick.afterBall, "ball at callback end"),
                () -> assertNotEquals(tick.beforePosition, tick.afterPosition, "serve ball moves"),
                () -> assertEquals(expectedScore, tick.score, "no new point during serve")
        );
    }

    private static long elapsedMillis(Tick start, Tick next) {
        return TimeUnit.NANOSECONDS.toMillis(next.startedNanos - start.startedNanos);
    }

    private static void onEdt(Runnable check) throws Throwable {
        try {
            SwingUtilities.invokeAndWait(check);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private final class TickObserver {
        private final BlockingQueue<CompletableFuture<Tick>> ticks = new LinkedBlockingQueue<>();

        void install(int stopAfter) {
            clock.removeActionListener(table);
            clock.addActionListener(new ActionListener() {
                private int count;

                @Override
                public void actionPerformed(ActionEvent event) {
                    CompletableFuture<Tick> result = new CompletableFuture<>();
                    try {
                        long started = System.nanoTime();
                        Ball before = table.getBall();
                        Point beforePosition = before.getLocation();
                        table.actionPerformed(event);
                        Ball after = table.getBall();

                        if (++count == stopAfter) {
                            clock.stop();
                        }
                        result.complete(new Tick(started, before, beforePosition, after, after.getLocation(), score()));
                    } catch (RuntimeException | Error failure) {
                        clock.stop();
                        result.completeExceptionally(failure);
                    }
                    ticks.add(result);
                }
            });
        }

        Tick await(String description) throws Throwable {
            Tick tick = poll(CALLBACK_TIMEOUT_MS);
            assertNotNull(tick, "timed out waiting for " + description);
            return tick;
        }

        Tick poll(long timeoutMillis) throws Throwable {
            CompletableFuture<Tick> result = ticks.poll(timeoutMillis, TimeUnit.MILLISECONDS);
            if (result == null) {
                return null;
            }
            try {
                return result.get();
            } catch (ExecutionException failure) {
                throw failure.getCause();
            }
        }
    }

    private static final class Tick {
        final long startedNanos;
        final Ball beforeBall;
        final Point beforePosition;
        final Ball afterBall;
        final Point afterPosition;
        final String score;

        Tick(long startedNanos, Ball beforeBall, Point beforePosition,
                Ball afterBall, Point afterPosition, String score) {
            this.startedNanos = startedNanos;
            this.beforeBall = beforeBall;
            this.beforePosition = beforePosition;
            this.afterBall = afterBall;
            this.afterPosition = afterPosition;
            this.score = score;
        }
    }
}
