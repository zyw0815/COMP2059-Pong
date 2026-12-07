package org.comp2059.pong.control;

import org.comp2059.pong.GameSession;
import org.comp2059.pong.PongOptions;
import org.comp2059.pong.PongOptions.Difficulty;
import org.comp2059.pong.PongOptions.Mode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PongOptionsTest {
    @Test
    @DisplayName("TC-012.5.1 Existing defaults stay local, single-game and item-free")
    void preservesLocalDefaults() {
        GameSession game = new GameSession();
        game.reset(790, 419);
        assertAll(() -> assertEquals(Mode.LOCAL, game.snapshot().getOptions().getMode()),
                () -> assertFalse(game.snapshot().getOptions().hasPowerUps()),
                () -> assertEquals(1, game.snapshot().getBestOf()),
                () -> assertEquals(395, game.snapshot().getBallX()),
                () -> assertEquals(110, game.snapshot().getRightPaddle().getHeight()));
    }

    @Test
    @DisplayName("TC-012.5.1 A selected setup is captured, not shared as mutable menu state")
    void capturesSelectionWithoutChangingTheCurrentGame() {
        try (PongNavigation navigation = new PongNavigation(790, 419)) {
            PongOptions selected = new PongOptions(Mode.COMPUTER, Difficulty.HARD, true);
            navigation.selectOptions(selected);
            navigation.navigate(PongNavigation.Page.GAME);
            PongSessionController old = navigation.game();
            GameSession.Snapshot saved = old.snapshot();
            navigation.selectOptions(PongOptions.DEFAULT);
            assertSame(selected, old.snapshot().getOptions());
            assertSame(selected, saved.getOptions());
            navigation.navigate(PongNavigation.Page.GAME);
            assertNotSame(old, navigation.game());
            assertFalse(navigation.game().snapshot().getOptions().isComputer());
            assertThrows(IllegalStateException.class, old::start);
        }
    }

    @Test
    @DisplayName("TC-012.5.4 New Game retains configuration and starts clean")
    void retainsSetupAcrossReplacement() {
        try (PongNavigation navigation = new PongNavigation(790, 419)) {
            PongOptions selected = new PongOptions(Mode.COMPUTER, Difficulty.EASY, true);
            navigation.selectOptions(selected);
            navigation.navigate(PongNavigation.Page.GAME);
            PongSessionController old = navigation.game();
            old.start();
            navigation.navigate(PongNavigation.Page.GAME);
            assertSame(selected, navigation.game().snapshot().getOptions());
            assertFalse(old.isRunning());
            assertEquals(0, navigation.game().snapshot().getLeftScore());
            navigation.game().reset();
            assertSame(selected, navigation.game().snapshot().getOptions());
            navigation.navigate(PongNavigation.Page.MAIN);
            assertSame(selected, navigation.options());
        }
    }

    @Test
    void rejectsMissingConfigurationWithoutRetiringCurrentGame() {
        assertThrows(NullPointerException.class, () -> new PongOptions(null, Difficulty.EASY, false));
        assertThrows(NullPointerException.class, () -> new PongOptions(Mode.LOCAL, null, false));
        assertThrows(NullPointerException.class, () -> new GameSession((PongOptions) null));
        try (PongGameFlow flow = new PongGameFlow(790, 419)) {
            PongSessionController old = flow.openGame();
            assertThrows(NullPointerException.class, () -> flow.openGame(null));
            assertDoesNotThrow(old::start);
        }
    }
}
