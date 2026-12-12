package org.comp2059.pong.fx;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.control.Labeled;

/** Translates interface copy only; player names and stored data are never dictionary keys. */
final class UiText {
    private static final Map<String, String> CHINESE = load();
    private UiText() { }
    private static Map<String, String> load() {
        Map<String, String> result = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                UiResources.open("zh.tsv"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab > 0) result.put(line.substring(0, tab).replace("\\n", "\n"), line.substring(tab + 1).replace("\\n", "\n"));
            }
        } catch (IOException e) { throw new IllegalStateException("Missing interface copy", e); }
        return result;
    }
    /**
     * Translates interface copy using the node's current window language.
     * @param node node used to locate window preferences, or null
     * @param source English source copy
     * @return the translated copy, with null preserved
     */
    static String text(Node node, String source) { return translate(source, UiRuntime.settings(node).chinese); }
    /**
     * Translates dictionary entries and supported dynamic interface messages.
     * Unmatched copy remains unchanged; callers must keep player names outside this path.
     * @param source English source copy, which may be null
     * @param chinese whether Chinese output is enabled
     * @return translated copy, unchanged English copy when disabled, or null for null input
     */
    static String translate(String source, boolean chinese) {
        if (!chinese || source == null || source.isEmpty()) return source;
        String exact = CHINESE.get(source);
        if (exact != null) return exact;
        String result = source;
        String[][] patterns = {
            {"Next serve in (\\d+)", "下次发球：$1"},
            {"Final score  (.*)", "最终比分  $1"},
            {"Phase (\\d+) / 3  ·  Lives (\\d+)  ·  Score (\\d+)", "阶段 $1 / 3  ·  生命 $2  ·  得分 $3"},
            {"Core  (.*)", "核心  $1"},
            {"(\\d+) result\\(s\\) not saved. Retry before closing Pong.", "$1 份结果未保存，请在关闭 Pong 前重试。"}
        };
        for (String[] pattern : patterns) if (result.matches(pattern[0])) return result.replaceFirst(pattern[0], pattern[1]);
        for (String token : new String[] {"Won", "Lost", "Power-ups on", "Power-ups off", "Classic", "Boss", "Two players", "Cooperative", "Solo", "Computer", "Easy", "Hard", "items off", "items on", "Long paddle", "Short paddle", "Fast shot", "Slow shot", "LONG", "SHORT", "FAST", "SLOW", "charged", "Ball:", " lives", " pts"}) {
            String translated = CHINESE.get(token);
            if (translated == null) {
                switch (token) {
                    case "Power-ups on": translated = "道具开启"; break;
                    case "Power-ups off": translated = "道具关闭"; break;
                    case "LONG": translated = "变长"; break; case "SHORT": translated = "缩短"; break;
                    case "FAST": translated = "加速"; break; case "SLOW": translated = "减速"; break;
                    case "charged": translated = "已充能"; break; case "Ball:": translated = "球："; break;
                    case " lives": translated = " 条生命"; break; default: translated = " 分"; break;
                }
            }
            result = result.replace(token, translated);
        }
        return result;
    }
    /**
     * Excludes a label's text from automatic translation, for names and keycaps.
     * @param label label whose displayed text must remain verbatim
     */
    static void verbatim(Labeled label) { label.getProperties().put("verbatim", true); }
}
