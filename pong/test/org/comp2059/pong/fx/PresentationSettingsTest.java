package org.comp2059.pong.fx;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class PresentationSettingsTest {
    @TempDir Path directory;
    @Test void persistsEveryPreferenceWithoutReplacingHistory() throws Exception {
        Path history = directory.resolve("history.csv"); Files.write(history, new byte[] {1, 2, 3});
        Path file = directory.resolve("settings.properties"); BackgroundSettings before = new BackgroundSettings(file);
        before.chinese = true; before.fullscreen = true; before.reducedMotion = true;
        before.sound = false; before.volume = .82; before.cues.remove(SoundCue.CORE);
        assertTrue(before.remap(0, KeyCode.W)); before.select(BackgroundTheme.COCOA);
        BackgroundSettings after = new BackgroundSettings(file);
        assertAll(() -> assertTrue(after.chinese), () -> assertTrue(after.fullscreen),
                () -> assertTrue(after.reducedMotion), () -> assertFalse(after.sound),
                () -> assertEquals(.82, after.volume), () -> assertFalse(after.cues.contains(SoundCue.CORE)),
                () -> assertEquals(KeyCode.W, after.keys[0]), () -> assertEquals(BackgroundTheme.COCOA, after.theme),
                () -> assertArrayEquals(new byte[] {1, 2, 3}, Files.readAllBytes(history)));
    }
    @Test void duplicateReservedAndModifiedBindingsDoNotReplaceValidKeys() {
        BackgroundSettings settings = new BackgroundSettings(directory.resolve("settings.properties"));
        for (KeyCode key : Arrays.asList(KeyCode.A, KeyCode.ESCAPE, KeyCode.ENTER, KeyCode.TAB, KeyCode.SHIFT))
            assertFalse(settings.remap(0, key), key.name());
        assertEquals(KeyCode.Q, settings.keys[0]);
        assertTrue(settings.remap(0, KeyCode.SPACE));
        assertFalse(settings.remap(1, KeyCode.SPACE));
    }
    @Test void defaultsAffectOnlyTheCurrentCategory() {
        BackgroundSettings settings = new BackgroundSettings(directory.resolve("settings.properties"));
        settings.chinese = true; settings.volume = .3; settings.cues.clear(); settings.select(BackgroundTheme.PLUM);
        settings.defaults("Audio");
        assertTrue(settings.chinese); assertEquals(BackgroundTheme.PLUM, settings.theme);
        assertEquals(.6, settings.volume); assertEquals(SoundCue.values().length, settings.cues.size());
        settings.defaults("Display"); assertFalse(settings.chinese); assertEquals(BackgroundTheme.PLUM, settings.theme);
    }
    @Test void malformedIndependentFieldsKeepValidPreferences() throws Exception {
        Path file = directory.resolve("settings.properties");
        Files.write(file, Arrays.asList("background=FOREST", "language=zh", "volume=NaN", "key.0=A", "sound.CORE=false"), StandardCharsets.UTF_8);
        BackgroundSettings settings = new BackgroundSettings(file);
        assertEquals(BackgroundTheme.FOREST, settings.theme); assertTrue(settings.chinese);
        assertEquals(.6, settings.volume); assertEquals(KeyCode.Q, settings.keys[0]);
        assertFalse(settings.cues.contains(SoundCue.CORE));
    }
}
