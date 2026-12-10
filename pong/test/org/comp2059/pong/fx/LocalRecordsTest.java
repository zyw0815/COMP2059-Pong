package org.comp2059.pong.fx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.comp2059.pong.breakout.BreakoutResult;
import org.comp2059.pong.breakout.BreakoutSession;
import org.comp2059.pong.history.HistoryStore;
import org.comp2059.pong.history.MatchIdentity;
import static org.junit.jupiter.api.Assertions.*;

class LocalRecordsTest {
    @TempDir Path directory;

    @Test
    void repeatedBossTerminalUpdatesWriteOneCompletion() throws IOException {
        HistoryStore store = new HistoryStore(directory.resolve("history.csv"));
        LocalRecords records = new LocalRecords(store);
        LocalRecords.Capture capture = records.begin(identity());
        capture.boss(null);
        assertTrue(store.read().isEmpty());
        BreakoutResult result = naturalLoss();
        for (int i = 0; i < 5; i++) capture.boss(result);
        records.retry();
        assertEquals(1, store.read().size());
        assertEquals(0, store.read().get(0).score.lives);
        assertFalse(store.read().get(0).score.victory);
        assertTrue(records.pendingMessage().isEmpty());
    }

    @Test
    void failedCompletionSurvivesPageReplacementAndRetainsDate() throws IOException {
        Path blocker = directory.resolve("data"); Files.write(blocker, new byte[] {1});
        HistoryStore store = new HistoryStore(blocker.resolve("history.csv"));
        LocalRecords records = new LocalRecords(store);
        LocalRecords.Capture retiredPage = records.begin(identity());
        retiredPage.boss(naturalLoss());
        assertFalse(records.pendingMessage().isEmpty());
        LocalRecords.Capture newPage = records.begin(identity());
        newPage.boss(null);
        Files.delete(blocker);
        records.retry(); records.retry();
        assertEquals(1, store.read().size());
        assertTrue(records.pendingMessage().isEmpty());
        assertEquals("Result saved.", retiredPage.notice());
    }

    private static MatchIdentity identity() {
        return new MatchIdentity("A", "", MatchIdentity.Mode.SOLO, "NONE", true);
    }
    private static BreakoutResult naturalLoss() {
        try (BreakoutSession game = new BreakoutSession(false, true)) {
            for (int i = 0; i < 10000 && game.snapshot().result == null; i++) game.advance(50_000_000L, 0, 0);
            BreakoutResult result = game.snapshot().result;
            assertNotNull(result); assertFalse(result.victory);
            return result;
        }
    }
}
