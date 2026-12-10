package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.comp2059.pong.ImpactHistory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameSoundsTest {
    @Test void resolvedContactsMapToDistinctCuesAndRepeatedSnapshotsStaySilent() {
        ImpactHistory history = new ImpactHistory();
        List<SoundCue> heard = new ArrayList<>(); GameSounds sounds = new GameSounds(heard::add);
        for (ImpactHistory.Kind kind : ImpactHistory.Kind.values()) history.addContact(20, 30, kind);
        sounds.contacts(history.snapshot()); sounds.contacts(history.snapshot());
        assertEquals(Arrays.asList(SoundCue.PADDLE, SoundCue.WALL, SoundCue.BRICK, SoundCue.SHIELD, SoundCue.CORE), heard);
        history.clear(); history.addContact(30, 40, ImpactHistory.Kind.WALL);
        sounds.contacts(history.snapshot()); assertEquals(6, heard.size());
    }
}
