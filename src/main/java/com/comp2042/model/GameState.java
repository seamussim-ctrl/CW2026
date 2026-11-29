package com.comp2042.model;

/**
 * The stage a round of the game is in. {@link GameSession} only moves the snake while
 * RUNNING, and the view shows the matching message for each state.
 */
public enum GameState {
    /** The board is drawn and waits for the first arrow key. */
    READY,
    /** The snake moves every tick. */
    RUNNING,
    /** Stopped with P; an arrow key carries on. */
    PAUSED,
    /** The snake hit a wall, an obstacle or itself. */
    OVER,
    /** Every free cell has been eaten. */
    WON;

    /**
     * Tells whether the round has ended, won or lost.
     *
     * @return true once the round has ended, won or lost
     */
    public boolean isFinished() {
        return this == OVER || this == WON;
    }
}
