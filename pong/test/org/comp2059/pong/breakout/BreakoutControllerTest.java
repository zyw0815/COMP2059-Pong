package org.comp2059.pong.breakout;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.comp2059.pong.breakout.BreakoutController.Input;
import org.comp2059.pong.breakout.BreakoutSession.State;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-018 Breakout input, clock and disposal")
class BreakoutControllerTest {
    @Test
    @DisplayName("TC-018.18 Independent held directions cancel, release stops, stalls cap at 50 ms")
    void heldInput() {
        try (BreakoutSession game = new BreakoutSession(true, true)) {
            game.state = State.PLAYING;
            try (BreakoutController controller = new BreakoutController(game)) {
                controller.input(Input.REAR_UP, true);
                controller.input(Input.REAR_DOWN, true);
                controller.input(Input.FRONT_DOWN, true);
                controller.pulse(0);
                controller.pulse(100_000_000);
                assertEquals(209.5, game.paddleY[0]);
                assertEquals(239.5, game.paddleY[1]);
                controller.input(Input.REAR_DOWN, false);
                controller.input(Input.FRONT_DOWN, false);
                controller.pulse(110_000_000);
                assertEquals(203.5, game.paddleY[0]);
                assertEquals(239.5, game.paddleY[1]);
                controller.releaseInput();
                controller.pulse(5_000_000_000L);
                controller.pulse(5_010_000_000L);
                assertEquals(203.5, game.paddleY[0]);
            }
        }
    }

    @Test
    @DisplayName("TC-018.19 Focus pause freezes countdown and resume requires fresh input")
    void pause() {
        try (BreakoutSession game = new BreakoutSession(true, true)) {
            try (BreakoutController controller = new BreakoutController(game)) {
                controller.pulse(0);
                controller.pulse(10_000_000);
                controller.pause();
                long wait = game.serveNanos;
                controller.pulse(10_000_000_000L);
                assertEquals(wait, game.serveNanos);
                controller.resume();
                controller.pulse(20_000_000_000L);
                assertEquals(wait, game.serveNanos);
                controller.pulse(20_010_000_000L);
                assertEquals(wait - 10_000_000, game.serveNanos);
            }
        }
    }

    @Test
    @DisplayName("TC-018.20 Closed controllers cannot mutate a disposed session")
    void disposal() {
        try (BreakoutSession game = new BreakoutSession(true, true)) {
            try (BreakoutController controller = new BreakoutController(game)) {
                controller.input(Input.REAR_UP, true);
                controller.close();
                controller.close();
                controller.pulse(0);
                controller.input(Input.REAR_DOWN, true);
                controller.pulse(50_000_000);
                controller.resume();
                assertEquals(State.CLOSED, controller.snapshot().state);
                assertEquals(209.5, game.paddleY[0]);
                assertNull(controller.snapshot().result);
            }
        }
    }

    @Test
    @DisplayName("TC-018.21 Backwards timestamps cannot replay already consumed time")
    void monotonic() {
        try (BreakoutSession game = new BreakoutSession(false, true)) {
            game.state = State.PLAYING;
            try (BreakoutController controller = new BreakoutController(game)) {
                controller.input(Input.REAR_DOWN, true);
                controller.pulse(100_000_000);
                controller.pulse(90_000_000);
                controller.pulse(110_000_000);
                assertEquals(215.5, game.paddleY[0]);
            }
        }
    }

    @Test
    @DisplayName("TC-018.23 Countdown presses and pre-miss held keys cannot leak into the next serve")
    void serveClearsInput() {
        try (BreakoutSession game = new BreakoutSession(false, true)) {
            try (BreakoutController controller = new BreakoutController(game)) {
                controller.input(Input.REAR_DOWN, true);
                game.state = State.PLAYING;
                controller.pulse(0);
                controller.pulse(10_000_000);
                assertEquals(209.5, game.paddleY[0]);
                controller.input(Input.REAR_DOWN, true);
                game.x = -5;
                game.y = 10;
                game.vx = -420;
                controller.pulse(20_000_000);
                assertEquals(State.SERVING, game.state);
                double afterMiss = game.paddleY[0];
                game.state = State.PLAYING;
                controller.pulse(30_000_000);
                assertEquals(afterMiss, game.paddleY[0]);
            }
        }
    }
}
