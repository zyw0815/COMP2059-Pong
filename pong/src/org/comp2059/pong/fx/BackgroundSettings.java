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
    /** Coordinated page, control and court palette; Slate by default. */
    BackgroundTheme theme = BackgroundTheme.SLATE;
    /** Whether interface text is Chinese rather than the default English. */
    boolean chinese;
    /** Whether the window should use fullscreen presentation. */
    boolean fullscreen;
    /** Whether optional interface motion should be reduced. */
    boolean reducedMotion;
    /** Master enable switch for interface and gameplay sounds. */
    boolean sound = true;
    /** Master audio gain from 0 (silent) to 1 (full volume). */
    double volume = .6;
    /** Individually enabled sound events, subject to the master switch. */
    final EnumSet<SoundCue> cues = EnumSet.allOf(SoundCue.class);
    /** Movement bindings in player-one up/down, player-two up/down order. */
    final KeyCode[] keys = {KeyCode.Q, KeyCode.A, KeyCode.UP, KeyCode.DOWN};
    /** User-facing storage warning, or an empty string after a successful save. */
    String notice = "";

    /**
     * Loads stored preferences over the defaults when a settings file exists.
     * Read failures are reported through notice so the game can still open.
     * @param file preferences path, or null for in-memory defaults
     */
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

    /**
     * Selects the coordinated palette and persists the current settings.
     * @param selection palette chosen in the Background category
     */
    void select(BackgroundTheme selection) { theme = selection; save(); }

    /**
     * Reassigns a movement key if it is permitted and not used by another movement.
     * @param index binding index: player-one up/down, then player-two up/down
     * @param code proposed key code
     * @return true when assigned and a save was attempted; false for a reserved or duplicate key
     * @throws ArrayIndexOutOfBoundsException if an accepted key is supplied with an invalid index
     */
    boolean remap(int index, KeyCode code) {
        if (reserved(code)) return false;
        for (int i = 0; i < keys.length; i++) if (i != index && keys[i] == code) return false;
        keys[index] = code; save(); return true;
    }

    /**
     * Formats a binding for a keycap without translating its identity.
     * @param index binding index from 0 to 3
     * @return an arrow glyph or the key's display name
     * @throws ArrayIndexOutOfBoundsException if index is outside 0..3
     */
    String keyName(int index) {
        switch (keys[index]) {
            case UP: return "↑";
            case DOWN: return "↓";
            case LEFT: return "←";
            case RIGHT: return "→";
            default: return keys[index].getName();
        }
    }

    /**
     * Checks whether a key is unavailable for movement remapping.
     * @param code proposed code, which may be null
     * @return false only for letters, digits, arrows or Space
     */
    static boolean reserved(KeyCode code) {
        return code == null || !(code.isLetterKey() || code.isDigitKey() || code.isArrowKey() || code == KeyCode.SPACE);
    }

    /**
     * Restores one category's defaults and persists the settings.
     * @param category Background, Display, Controls or Audio
     * @throws IllegalArgumentException if the category is unknown
     */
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

    /**
     * Writes preferences through a temporary file and atomic replacement.
     * In-memory settings skip storage; failures leave a user-facing notice rather
     * than interrupting play.
     */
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
