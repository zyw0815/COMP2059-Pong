package org.comp2059.pong.fx;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumSet;
import java.util.Properties;
import javafx.scene.input.KeyCode;

/** Window-owned preferences; unavailable storage never prevents playing. */
final class BackgroundSettings {
    private final Path file;
    BackgroundTheme theme = BackgroundTheme.SLATE;
    boolean chinese;
    boolean fullscreen;
    boolean reducedMotion;
    boolean sound = true;
    double volume = .6;
    final EnumSet<SoundCue> cues = EnumSet.allOf(SoundCue.class);
    final KeyCode[] keys = {KeyCode.Q, KeyCode.A, KeyCode.UP, KeyCode.DOWN};
    String notice = "";

    BackgroundSettings(Path file) {
        this.file = file;
        if (file == null || !Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties p = new Properties(); p.load(reader);
            load(p);
        } catch (IOException | IllegalArgumentException e) { notice = "Settings could not be read; defaults were restored."; }
    }

    private void load(Properties p) {
        loadTheme(p);
        chinese = "zh".equals(p.getProperty("language"));
        fullscreen = Boolean.parseBoolean(p.getProperty("fullscreen"));
        reducedMotion = Boolean.parseBoolean(p.getProperty("reducedMotion"));
        sound = Boolean.parseBoolean(p.getProperty("sound", "true"));
        loadVolume(p);
        for (SoundCue cue : SoundCue.values()) {
            if ("false".equals(p.getProperty("sound." + cue.name()))) cues.remove(cue);
        }
        loadBindings(p);
    }

    private void loadTheme(Properties p) {
        try { theme = BackgroundTheme.valueOf(p.getProperty("background", "SLATE")); }
        catch (IllegalArgumentException e) { notice = "Background preference could not be read; using Slate."; }
    }

    private void loadVolume(Properties p) {
        try {
            double v = Double.parseDouble(p.getProperty("volume", ".6"));
            if (Double.isFinite(v)) volume = Math.max(0, Math.min(1, v));
        } catch (NumberFormatException e) { notice = "Some settings could not be read; defaults were restored."; }
    }

    private void loadBindings(Properties p) {
        KeyCode[] loaded = keys.clone();
        EnumSet<KeyCode> distinct = EnumSet.noneOf(KeyCode.class);
        try {
            for (int i = 0; i < loaded.length; i++) {
                loaded[i] = KeyCode.valueOf(p.getProperty("key." + i, keys[i].name()));
                if (reserved(loaded[i]) || !distinct.add(loaded[i])) return;
            }
            System.arraycopy(loaded, 0, keys, 0, keys.length);
        } catch (IllegalArgumentException e) { notice = "Some settings could not be read; defaults were restored."; }
    }

    void select(BackgroundTheme selection) { theme = selection; save(); }

    boolean remap(int index, KeyCode code) {
        if (reserved(code)) return false;
        for (int i = 0; i < keys.length; i++) if (i != index && keys[i] == code) return false;
        keys[index] = code; save(); return true;
    }

    String keyName(int index) {
        switch (keys[index]) {
            case UP: return "↑";
            case DOWN: return "↓";
            case LEFT: return "←";
            case RIGHT: return "→";
            default: return keys[index].getName();
        }
    }

    static boolean reserved(KeyCode code) {
        return code == null || !(code.isLetterKey() || code.isDigitKey() || code.isArrowKey() || code == KeyCode.SPACE);
    }

    void defaults(String category) {
        switch (category) {
            case "Background": theme = BackgroundTheme.SLATE; break;
            case "Display": chinese = false; fullscreen = false; reducedMotion = false; break;
            case "Controls":
                KeyCode[] original = {KeyCode.Q, KeyCode.A, KeyCode.UP, KeyCode.DOWN};
                System.arraycopy(original, 0, keys, 0, keys.length); break;
            case "Audio": sound = true; volume = .6; cues.addAll(EnumSet.allOf(SoundCue.class)); break;
            default: throw new IllegalArgumentException("Unknown settings category");
        }
        save();
    }

    void save() {
        if (file == null) return;
        Path temporary = null;
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "settings-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writer.write("background=" + theme.name() + "\nlanguage=" + (chinese ? "zh" : "en")
                        + "\nfullscreen=" + fullscreen + "\nreducedMotion=" + reducedMotion
                        + "\nsound=" + sound + "\nvolume=" + volume + "\n");
                for (int i = 0; i < keys.length; i++) writer.write("key." + i + "=" + keys[i].name() + "\n");
                for (SoundCue cue : SoundCue.values()) writer.write("sound." + cue.name() + "=" + cues.contains(cue) + "\n");
            }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            notice = "";
        } catch (IOException e) { notice = "Settings could not be saved. Changes last for this session."; }
        finally {
            if (temporary != null) try { Files.deleteIfExists(temporary); }
            catch (IOException e) { notice = "Settings could not be saved. Changes last for this session."; }
        }
    }
}
