package org.comp2059.pong.history;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.comp2059.pong.history.MatchIdentity.Mode;

/** Orders only compatible natural victories; dates break display order but never performance ties. */
public final class Rankings {
    private Rankings() { }

    /** Returns matching ranked victories; local two-player games remain history-only.
     * @param records saved games
     * @param group exact captured configuration group
     * @return best-to-worst results, with deterministic display order
     */
    public static List<GameRecord> select(List<GameRecord> records, String group) {
        List<GameRecord> result = new ArrayList<>();
        for (GameRecord entry : records) {
            if (entry.match.mode != Mode.LOCAL && entry.score.victory && entry.match.group().equals(group)) result.add(entry);
        }
        result.sort(Rankings::compareDisplay);
        return result;
    }

    /** Compares performance only, so equal results can share a rank.
     * @param first first compatible result
     * @param second second compatible result
     * @return negative when first ranks higher, zero for a performance tie
     */
    public static int comparePerformance(GameRecord first, GameRecord second) {
        int a = metric(first);
        int b = metric(second);
        int primary = Integer.compare(b, a);
        return primary == 0 ? Long.compare(first.score.activeNanos, second.score.activeNanos) : primary;
    }

    /** Returns newest history first without modifying its input.
     * @param records completed results
     * @return independent sorted list
     */
    public static List<GameRecord> history(List<GameRecord> records) {
        List<GameRecord> result = new ArrayList<>(records);
        result.sort(Comparator.comparing((GameRecord r) -> r.completedAt).reversed().thenComparing(r -> r.id));
        return result;
    }

    private static int compareDisplay(GameRecord first, GameRecord second) {
        int result = comparePerformance(first, second);
        if (result == 0) result = first.completedAt.compareTo(second.completedAt);
        return result == 0 ? first.id.compareTo(second.id) : result;
    }

    private static int metric(GameRecord entry) {
        return entry.match.mode == Mode.COMPUTER ? entry.score.points - entry.score.opponent : entry.score.lives;
    }
}
