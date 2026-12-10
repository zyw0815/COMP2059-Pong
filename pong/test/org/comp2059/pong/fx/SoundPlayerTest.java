package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioSystem;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SoundPlayerTest {
    @Test void masterVolumeAndIndividualSelectionGateTheSameSink() {
        BackgroundSettings settings = new BackgroundSettings(null);
        List<SoundCue> heard = new ArrayList<>(); List<Double> gains = new ArrayList<>();
        SoundPlayer player = new SoundPlayer(settings, (cue, gain) -> { heard.add(cue); gains.add(gain); });
        player.play(SoundCue.BUTTON); settings.sound = false; player.play(SoundCue.PADDLE);
        settings.sound = true; settings.volume = 0; player.play(SoundCue.CORE);
        settings.volume = .9; settings.cues.remove(SoundCue.BUTTON); player.play(SoundCue.BUTTON);
        player.play(SoundCue.WALL);
        assertEquals(java.util.Arrays.asList(SoundCue.BUTTON, SoundCue.WALL), heard);
        assertEquals(java.util.Arrays.asList(.6, .9), gains);
        player.close(); player.close(); player.play(SoundCue.VICTORY); assertEquals(2, heard.size());
    }
    @Test void allOriginalEffectsAreDistinctValidShortPcmAssets() throws Exception {
        java.util.Set<Integer> fingerprints = new java.util.HashSet<>();
        for (SoundCue cue : SoundCue.values()) {
            String file = "sounds/" + cue.name().toLowerCase(java.util.Locale.ROOT) + ".wav";
            try (javax.sound.sampled.AudioInputStream stream = AudioSystem.getAudioInputStream(UiResources.url(file))) {
                assertEquals(22050, stream.getFormat().getSampleRate());
                assertTrue(stream.getFrameLength() > 1000); assertTrue(stream.getFrameLength() < 22050);
            }
            try (java.io.InputStream stream = UiResources.open(file)) {
                int hash = 1; int value; while ((value = stream.read()) != -1) hash = hash * 31 + value;
                fingerprints.add(hash);
            }
        }
        assertEquals(SoundCue.values().length, fingerprints.size());
    }
}
