package org.comp2059.pong;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.ballAt;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.leftPaddle;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.printObservation;
import static org.comp2059.pong.BallCollisionTest.CollisionFixtures.velocity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import static java.util.concurrent.TimeUnit.NANOSECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;

class BallCollisionTerminationTest {
    private static final int STARTUP_SECONDS = 10;
    private static final int HANDLER_SECONDS = 2;
    private static final String READY = "collision probe ready";
    private static final String RESULT_PREFIX = "collision result: ";

    @Test
    @DisplayName("TC-006.7 Top-wall overlap returns when the ball is moving away")
    void doesNotStallWhenLeavingTopWall() throws Exception {
        String result = runCollisionProbe(7);
        printObservation(7, "after top-wall contact: " + result);
        assertEquals(1, verticalDirection(result), "the ball should continue down: " + result);
        assertTrue(result.endsWith(", wall overlap=false"), "the ball should clear the top wall: " + result);
    }

    @Test
    @DisplayName("TC-006.8 Bottom-wall overlap returns when the ball is moving away")
    void doesNotStallWhenLeavingBottomWall() throws Exception {
        String result = runCollisionProbe(8);
        printObservation(8, "after bottom-wall contact: " + result);
        assertEquals(-1, verticalDirection(result), "the ball should continue up: " + result);
        assertTrue(result.endsWith(", wall overlap=false"), "the ball should clear the bottom wall: " + result);
    }

    @Test
    @DisplayName("TC-006.9 Wall handler returns for an overlapping ball with zero vertical speed")
    void doesNotStallWithZeroVerticalSpeed() throws Exception {
        printObservation(9, "after parallel wall contact: " + runCollisionProbe(9));
    }

    @Test
    @DisplayName("TC-006.10 Wall handler returns when the ball touches both walls")
    void doesNotStallBetweenWalls() throws Exception {
        printObservation(10, "after narrow-field contact: " + runCollisionProbe(10));
    }

    @Test
    @DisplayName("TC-006.25 Paddle handler returns for an overlapping stationary ball")
    void doesNotStallOnStationaryPaddleOverlap() throws Exception {
        printObservation(25, "after stationary paddle contact: " + runCollisionProbe(25));
    }

    private static int verticalDirection(String result) {
        return Integer.parseInt(result.substring(0, result.indexOf(' ')));
    }

    private static String runCollisionProbe(int caseNumber) throws Exception {
        String executable = File.separatorChar == '\\' ? "java.exe" : "java";
        String javaCommand = Paths.get(System.getProperty("java.home"), "bin", executable).toString();
        String classpath = classLocation(CollisionProbe.class) + File.pathSeparator + classLocation(Ball.class);
        ProcessBuilder builder = new ProcessBuilder(javaCommand, "-Djava.awt.headless=true", "-cp", classpath,
                CollisionProbe.class.getName(), Integer.toString(caseNumber))
                .redirectErrorStream(true);

        try (ProbeProcess child = new ProbeProcess(builder)) {
            awaitReady(child.output, caseNumber);
            // Start the clock after the child has set up the fixture.
            long deadline = System.nanoTime() + SECONDS.toNanos(HANDLER_SECONDS);
            child.input.write(1);
            child.input.flush();
            if (!child.process.waitFor(deadline - System.nanoTime(), NANOSECONDS)) {
                return fail("TC-006." + caseNumber + " collision handler did not return within "
                        + HANDLER_SECONDS + " seconds");
            }
            if (child.process.exitValue() != 0) {
                throw new IllegalStateException("Collision probe exited with code " + child.process.exitValue()
                        + " in TC-006." + caseNumber + ": " + child.output.readLine());
            }
            String result = child.output.readLine();
            if (result == null || !result.startsWith(RESULT_PREFIX)) {
                throw new IllegalStateException("Collision probe did not report a result in TC-006."
                        + caseNumber + ": " + result);
            }
            return result.substring(RESULT_PREFIX.length());
        }
    }

    private static final class ProbeProcess implements Closeable {
        private final Process process;
        private final BufferedReader output;
        private final OutputStream input;

        ProbeProcess(ProcessBuilder builder) throws IOException {
            process = builder.start();
            output = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            input = process.getOutputStream();
        }

        @Override
        public void close() throws IOException {
            // Stop the child before closing the reader, which may be waiting for the ready signal.
            stopChild();
            try {
                input.close();
            } catch (IOException failure) {
                try {
                    output.close();
                } catch (IOException closingOutput) {
                    failure.addSuppressed(closingOutput);
                }
                throw failure;
            }
            output.close();
        }

        private void stopChild() throws IOException {
            if (!process.isAlive()) {
                return;
            }
            process.destroyForcibly();
            try {
                if (!process.waitFor(5, SECONDS)) {
                    throw new IOException("Could not terminate the child collision probe");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Interrupted while terminating the child collision probe", e);
            }
        }
    }

    private static void awaitReady(BufferedReader output, int caseNumber) throws Exception {
        FutureTask<String> readiness = new FutureTask<>(() -> {
            StringBuilder startupOutput = new StringBuilder();
            String line;
            while ((line = output.readLine()) != null) {
                if (READY.equals(line)) {
                    return READY;
                }
                startupOutput.append(line).append('\n');
            }
            return startupOutput.toString();
        });
        Thread reader = new Thread(readiness, "collision-probe-startup");
        reader.setDaemon(true);
        reader.start();
        try {
            String response = readiness.get(STARTUP_SECONDS, SECONDS);
            if (!READY.equals(response)) {
                throw new IllegalStateException("Collision probe did not start for TC-006." + caseNumber
                        + ": " + response);
            }
        } catch (TimeoutException e) {
            throw new IllegalStateException("Collision probe startup timed out for TC-006." + caseNumber, e);
        }
    }

    private static String classLocation(Class<?> type) throws Exception {
        return Paths.get(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    }

    public static final class CollisionProbe {
        public static void main(String[] args) throws Exception {
            int caseNumber = Integer.parseInt(args[0]);
            Ball.setTableBounds(3, 787, 3, 416);
            Ball ball;
            switch (caseNumber) {
                case 7:
                    ball = ballAt(100, 7, 3, 4);
                    break;
                case 8:
                    ball = ballAt(100, 412, 3, -4);
                    break;
                case 9:
                    ball = ballAt(100, 7, 3, 0);
                    break;
                case 10:
                    Ball.setTableBounds(3, 787, 0, 12);
                    ball = ballAt(100, 6, 3, 4);
                    break;
                case 25:
                    ball = ballAt(20, 200, 0, 0);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown collision fixture: " + caseNumber);
            }
            System.out.println(READY);
            System.out.flush();
            if (System.in.read() != 1) {
                throw new IllegalStateException("Missing collision probe start signal");
            }

            if (caseNumber == 25) {
                ball.collisionPaddle(leftPaddle());
            } else {
                ball.collisionBoundaryHorizontal();
            }

            Point centre = ball.getLocation();
            String wallState = caseNumber == 7 || caseNumber == 8
                    ? ", wall overlap=" + ball.collidesWithBoundaryHorizontal() : "";
            System.out.println(RESULT_PREFIX + ball.getDirectionY() + " at " + centre + ", velocity " + velocity(ball)
                    + wallState);
        }
    }
}
