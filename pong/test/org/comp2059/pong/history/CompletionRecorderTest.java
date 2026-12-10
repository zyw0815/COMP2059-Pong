package org.comp2059.pong.history;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CompletionRecorderTest {
    @TempDir Path directory;

    @Test
    void repeatedCallbacksNavigationAndReloadSaveOneRow() throws IOException {
        HistoryStore store = new HistoryStore(directory.resolve("history.csv"));
        CompletionRecorder recorder = new CompletionRecorder(store);
        AtomicInteger captures = new AtomicInteger();
        GameRecord sample = sample();
        for (int i = 0; i < 5; i++) recorder.complete(true, () -> { captures.incrementAndGet(); return sample; });
        recorder.retry();
        assertEquals(1, captures.get());
        assertEquals(1, store.read().size());
        assertFalse(new HistoryStore(directory.resolve("history.csv")).save(sample));
        assertEquals(1, store.read().size());
    }

    @Test
    void incompleteAndAbandonedGamesNeverCapture() throws IOException {
        HistoryStore store = new HistoryStore(directory.resolve("history.csv"));
        CompletionRecorder recorder = new CompletionRecorder(store);
        recorder.complete(false, () -> { fail("Incomplete game captured"); return sample(); });
        recorder.retry();
        assertTrue(store.read().isEmpty());
        assertFalse(Files.exists(directory.resolve("history.csv")));
    }

    @Test
    void retryAfterFailureRetainsFirstIdentityAndCompletionDate() throws IOException {
        Path blocker = directory.resolve("data");
        Files.write(blocker, new byte[] {1});
        HistoryStore store = new HistoryStore(blocker.resolve("history.csv"));
        CompletionRecorder recorder = new CompletionRecorder(store);
        GameRecord original = sample();
        AtomicInteger captures = new AtomicInteger();
        assertThrows(IOException.class, () -> recorder.complete(true, () -> { captures.incrementAndGet(); return original; }));
        Files.delete(blocker);
        recorder.complete(true, () -> { fail("Duplicate callback replaced failed result"); return sample(); });
        recorder.retry();
        assertEquals(1, captures.get());
        assertEquals(original.id, store.read().get(0).id);
        assertEquals(original.completedAt, store.read().get(0).completedAt);
    }

    @Test
    void twoGamesWithIdenticalPerformanceStillSaveTwoRows() throws IOException {
        HistoryStore store = new HistoryStore(directory.resolve("history.csv"));
        new CompletionRecorder(store).complete(true, CompletionRecorderTest::sample);
        new CompletionRecorder(store).complete(true, CompletionRecorderTest::sample);
        assertEquals(2, store.read().size());
    }

    static GameRecord sample() {
        return new GameRecord(UUID.randomUUID().toString(), Instant.parse("2026-12-09T12:00:00Z"),
                new MatchIdentity("Player 1", "Computer", MatchIdentity.Mode.COMPUTER, "EASY", true),
                new GameRecord.Score(11, 5, 0, 0, true, 12_000_000_000L));
    }
}
