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
    /** Selected palette; Slate by default. */
    BackgroundTheme theme = BackgroundTheme.SLATE;
    /** Whether the interface uses Chinese instead of English. */
    boolean chinese;
    /** Whether fullscreen is enabled. */
    boolean fullscreen;
    /** Whether optional interface motion is reduced. */
    boolean reducedMotion;
    /** Master sound switch. */
    boolean sound = true;
    /** Master audio gain from 0 (silent) to 1 (full volume). */
    double volume = .6;
    /** Sound events enabled under the master switch. */
    final EnumSet<SoundCue> cues = EnumSet.allOf(SoundCue.class);
    /** Keys for player-one up/down, followed by player-two up/down. */
    final KeyCode[] keys = {KeyCode.Q, KeyCode.A, KeyCode.UP, KeyCode.DOWN};
    /** User-facing storage warning, or an empty string after a successful save. */
    String notice = "";

    /**
     * Loads preferences from a file when it exists.
     * Read failures set a notice and allow the game to open.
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
     * Changes the palette and saves settings.
     * @param selection palette chosen in the Background category
     */
    void select(BackgroundTheme selection) { theme = selection; save(); }

    /**
     * Assigns a movement key if it is allowed and not assigned to another control.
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
     * Formats a movement binding for display on a keycap.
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
     * Checks whether a key is excluded from movement remapping.
     * @param code proposed code, which may be null
     * @return false only for letters, digits, arrows or Space
     */
    static boolean reserved(KeyCode code) {
        return code == null || !(code.isLetterKey() || code.isDigitKey() || code.isArrowKey() || code == KeyCode.SPACE);
    }

    /**
     * Restores and saves defaults for one settings category.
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
     * Saves through a temporary file and atomic replacement.
     * A null file path skips saving. Write failures set a notice for the user.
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
