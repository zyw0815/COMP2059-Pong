package org.comp2059.pong;

/**
 * Immutable edge coordinates shared by the ball and paddles of one table.
 * The table creates new bounds on reset using its own dimensions.
 */
public final class PlayfieldBounds {
    static final PlayfieldBounds UNINITIALIZED = new PlayfieldBounds(0, 0, 0, 0);

    final int left;
    final int right;
    final int top;
    final int bottom;

    /**
     * Stores the four edges in the table's coordinate system.
     *
     * @param left left scoring line in pixels
     * @param right right scoring line in pixels
     * @param top top wall in pixels
     * @param bottom bottom wall in pixels
     */
    public PlayfieldBounds(int left, int right, int top, int bottom) {
        this.left = left;
        this.right = right;
        this.top = top;
        this.bottom = bottom;
    }
}
