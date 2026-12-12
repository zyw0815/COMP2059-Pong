package org.comp2059.pong.fx;

/** Distinct, independently selectable presentation events. */
enum SoundCue {
    /** Interface button activation. */
    BUTTON("Button click", "M6 3L18 12 12 13 9 19Z M14 14L18 19M16 4V2M19 7L21 6"),
    /** Ball contact with a paddle. */
    PADDLE("Paddle hit", "M5 5H6Q7 5 7 6V18Q7 19 6 19H5Q4 19 4 18V6Q4 5 5 5Z M18 12A3 3 0 1 1 12 12A3 3 0 1 1 18 12 M10 6L12 8M10 18L12 16M20 12H22"),
    /** Ball contact with a court wall. */
    WALL("Wall hit", "M18 3V21M21 4L23 6M21 9L23 11M21 14L23 16M21 19L23 21 M14 12A3 3 0 1 1 8 12A3 3 0 1 1 14 12 M3 9H6M2 14H5"),
    /** Destruction of a shield brick, using a glass-like break sound. */
    BRICK("Brick break", "M3 5H11L9 10 12 13H3ZM14 5H21V13H16L13 10Z M4 18L6 20M12 17V21M19 18L21 20"),
    /** Ball contact with the Boss shield. */
    SHIELD("Shield hit", "M12 3L20 6V11C20 16 16 19 12 21 8 19 4 16 4 11V6Z M13 7L9 12H14L11 17"),
    /** Ball contact with the exposed mechanical core. */
    CORE("Core hit", "M8 3H16L21 8V16L16 21H8L3 16V8Z M16 12A4 4 0 1 1 8 12A4 4 0 1 1 16 12 M12 5V7M12 17V19M5 12H7M17 12H19"),
    /** Collection of a power-up. */
    PICKUP("Power-up", "M12 2L14.5 9.5 22 12 14.5 14.5 12 22 9.5 14.5 2 12 9.5 9.5Z M19 2V6M17 4H21"),
    /** A lost life or missed human ball, subject to game-mode rules. */
    LOST("Ball lost", "M14.5 5A2.5 2.5 0 1 1 9.5 5A2.5 2.5 0 1 1 14.5 5 M12 10V18M8 15L12 19 16 15M3 21H7M17 21H21"),
    /** Natural game victory, subject to game-mode rules. */
    VICTORY("Victory", "M7 3H17V8C17 12 15 14 12 14S7 12 7 8ZM7 5H3V7C3 10 5 11 8 11M17 5H21V7C21 10 19 11 16 11M12 14V20M8 21H16");
    /** English label used in the audio selector and translation lookup. */
    final String title;
    /** SVG path data for the cue's selector icon. */
    final String path;
    SoundCue(String title, String path) { this.title = title; this.path = path; }
}
