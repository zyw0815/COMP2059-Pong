package org.comp2059.pong.fx;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BackgroundContrastTest {
    @Test void normalTextAndSemanticActorsStayReadableOnAllEightBackgrounds() {
        for (BackgroundTheme theme : BackgroundTheme.values()) {
            assertTrue(contrast(theme.page, MenuStyle.MENU_TEXT) >= 4.5, theme.title + " body text");
            assertTrue(contrast(theme.page, MenuStyle.MENU_MUTED) >= 4.5, theme.title + " secondary text");
            assertTrue(contrast(theme.surface, MenuStyle.MENU_TEXT) >= 4.5, theme.title + " control text");
            assertTrue(contrast(theme.surface, MenuStyle.MENU_MUTED) >= 4.5, theme.title + " control secondary text");
            assertTrue(contrast(theme.accent, theme.page) >= 4.5, theme.title + " selected label");
            assertTrue(contrast(theme.edge, theme.court) >= 3, theme.title + " court boundary");
            for (String actor : new String[] {MenuStyle.MENU_TEXT, MenuStyle.MENU_MINT,
                    MenuStyle.MENU_APRICOT, "#83b7ff", "#f5e66d"}) {
                assertTrue(contrast(theme.court, actor) >= 3, theme.title + " ball/paddle/effect " + actor);
            }
        }
    }
    private static double contrast(String first, String second) {
        double a = luminance(Color.web(first));
        double b = luminance(Color.web(second));
        return (Math.max(a, b) + .05) / (Math.min(a, b) + .05);
    }
    private static double luminance(Color c) {
        return linear(c.getRed()) * .2126 + linear(c.getGreen()) * .7152 + linear(c.getBlue()) * .0722;
    }
    private static double linear(double c) { return c <= .04045 ? c / 12.92 : Math.pow((c + .055) / 1.055, 2.4); }
}
