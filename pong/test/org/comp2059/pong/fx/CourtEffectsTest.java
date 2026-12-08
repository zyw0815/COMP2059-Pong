package org.comp2059.pong.fx;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.comp2059.pong.ImpactHistory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TC-018.32 Bounded, pause-aware visual feedback")
class CourtEffectsTest {
    @Test
    void repeatedRendersDoNotReplayContactsAndFrozenTimeDoesNotExpireRipples() throws Exception {
        CourtEffects effects = new CourtEffects();
        ImpactHistory contacts = new ImpactHistory();
        contacts.addContact(30, 40);
        effects.update(36, 40, contacts.snapshot(), 0, true);
        effects.update(42, 40, contacts.snapshot(), 10_000_000, true);
        for (int render = 0; render < 100; render++) {
            effects.update(42, 40, contacts.snapshot(), 10_000_000, false);
        }
        assertEquals(1, size(effects, "ripples"));
        assertEquals(1, size(effects, "trail"));
        effects.update(42, 40, contacts.snapshot(), 300_000_000, false);
        assertEquals(0, size(effects, "ripples"));
        assertEquals(0, size(effects, "trail"));
    }

    @Test
    void rapidContactsAndMovementStayBounded() throws Exception {
        CourtEffects effects = new CourtEffects();
        ImpactHistory contacts = new ImpactHistory();
        for (int contact = 0; contact < 100; contact++) contacts.addContact(20, contact);
        for (int frame = 0; frame < 12; frame++) {
            effects.update(frame * 6.0, 40, contacts.snapshot(), frame * 10_000_000L, true);
        }
        assertEquals(8, size(effects, "ripples"));
        assertEquals(6, size(effects, "trail"));
    }

    @Test
    void clearingPreventsAnOldTraceConnectingToANewBall() throws Exception {
        CourtEffects effects = new CourtEffects();
        effects.update(50, 40, Collections.emptyList(), 0, true);
        effects.update(56, 40, Collections.emptyList(), 10_000_000, true);
        effects.clear();
        effects.update(600, 300, Collections.emptyList(), 20_000_000, true);
        assertEquals(0, size(effects, "trail"));
        assertEquals(0, size(effects, "ripples"));
        effects.update(606, 300, Collections.emptyList(), 30_000_000, true);
        assertEquals(1, size(effects, "trail"));
    }

    private static int size(CourtEffects effects, String name) throws ReflectiveOperationException {
        Field field = CourtEffects.class.getDeclaredField(name);
        field.setAccessible(true);
        return ((List<?>) field.get(effects)).size();
    }
}
