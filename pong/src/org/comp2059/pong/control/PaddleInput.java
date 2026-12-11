package org.comp2059.pong.control;

import org.comp2059.pong.GameSession.Control;

/** Accepts logical paddle actions without depending on a UI event library. */
public interface PaddleInput {
    /**
     * Records a logical press, without an immediate movement step.
     * @param control the pressed direction
     * @return whether the active session accepted a fresh press
     */
    boolean press(Control control);

    /**
     * Releases only the matching logical direction.
     * @param control the released direction
     */
    void release(Control control);

    /** Clears held directions and fractional travel at an input-lifecycle boundary. */
    void clearHeldControls();
}
