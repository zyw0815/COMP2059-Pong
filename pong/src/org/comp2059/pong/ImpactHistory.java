package org.comp2059.pong;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/** Bounded, thread-confined contact evidence; rendering never changes collision decisions. */
public final class ImpactHistory {
    /** Resolved contact surface, used only for event presentation. */
    public enum Kind {
        /** Paddle rebound. */ PADDLE,
        /** Playfield wall. */ WALL,
        /** Destroyed shield brick. */ BRICK,
        /** Intact shield contact. */ SHIELD,
        /** Exposed core contact. */ CORE
    }
    private static final int LIMIT = 32;
    private final Deque<Impact> contacts = new ArrayDeque<>();
    private long sequence;

    /** Creates an empty history owned by one model. */
    public ImpactHistory() {
        // Models add contacts only after resolving an approaching collision.
    }

    /**
     * Records a resolved approaching contact in drawing pixels.
     * @param x surface contact's horizontal coordinate
     * @param y surface contact's vertical coordinate
     */
    public void addContact(double x, double y) {
        addContact(x, y, Kind.WALL);
    }

    /** Records a resolved contact with a presentation category.
     * @param x surface horizontal coordinate
     * @param y surface vertical coordinate
     * @param kind resolved surface category
     */
    public void addContact(double x, double y, Kind kind) {
        contacts.addLast(new Impact(++sequence, x, y, java.util.Objects.requireNonNull(kind)));
        if (contacts.size() > LIMIT) contacts.removeFirst();
    }

    /** Captures up to 32 contacts, ordered oldest to newest.
     * @return immutable contact values, independent of later model updates
     */
    public List<Impact> snapshot() {
        return Collections.unmodifiableList(new ArrayList<>(contacts));
    }

    /** Clears retained contacts without reusing their sequence numbers. */
    public void clear() { contacts.clear(); }

    /** Immutable surface contact; its sequence is local to its owning history. */
    public static final class Impact {
        /** Increasing identifier, used to avoid duplicate presentation on repeated renders. */
        public final long sequence;
        /** Horizontal surface coordinate in pixels. */ public final double x;
        /** Vertical surface coordinate in pixels. */ public final double y;

        /** Resolved surface category; never used by collision decisions. */ public final Kind kind;

        private Impact(long sequence, double x, double y, Kind kind) {
            this.kind = kind;
            this.sequence = sequence;
            this.x = x;
            this.y = y;
        }
    }
}
