package org.comp2059.pong.fx;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.comp2059.pong.ImpactHistory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameSoundsTest {
    @Test void resolvedContactsMapToDistinctCuesAndRepeatedSnapshotsStaySilent() {
        ImpactHistory history = new ImpactHistory();
        List<SoundCue> heard = new ArrayList<>(); GameSounds sounds = new GameSounds(heard::add);
        for (ImpactHistory.Kind kind : ImpactHistory.Kind.values()) history.addContact(20, 30, kind);
        sounds.contacts(history.snapshot()); sounds.contacts(history.snapshot());
        assertEquals(Arrays.asList(SoundCue.PADDLE, SoundCue.WALL, SoundCue.BRICK, SoundCue.SHIELD, SoundCue.CORE), heard);
        history.clear(); history.addContact(30, 40, ImpactHistory.Kind.WALL);
        sounds.contacts(history.snapshot()); assertEquals(6, heard.size());
    }
    @Test void computerLossCuePlaysOnlyWhenTheHumanMisses() throws Exception {
        org.comp2059.pong.GameSession game = new org.comp2059.pong.GameSession(new org.comp2059.pong.PongOptions(
                org.comp2059.pong.PongOptions.Mode.COMPUTER, org.comp2059.pong.PongOptions.Difficulty.EASY, false));
        game.reset(790, 419);
        List<SoundCue> heard = new ArrayList<>(); GameSounds sounds = new GameSounds(heard::add);
        sounds.classic(game.snapshot()); award(game, true); sounds.classic(game.snapshot());
        assertTrue(heard.isEmpty(), "computer missing does not sound like the human lost a ball");
        award(game, false); sounds.classic(game.snapshot()); sounds.classic(game.snapshot());
        assertEquals(java.util.Collections.singletonList(SoundCue.LOST), heard);
    }
    @Test void localMatchLossCueStillCoversEitherPaddle() throws Exception {
        org.comp2059.pong.GameSession game = new org.comp2059.pong.GameSession(); game.reset(790, 419);
        List<SoundCue> heard = new ArrayList<>(); GameSounds sounds = new GameSounds(heard::add);
        award(game, true); sounds.classic(game.snapshot()); award(game, false); sounds.classic(game.snapshot());
        assertEquals(Arrays.asList(SoundCue.LOST, SoundCue.LOST), heard);
    }
    @Test void actualPickupCollectionsSoundOnceEvenWhenTheSameTypeIsCollectedAgain() throws Exception {
        org.comp2059.pong.GameSession game = new org.comp2059.pong.GameSession(new org.comp2059.pong.PongOptions(
                org.comp2059.pong.PongOptions.Mode.LOCAL, org.comp2059.pong.PongOptions.Difficulty.EASY, true));
        game.reset(790, 419); game.start();
        List<SoundCue> heard = new ArrayList<>(); GameSounds sounds = new GameSounds(heard::add);
        java.lang.reflect.Field items = org.comp2059.pong.GameSession.class.getDeclaredField("items");
        items.setAccessible(true); Object field = items.get(game);
        for (int catchNumber = 1; catchNumber <= 2; catchNumber++) {
            set(field, "type", org.comp2059.pong.PowerUpEffects.Type.FAST);
            set(field, "x", 12.0); set(field, "y", 209.0); set(field, "side", 0);
            game.advanceTick(); assertEquals(catchNumber, game.snapshot().getPickupSequence());
            sounds.classic(game.snapshot()); sounds.classic(game.snapshot());
            assertEquals(catchNumber, java.util.Collections.frequency(heard, SoundCue.PICKUP));
            award(game, true); sounds.classic(game.snapshot());
            assertEquals(catchNumber, game.snapshot().getPickupSequence(), "a point preserves event identity");
        }
        game.reset(790, 419); assertEquals(0, game.snapshot().getPickupSequence());
    }
    @Test void bossPickupSequenceIsConsumedOncePerCollection() throws Exception {
        try (org.comp2059.pong.breakout.BreakoutSession game = new org.comp2059.pong.breakout.BreakoutSession(false, true)) {
            List<SoundCue> heard = new ArrayList<>(); GameSounds sounds = new GameSounds(heard::add);
            set(game, "pickupSequence", 1L); sounds.boss(game.snapshot()); sounds.boss(game.snapshot());
            assertEquals(java.util.Collections.singletonList(SoundCue.PICKUP), heard);
            set(game, "pickupSequence", 2L); sounds.boss(game.snapshot());
            assertEquals(Arrays.asList(SoundCue.PICKUP, SoundCue.PICKUP), heard);
        }
    }
    private static void set(Object owner, String name, Object value) throws Exception {
        java.lang.reflect.Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); field.set(owner, value);
    }
    private static void award(org.comp2059.pong.GameSession game, boolean left) throws Exception {
        java.lang.reflect.Method method = org.comp2059.pong.GameSession.class.getDeclaredMethod("awardPoint", boolean.class);
        method.setAccessible(true); method.invoke(game, left);
    }
}
