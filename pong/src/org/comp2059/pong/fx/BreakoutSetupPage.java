package org.comp2059.pong.fx;

import java.util.function.BiConsumer;

/** Captures solo/cooperative encounter options; opening this page never starts a playable game. */
final class BreakoutSetupPage extends MatchSetupPage {
    private final SetupControls.Choice players;
    private final SetupControls.PowerUps items;
    private final BiConsumer<Boolean, Boolean> changed;
    private NameInputs names;

    /**
     * Creates encounter choices without starting a playable session.
     * @param coop whether Cooperative starts selected instead of Solo
     * @param withItems whether power-ups start enabled
     * @param changed receives the cooperative and power-up choices after an edit
     * @param start action invoked by Play
     * @param back action invoked by Back or Escape
     */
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

    /**
     * Creates encounter choices with name validation before Play.
     * @param coop whether Cooperative starts selected instead of Solo
     * @param withItems whether power-ups start enabled
     * @param changed receives the cooperative and power-up choices after an edit
     * @param start action invoked after valid names are confirmed
     * @param back action invoked by Back or Escape
     * @param names participant fields to add below the preview
     */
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
