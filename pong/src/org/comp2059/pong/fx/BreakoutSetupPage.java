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
        super(new ModeLayout("Breakout", "Configure this match."),
                new ModePreview(true, coop), back);
        this.changed = changed;
        players = new SetupControls.Choice("Solo", "Cooperative", coop, value -> update());
        items = new SetupControls.PowerUps(withItems, value -> update());
        layout.body.getChildren().add(ModeLayout.section("Players", players));
        controls.addAll(players.controls());
        addPowerUps(items);
        play.setOnAction(event -> start.run());
        refresh();
    }

    BreakoutSetupPage(boolean coop, boolean withItems, BiConsumer<Boolean, Boolean> changed,
                      Runnable start, Runnable back, NameInputs names) {
        this(coop, withItems, changed, start, back);
        this.names = names;
        addNames(names); preview.select(true, coop);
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
    }

}
