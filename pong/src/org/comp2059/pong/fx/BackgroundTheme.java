package org.comp2059.pong.fx;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/** Eight distinct dark backgrounds preserve fixed, readable actor and effect colours. */
enum BackgroundTheme {
    SLATE("Slate", "#151a21", "#1c2530"),
    MIDNIGHT("Midnight", "#111b30", "#182a43"),
    FOREST("Forest", "#142720", "#1c3329"),
    PLUM("Plum", "#291c30", "#352640"),
    OCEAN("Ocean", "#102b32", "#193b42"),
    BURGUNDY("Burgundy", "#301c24", "#412834"),
    COCOA("Cocoa", "#2c231d", "#3c3026"),
    GRAPHITE("Graphite", "#222427", "#303337");

    final String title;
    final String page;
    final String court;
    BackgroundTheme(String title, String page, String court) { this.title = title; this.page = page; this.court = court; }

    void apply(Scene scene) {
        scene.getProperties().put(BackgroundTheme.class, this);
        scene.setFill(Color.web(page));
        if (scene.getRoot() instanceof Region) {
            Region root = (Region) scene.getRoot(); MenuStyle.pageRoot(root);
            root.setStyle(root.getStyle().replace(MenuStyle.MENU_BACKGROUND, page));
        }
    }

    static Color courtColour(Canvas canvas) {
        return Color.web(current(canvas.getScene()).court);
    }

    static BackgroundTheme current(Scene scene) {
        if (scene == null) return SLATE;
        Object theme = scene.getProperties().get(BackgroundTheme.class);
        return theme instanceof BackgroundTheme ? (BackgroundTheme) theme : SLATE;
    }
}
