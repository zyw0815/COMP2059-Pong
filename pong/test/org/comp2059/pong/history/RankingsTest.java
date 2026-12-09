package org.comp2059.pong.history;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RankingsTest {
    @Test
    void groupsExcludeLossesLocalAndDifferentDifficultyOrItems() {
        GameRecord easy = classic("EASY", false, true, 6, 20);
        List<GameRecord> all = Arrays.asList(easy, classic("HARD", false, true, 7, 10),
                classic("EASY", true, true, 7, 10), classic("EASY", false, false, 6, 10),
                new GameRecord(UUID.randomUUID().toString(), Instant.EPOCH,
                    new MatchIdentity("A", "B", MatchIdentity.Mode.LOCAL, "NONE", false), easy.score));
        assertEquals(Collections.singletonList(easy), Rankings.select(all, easy.match.group()));
        assertEquals(5, Rankings.history(all).size());
    }

    @Test
    void marginThenTimeOrdersClassicAndEqualPerformanceSharesRank() {
        GameRecord best = classic("EASY", false, true, 1, 30);
        GameRecord same = classic("EASY", false, true, 1, 30);
        GameRecord slower = classic("EASY", false, true, 1, 40);
        GameRecord closer = classic("EASY", false, true, 5, 10);
        List<GameRecord> ordered = Rankings.select(Arrays.asList(closer, slower, best), best.match.group());
        assertEquals(Arrays.asList(best, slower, closer), ordered);
        assertEquals(0, Rankings.comparePerformance(best, same));
    }

    @Test
    void bossUsesCapturedLivesThenTime() {
        GameRecord more = boss(3, 40), faster = boss(2, 10), slower = boss(2, 20);
        assertEquals(Arrays.asList(more, faster, slower), Rankings.select(Arrays.asList(slower, faster, more), more.match.group()));
    }

    private static GameRecord classic(String level, boolean items, boolean win, int opponent, long time) {
        return new GameRecord(UUID.randomUUID().toString(), Instant.EPOCH,
                new MatchIdentity("A", "Computer", MatchIdentity.Mode.COMPUTER, level, items),
                new GameRecord.Score(win ? 11 : 5, win ? opponent : 11, 0, 0, win, time));
    }
    private static GameRecord boss(int lives, long time) {
        return new GameRecord(UUID.randomUUID().toString(), Instant.EPOCH,
                new MatchIdentity("A", "", MatchIdentity.Mode.SOLO, "NONE", false),
                new GameRecord.Score(460, 0, 3, lives, true, time));
    }
}
