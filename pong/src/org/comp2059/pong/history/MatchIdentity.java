package org.comp2059.pong.history;

import java.util.Objects;

/** Immutable player names and comparable rules captured before a new game starts. */
public final class MatchIdentity {
    /** Supported history categories; local play is deliberately not ranked. */
    public enum Mode {
        /** Two local opponents. */ LOCAL,
        /** Human against the computer. */ COMPUTER,
        /** One Boss challenger. */ SOLO,
        /** A rear/front Boss team. */ COOPERATIVE
    }
    /** First player or rear teammate. */ public final String first;
    /** Second player, front teammate or Computer; empty for a solo challenge. */ public final String second;
    /** Captured game category. */ public final Mode mode;
    /** EASY/HARD for computer games, otherwise NONE. */ public final String difficulty;
    /** Whether power-ups were enabled. */ public final boolean items;

    /** Captures a validated setup.
     * @param first first player's name
     * @param second second name, empty only for solo
     * @param mode category
     * @param difficulty EASY/HARD for COMPUTER, otherwise NONE
     * @param items enabled item setting
     */
    public MatchIdentity(String first, String second, Mode mode, String difficulty, boolean items) {
        this.mode = Objects.requireNonNull(mode, "mode");
        this.first = name(first);
        this.second = mode == Mode.SOLO ? "" : name(second);
        if (!(mode == Mode.COMPUTER ? "EASY".equals(difficulty) || "HARD".equals(difficulty)
                : "NONE".equals(difficulty))) throw new IllegalArgumentException("Invalid difficulty");
        this.difficulty = difficulty;
        this.items = items;
    }

    /** Returns the rules group used to prevent incompatible ranking comparisons.
     * @return category, difficulty and item configuration
     */
    public String group() { return mode + " / " + difficulty + " / items " + (items ? "on" : "off"); }

    private static String name(String value) {
        String text = Objects.requireNonNull(value, "name").trim();
        if (text.isEmpty() || text.codePointCount(0, text.length()) > 24
                || text.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Names need 1–24 characters without control characters");
        }
        return text;
    }
}
