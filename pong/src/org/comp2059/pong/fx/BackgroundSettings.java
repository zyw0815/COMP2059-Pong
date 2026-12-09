package org.comp2059.pong.fx;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Persists only the chosen background; malformed preferences fall back safely without affecting history. */
final class BackgroundSettings {
    private final Path file;
    BackgroundTheme theme = BackgroundTheme.SLATE;
    String notice = "";

    BackgroundSettings(Path file) {
        this.file = file;
        if (!Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties properties = new Properties(); properties.load(reader);
            theme = BackgroundTheme.valueOf(properties.getProperty("background", "SLATE"));
        } catch (IOException | IllegalArgumentException e) { notice = "Background preference could not be read; using Slate."; }
    }

    void select(BackgroundTheme selection) {
        theme = selection;
        try { save(); notice = "Background saved for the next launch."; }
        catch (IOException e) { notice = "Applied for this session. Settings could not be saved; check pong/data permissions."; }
    }

    private void save() throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "settings-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writer.write("background=" + theme.name() + "\n");
            }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporary); }
    }
}
