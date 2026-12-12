package org.comp2059.pong.history;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.comp2059.pong.history.MatchIdentity.Mode;

/** Versioned CSV mapping kept outside model and view classes. */
final class RecordCsv {
    /** Fixed fourteen-column schema, including the mode-specific rules-version identifier. */
    static final String HEADER = "id,completedAt,first,second,mode,difficulty,items,points,opponent,phase,lives,victory,activeNanos,rules";
    private RecordCsv() { }

    /**
     * Encodes a completed game using the current versioned CSV schema.
     * @param r immutable game record
     * @return one quoted CSV row without a line terminator
     */
    static String write(GameRecord r) {
        return CsvRows.write(Arrays.asList(r.id, r.completedAt.toString(), r.match.first, r.match.second,
                r.match.mode.name(), r.match.difficulty, Boolean.toString(r.match.items),
                Integer.toString(r.score.points), Integer.toString(r.score.opponent), Integer.toString(r.score.phase),
                Integer.toString(r.score.lives), Boolean.toString(r.score.victory),
                Long.toString(r.score.activeNanos), rules(r.match.mode)));
    }

    /**
     * Decodes and validates a completed-game row and its rules version.
     * @param row one physical CSV row without a line terminator
     * @return an immutable record with validated identity and score fields
     * @throws IllegalArgumentException for malformed CSV, invalid fields or unsupported rules
     * @throws java.time.format.DateTimeParseException if the completion time is not an ISO instant
     */
    static GameRecord read(String row) {
        List<String> f = CsvRows.read(row);
        if (f.size() != 14) throw new IllegalArgumentException("Expected 14 fields");
        Mode mode = Mode.valueOf(f.get(4));
        if (!rules(mode).equals(f.get(13))) throw new IllegalArgumentException("Unsupported rules");
        return new GameRecord(f.get(0), Instant.parse(f.get(1)),
                new MatchIdentity(f.get(2), f.get(3), mode, f.get(5), bool(f.get(6))),
                new GameRecord.Score(Integer.parseInt(f.get(7)), Integer.parseInt(f.get(8)),
                        Integer.parseInt(f.get(9)), Integer.parseInt(f.get(10)), bool(f.get(11)), Long.parseLong(f.get(12))));
    }

    private static String rules(Mode mode) {
        return mode == Mode.LOCAL || mode == Mode.COMPUTER ? "classic-11-winby2-v1" : "boss-three-phase-v1";
    }

    private static boolean bool(String text) {
        if (!"true".equals(text) && !"false".equals(text)) throw new IllegalArgumentException("Invalid boolean");
        return Boolean.parseBoolean(text);
    }
}
