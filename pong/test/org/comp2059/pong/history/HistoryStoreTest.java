package org.comp2059.pong.history;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class HistoryStoreTest {
    @TempDir Path directory;

    @Test
    void quotesUnicodeCommasAndDoubleQuotesWithoutChangingNames() throws IOException {
        GameRecord original = new GameRecord(UUID.randomUUID().toString(), Instant.parse("2026-12-09T12:00:00Z"),
                new MatchIdentity("张, 三", "Lee \"Q\"", MatchIdentity.Mode.LOCAL, "NONE", false),
                new GameRecord.Score(11, 5, 0, 0, true, 10));
        HistoryStore store = new HistoryStore(directory.resolve("history.csv"));
        store.save(original);
        GameRecord reloaded = store.read().get(0);
        assertEquals(original.match.first, reloaded.match.first);
        assertEquals(original.match.second, reloaded.match.second);
        assertEquals(original.id, reloaded.id);
        java.util.List<GameRecord> immutable = store.read();
        assertThrows(UnsupportedOperationException.class, immutable::clear);
    }

    @Test
    void damagedRowsRemainOnDiskAndValidRowsRemainVisible() throws IOException {
        Path file = directory.resolve("history.csv");
        HistoryStore store = new HistoryStore(file);
        store.save(CompletionRecorderTest.sample());
        Files.write(file, Arrays.asList("broken", "\"unclosed", RecordCsv.write(CompletionRecorderTest.sample())
                .replace("2026-12-09T12:00:00Z", "invalid-date")), StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.APPEND);
        byte[] damaged = Files.readAllBytes(file);
        assertEquals(1, store.load().records.size());
        assertFalse(store.load().warning.isEmpty());
        assertThrows(IOException.class, () -> store.save(CompletionRecorderTest.sample()));
        assertArrayEquals(damaged, Files.readAllBytes(file));
    }

    @Test
    void emptyFileCanBeInitializedButForeignHeaderIsNeverOverwritten() throws IOException {
        Path file = directory.resolve("history.csv");
        Files.write(file, new byte[0]);
        HistoryStore store = new HistoryStore(file);
        assertTrue(store.read().isEmpty());
        assertTrue(store.save(CompletionRecorderTest.sample()));
        Files.write(file, Collections.singletonList("unrecognized-format"), StandardCharsets.UTF_8);
        byte[] before = Files.readAllBytes(file);
        assertThrows(IOException.class, () -> store.save(CompletionRecorderTest.sample()));
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test
    void rejectsUnsupportedRulesAndInvalidBooleans() {
        String valid = RecordCsv.write(CompletionRecorderTest.sample());
        String future = valid.replace("classic-11-winby2-v1", "future-rules");
        String invalidBoolean = valid.replace("\"true\"", "\"maybe\"");
        assertThrows(IllegalArgumentException.class, () -> RecordCsv.read(future));
        assertThrows(IllegalArgumentException.class, () -> RecordCsv.read(invalidBoolean));
        assertThrows(IllegalArgumentException.class, () -> new MatchIdentity("bad\nname", "x", MatchIdentity.Mode.LOCAL, "NONE", false));
    }
}
