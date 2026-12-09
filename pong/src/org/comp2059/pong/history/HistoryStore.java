package org.comp2059.pong.history;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Owns a UTF-8 CSV file; locked atomic replacement protects existing rows during a save. */
public final class HistoryStore {
    private final Path file;

    /** Selects a history file without creating or overwriting it.
     * @param file target CSV path
     */
    public HistoryStore(Path file) { this.file = file.toAbsolutePath().normalize(); }

    /** Saves a previously unseen ID; retries and new store instances cannot duplicate its row.
     * @param entry immutable completed game
     * @return true for a new row, false for an already stored ID
     * @throws IOException when storage is inaccessible, corrupt or cannot be replaced atomically
     */
    public synchronized boolean save(GameRecord entry) throws IOException {
        Files.createDirectories(file.getParent());
        Path lockPath = file.resolveSibling(file.getFileName() + ".lock");
        try (FileChannel channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                FileLock lock = channel.lock()) {
            if (!lock.isValid()) throw new IOException("History lock unavailable");
            Load loaded = load();
            for (GameRecord previous : loaded.records) if (previous.id.equals(entry.id)) return false;
            if (!loaded.warning.isEmpty()) throw new IOException("History needs repair; original file preserved");
            List<String> rows = new ArrayList<>();
            rows.add(RecordCsv.HEADER);
            for (GameRecord previous : loaded.records) rows.add(RecordCsv.write(previous));
            rows.add(RecordCsv.write(entry));
            replace(rows);
            return true;
        }
    }

    private void replace(List<String> rows) throws IOException {
        Path temporary = Files.createTempFile(file.getParent(), "history-", ".tmp");
        try {
            byte[] bytes = (String.join("\n", rows) + "\n").getBytes(StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.WRITE)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    if (channel.write(buffer) <= 0) throw new IOException("History write made no progress");
                }
                channel.force(true);
            }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporary); }
    }

    /** Reads valid records without changing the original file.
     * @return immutable valid records; use load to inspect rejected-row warnings
     * @throws IOException for inaccessible storage
     */
    public List<GameRecord> read() throws IOException { return load().records; }

    /** Reads valid rows, reporting corruption instead of silently overwriting it.
     * @return records and a concise warning; malformed rows stay untouched on disk
     * @throws IOException for inaccessible storage
     */
    public Load load() throws IOException {
        if (!Files.exists(file)) return new Load(Collections.emptyList(), "");
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty()) return new Load(Collections.emptyList(), "");
        if (!RecordCsv.HEADER.equals(lines.get(0))) return new Load(Collections.emptyList(), "Unrecognized history header; file preserved.");
        List<GameRecord> records = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int rejected = 0;
        for (int i = 1; i < lines.size(); i++) {
            try {
                GameRecord entry = RecordCsv.read(lines.get(i));
                if (!ids.add(entry.id)) throw new IllegalArgumentException("Duplicate ID");
                records.add(entry);
            } catch (IllegalArgumentException | java.time.DateTimeException e) { rejected++; }
        }
        return new Load(records, rejected == 0 ? "" : rejected + " invalid history row(s); original file preserved.");
    }

    /** Immutable read report, allowing valid history to remain visible alongside a warning. */
    public static final class Load {
        /** Valid, independently captured rows. */ public final List<GameRecord> records;
        /** Empty when the entire file is valid. */ public final String warning;
        private Load(List<GameRecord> records, String warning) {
            this.records = Collections.unmodifiableList(new ArrayList<>(records)); this.warning = warning;
        }
    }
}
