package org.comp2059.pong.fx;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;

/** Paired page, control and court colours; actor colours retain their meaning. */
enum BackgroundTheme {
    /** Default blue-grey palette with a pale cyan accent. */
    SLATE("Slate", "#18232B", "#26363F", "#192A33", "#BAD6DD", "#5A7681"),
    /** Deep indigo palette with a cool lavender accent. */
    MIDNIGHT("Midnight", "#1C2240", "#2A3253", "#17213B", "#B9C8FF", "#5A6D8F"),
    /** Dark green palette with a pale leaf-green accent. */
    FOREST("Forest", "#19352E", "#244139", "#122C24", "#B9DAB9", "#567967"),
    /** Muted purple palette with a light mauve accent. */
    PLUM("Plum", "#36283B", "#47334C", "#2D1D32", "#E1BEDF", "#806484"),
    /** Deep teal palette with a light turquoise accent. */
    OCEAN("Ocean", "#13363D", "#20444B", "#102A33", "#A2DEDB", "#537A83"),
    /** Dark wine palette with a warm rose accent. */
    BURGUNDY("Burgundy", "#3D252F", "#50333D", "#2D1923", "#F0C1BB", "#8C6370"),
    /** Warm brown palette with a light tan accent. */
    COCOA("Cocoa", "#392E26", "#493A30", "#29211C", "#EBCDA4", "#826E60"),
    /** Neutral charcoal palette with a light grey accent. */
    GRAPHITE("Graphite", "#2B2C2E", "#37393B", "#202224", "#D5D8D9", "#6C7377");
    /** English palette name used by the selector and translation lookup. */
    final String title;
    /** Hexadecimal colour of the outer page background. */
    final String page;
    /** Hexadecimal colour of raised controls and preview surfaces. */
    final String surface;
    /** Hexadecimal colour of the playing court. */
    final String court;
    /** Hexadecimal accent colour for highlights and derived theme colours. */
    final String accent;
    /** Hexadecimal edge colour for theme-aware borders. */
    final String edge;
    BackgroundTheme(String title, String page, String surface, String court, String accent, String edge) {
        this.title = title; this.page = page; this.surface = surface; this.court = court;
        this.accent = accent; this.edge = edge;
    }
    /**
     * Installs this palette's looked-up colours on the scene and updates theme labels.
     * @param scene window scene whose root receives the theme variables
     */
    void apply(Scene scene) {
        scene.getProperties().put(BackgroundTheme.class, this);
        scene.setFill(Color.web(page));
        scene.getRoot().setStyle("-page: " + page + "; -surface: " + surface + "; -court: " + court
                + "; -accent: " + accent + "; -edge: " + edge + "; -ink: #F4F3EF; -muted: "
                + colour(Color.web("#F4F3EF").interpolate(Color.web(accent), .42)) + "; -line: "
                + colour(Color.web(page).interpolate(Color.web(accent), .28)) + "; -hover: " + colour(Color.web(surface).interpolate(Color.web(accent), .22)) + "; -fx-base: " + surface
                + "; -fx-background: " + page + "; -fx-background-color: " + page + ";");
        for (javafx.scene.Node node : scene.getRoot().lookupAll(".theme-name")) {
            if (node instanceof javafx.scene.control.Label) ((javafx.scene.control.Label) node).setText(title);
        }
    }
    private static String colour(Color value) {
        return String.format(java.util.Locale.ROOT, "#%02x%02x%02x", Math.round(value.getRed() * 255),
                Math.round(value.getGreen() * 255), Math.round(value.getBlue() * 255));
    }
    /**
     * Resolves a canvas's court background from its scene palette.
     * @param canvas court canvas; it may not yet be attached to a scene
     * @return the selected court colour, or Slate's court colour before attachment
     */
    static Color courtColour(Canvas canvas) { return Color.web(current(canvas.getScene()).court); }
    /**
     * Reads the palette installed on a scene.
     * @param scene scene to inspect, or null before attachment
     * @return its installed palette, falling back to Slate
     */
    static BackgroundTheme current(Scene scene) {
        if (scene == null) return SLATE;
        Object theme = scene.getProperties().get(BackgroundTheme.class);
        return theme instanceof BackgroundTheme ? (BackgroundTheme) theme : SLATE;
    }
}
