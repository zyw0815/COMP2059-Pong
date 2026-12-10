package org.comp2059.pong.fx;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;
import javafx.scene.media.AudioClip;

/** A window-owned sound sink, with selection and volume checked at the point of use. */
final class SoundPlayer implements AutoCloseable {
    private final BackgroundSettings settings;
    private final Map<SoundCue, AudioClip> clips = new EnumMap<>(SoundCue.class);
    private final BiConsumer<SoundCue, Double> sink;
    private boolean closed;
    SoundPlayer(BackgroundSettings settings) { this.settings = settings; sink = this::playClip; }
    SoundPlayer(BackgroundSettings settings, BiConsumer<SoundCue, Double> sink) { this.settings = settings; this.sink = sink; }
    void play(SoundCue cue) {
        if (!closed && settings.sound && settings.volume > 0 && settings.cues.contains(cue)) sink.accept(cue, settings.volume);
    }
    private void playClip(SoundCue cue, double volume) {
        try {
            AudioClip clip = clips.get(cue);
            if (clip == null) {
                clip = new AudioClip(SoundPlayer.class.getResource("sounds/" + cue.name().toLowerCase(java.util.Locale.ROOT) + ".wav").toExternalForm());
                clips.put(cue, clip);
            }
            clip.play(volume);
        } catch (RuntimeException e) { settings.notice = "Audio is unavailable on this device."; }
    }
    @Override public void close() { closed = true; for (AudioClip clip : clips.values()) clip.stop(); clips.clear(); }
}
