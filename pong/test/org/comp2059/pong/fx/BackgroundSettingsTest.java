package org.comp2059.pong.fx;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class BackgroundSettingsTest {
    @TempDir Path directory;
    @Test void eightDistinctBackgroundsPersistAcrossRestart() {
        Path file = directory.resolve("settings.properties");
        HashSet<String> colours = new HashSet<>();
        for (BackgroundTheme theme : BackgroundTheme.values()) {
            BackgroundSettings settings = new BackgroundSettings(file); settings.select(theme);
            assertEquals(theme, new BackgroundSettings(file).theme); colours.add(theme.court);
        }
        assertEquals(8, colours.size());
    }
    @Test void malformedAndUnwritablePreferencesKeepTheApplicationUsable() throws IOException {
        Path file = directory.resolve("settings.properties");
        Files.write(file, Collections.singletonList("background=NOT_A_THEME"), StandardCharsets.UTF_8);
        BackgroundSettings settings = new BackgroundSettings(file);
        assertEquals(BackgroundTheme.SLATE, settings.theme); assertFalse(settings.notice.isEmpty());
        Path blocker = directory.resolve("not-a-directory"); Files.write(blocker, new byte[] {1});
        settings = new BackgroundSettings(blocker.resolve("settings.properties")); settings.select(BackgroundTheme.PLUM);
        assertEquals(BackgroundTheme.PLUM, settings.theme); assertTrue(settings.notice.contains("could not be saved"));
    }
}
