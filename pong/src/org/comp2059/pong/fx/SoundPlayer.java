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
    /**
     * Creates a window-owned player that lazily loads packaged audio clips.
     * @param settings live sound selections and master volume
     */
    SoundPlayer(BackgroundSettings settings) { this.settings = settings; sink = this::playClip; }
    /**
     * Creates a player with an injectable output sink for audio-boundary checks.
     * @param settings live sound selections and master volume
     * @param sink receives the cue and current gain instead of playing a clip
     */
    SoundPlayer(BackgroundSettings settings, BiConsumer<SoundCue, Double> sink) { this.settings = settings; this.sink = sink; }
    /**
     * Requests audio only while open and enabled by the current preferences.
     * @param cue sound event to play
     */
    void play(SoundCue cue) {
        if (!closed && settings.sound && settings.volume > 0 && settings.cues.contains(cue)) sink.accept(cue, settings.volume);
    }
    private void playClip(SoundCue cue, double volume) {
        try {
            AudioClip clip = clips.get(cue);
            if (clip == null) {
                clip = new AudioClip(UiResources.url("sounds/" + cue.name().toLowerCase(java.util.Locale.ROOT) + ".wav").toExternalForm());
                clips.put(cue, clip);
            }
            clip.play(volume);
        } catch (RuntimeException e) { settings.notice = "Audio is unavailable on this device."; }
    }
    @Override public void close() { closed = true; for (AudioClip clip : clips.values()) { clip.stop(); }
        clips.clear(); }
}
