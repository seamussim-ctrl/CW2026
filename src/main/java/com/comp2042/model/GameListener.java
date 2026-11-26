package com.comp2042.model;

import com.comp2042.model.coin.Coin;

/**
 * Something that wants to know when things happen in a {@link GameSession} (Observer pattern).
 * The session calls these as events happen, so it never needs to know who is listening:
 * the controller uses it to play sounds, but the model has no sound code.
 * Every method has an empty default, so a listener only writes the ones it needs.
 */
public interface GameListener {

    /**
     * The snake ate a coin.
     *
     * @param coin the coin it ate
     */
    default void coinEaten(Coin coin) {
    }

    /**
     * The game moved to a new state (e.g. RUNNING to OVER).
     *
     * @param state the new state
     */
    default void stateChanged(GameState state) {
    }
}
