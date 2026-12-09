package org.comp2059.pong.fx;

import java.util.function.BiConsumer;

/** Captures solo/cooperative encounter options; opening this page never starts a playable game. */
final class BreakoutSetupPage extends MatchSetupPage {
    private final SetupControls.Choice players;
    private final SetupControls.PowerUps items;
    private final BiConsumer<Boolean, Boolean> changed;
    private NameInputs names;

    BreakoutSetupPage(boolean coop, boolean withItems, BiConsumer<Boolean, Boolean> changed,
                      Runnable start, Runnable back) {
        super(new ModeLayout("Game Mode / Breakout", "Breakout / Boss", "Three phases. One encounter."),
                new ModePreview(true, coop), "Encounter preview", back);
        this.changed = changed;
        players = new SetupControls.Choice("Solo", "Cooperative", coop, value -> update());
        items = new SetupControls.PowerUps(withItems, value -> update());
        layout.body.getChildren().add(ModeLayout.section("Players", players));
        controls.addAll(players.controls());
        addPowerUps(items, "Long / short paddle: ×1.5 / ×0.5 for 6 active seconds.\n\n"
                + "Fast / slow shots charge your next hit for up to 6 active seconds; "
                + "an active shot lasts at most 6 active seconds. Fast breaks two shield bricks, then rebounds at normal speed. "
                + "Slow breaks no shield bricks and rebounds at normal speed on contact. Core damage: normal 1, fast 2, slow 1.\n\n"
                + "Shield drops: every three bricks. Core drops: every six active seconds. "
                + "A miss or hazard hit clears effects; pause freezes their timers. "
                + "Active Fast balls are blue; Slow balls are yellow; ordinary balls are white.");
        layout.body.getChildren().add(MenuStyle.label("3 shared lives · 3 phases\nClear a phase: +1 life (max 3).",
                17, MenuStyle.MENU_MUTED, false));
        play.setOnAction(event -> start.run());
        refresh();
    }

    BreakoutSetupPage(boolean coop, boolean withItems, BiConsumer<Boolean, Boolean> changed,
                      Runnable start, Runnable back, NameInputs names) {
        this(coop, withItems, changed, start, back);
        this.names = names;
        preview.setHeight(200); preview.select(true, coop);
        layout.preview.setSpacing(12); layout.preview.getChildren().add(names);
        controls.add(names.first); controls.add(names.second);
        names.configuration(!coop, false);
        play.setOnAction(event -> { if (names.valid()) start.run(); });
    }

    private void update() {
        changed.accept(players.second.isSelected(), items.toggle.isSelected());
        preview.select(true, players.second.isSelected());
        refresh();
    }

    private void refresh() {
        boolean coop = players.second.isSelected();
        if (names != null) names.configuration(!coop, false);
        summary.setText((coop ? "Cooperative" : "Solo") + " · Power-ups "
                + (items.toggle.isSelected() ? "on" : "off"));
        keys.setText(coop ? "Rear: Q / A     Front: ↑ / ↓" : "Q / A  Move");
    }

}
