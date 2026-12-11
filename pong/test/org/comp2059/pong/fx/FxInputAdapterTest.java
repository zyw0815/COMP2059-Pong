package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.comp2059.pong.GameSession.Control;
import org.comp2059.pong.control.PaddleInput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-017.3 JavaFX input conversion")
class FxInputAdapterTest {
    private final RecordingInput input = new RecordingInput();
    private int refreshes;
    private final FxInputAdapter adapter = new FxInputAdapter(input, () -> refreshes++);

    @ParameterizedTest
    @CsvSource({"Q, LEFT_UP", "A, LEFT_DOWN", "UP, RIGHT_UP", "DOWN, RIGHT_DOWN"})
    void convertsPressAndRelease(KeyCode code, Control expected) {
        KeyEvent press = event(KeyEvent.KEY_PRESSED, code);
        KeyEvent release = event(KeyEvent.KEY_RELEASED, code);
        adapter.handle(press);
        adapter.handle(release);
        assertAll(() -> assertEquals(Collections.singletonList(expected), input.presses),
                () -> assertEquals(Collections.singletonList(expected), input.releases),
                () -> assertTrue(press.isConsumed()),
                () -> assertTrue(release.isConsumed()),
                () -> assertEquals(1, refreshes));
    }

    @Test
    void unrelatedAndTypedEventsAreNotConsumed() {
        KeyEvent press = event(KeyEvent.KEY_PRESSED, KeyCode.X);
        KeyEvent release = event(KeyEvent.KEY_RELEASED, KeyCode.X);
        KeyEvent typed = event(KeyEvent.KEY_TYPED, KeyCode.UNDEFINED);
        adapter.handle(press);
        adapter.handle(release);
        adapter.handle(typed);
        assertFalse(press.isConsumed());
        assertFalse(release.isConsumed());
        assertFalse(typed.isConsumed());
        assertTrue(input.presses.isEmpty());
        assertTrue(input.releases.isEmpty());
        assertEquals(0, refreshes);
    }

    @Test
    void mapsIndependentAndOppositeKeysWithoutInventingMovement() {
        adapter.handle(event(KeyEvent.KEY_PRESSED, KeyCode.Q));
        adapter.handle(event(KeyEvent.KEY_PRESSED, KeyCode.A));
        adapter.handle(event(KeyEvent.KEY_PRESSED, KeyCode.DOWN));
        adapter.handle(event(KeyEvent.KEY_RELEASED, KeyCode.A));
        assertEquals(Arrays.asList(Control.LEFT_UP, Control.LEFT_DOWN, Control.RIGHT_DOWN), input.presses);
        assertEquals(Collections.singletonList(Control.LEFT_DOWN), input.releases);
    }

    @Test
    void focusLossAndCloseClearInputAndRetiredEventsAreIgnored() {
        adapter.focusChanged(true);
        assertEquals(0, input.clears);
        adapter.focusChanged(false);
        assertEquals(1, input.clears);
        adapter.close();
        adapter.close();
        adapter.focusChanged(false);
        KeyEvent retired = event(KeyEvent.KEY_PRESSED, KeyCode.Q);
        adapter.handle(retired);
        assertEquals(2, input.clears);
        assertTrue(input.presses.isEmpty());
        assertFalse(retired.isConsumed());
        assertEquals(0, refreshes);
    }

    @Test
    void configuredKeysReplaceDefaultsAndStillClearHeldInput() {
        BackgroundSettings settings = new BackgroundSettings(null);
        assertTrue(settings.remap(0, KeyCode.W));
        FxInputAdapter mapped = new FxInputAdapter(input, () -> refreshes++, settings);
        mapped.handle(event(KeyEvent.KEY_PRESSED, KeyCode.Q)); assertTrue(input.presses.isEmpty());
        mapped.handle(event(KeyEvent.KEY_PRESSED, KeyCode.W)); mapped.handle(event(KeyEvent.KEY_RELEASED, KeyCode.W));
        assertEquals(Collections.singletonList(Control.LEFT_UP), input.presses);
        assertEquals(Collections.singletonList(Control.LEFT_UP), input.releases);
        mapped.focusChanged(false); mapped.close(); assertEquals(2, input.clears);
    }

    private static KeyEvent event(javafx.event.EventType<KeyEvent> type, KeyCode code) {
        return new KeyEvent(type, "", "", code, false, false, false, false);
    }

    private static final class RecordingInput implements PaddleInput {
        private final List<Control> presses = new ArrayList<>();
        private final List<Control> releases = new ArrayList<>();
        private int clears;

        @Override
        public boolean press(Control control) {
            presses.add(control);
            return true;
        }

        @Override
        public void release(Control control) {
            releases.add(control);
        }

        @Override
        public void clearHeldControls() {
            clears++;
        }
    }
}
