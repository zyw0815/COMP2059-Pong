package org.comp2059.pong.fx;

/** Distinct, independently selectable presentation events. */
enum SoundCue {
    BUTTON("Button click", "M3 2 L12 10 L8 10 L10 15 L7 16 L5 11 L2 14 Z"),
    PADDLE("Paddle hit", "M2 2 L5 2 L5 16 L2 16 Z M10 6 L13 6 L13 9 L10 9 Z M15 5 L18 4 M15 10 L18 11"),
    WALL("Wall hit", "M15 1 L15 17 M18 1 L18 17 M6 7 L10 7 L10 11 L6 11 Z M2 3 L5 5 M2 15 L5 13"),
    BRICK("Brick break", "M1 3 L8 3 L8 8 L1 8 Z M11 3 L18 3 L18 8 L11 8 Z M3 11 L8 10 L10 15 L5 17 Z M13 11 L18 11 L18 16 L13 16 Z"),
    SHIELD("Shield hit", "M9 1 L17 4 L16 11 L9 18 L2 11 L1 4 Z M10 4 L6 9 L11 9 L8 14"),
    CORE("Core hit", "M9 1 L16 5 L17 13 L9 18 L2 13 L1 5 Z M9 5 L13 9 L9 14 L5 9 Z"),
    LOST("Ball lost", "M9 1 L9 12 M5 8 L9 12 L13 8 M2 14 L2 17 L16 17 L16 14"),
    VICTORY("Victory", "M5 1 L14 1 L13 9 L9 12 L6 9 Z M4 3 L1 3 L2 8 L6 9 M15 3 L18 3 L17 8 L13 9 M9 12 L9 17 M5 17 L13 17");
    final String title;
    final String path;
    SoundCue(String title, String path) { this.title = title; this.path = path; }
}
