package org.comp2059.pong.history;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

/** Owns the UTF-8 CSV file; callers serialize access on their owning application thread. */
public final class HistoryStore {
    private final Path file;

    /** Selects a history file without creating or overwriting it.
     * @param file target CSV path
     */
    public HistoryStore(Path file) { this.file = file; }

    /** Saves a previously unseen ID; repeated attempts do not duplicate a row.
     * @param record immutable completed game
     * @return true for a new row, false for an already stored ID
     * @throws IOException when safe persistence is unavailable
     */
    public boolean save(GameRecord record) throws IOException { return false; }

    /** Reads valid records without changing the original file.
     * @return immutable valid records
     * @throws IOException for invalid data or inaccessible storage
     */
    public List<GameRecord> read() throws IOException { return Collections.emptyList(); }
}
