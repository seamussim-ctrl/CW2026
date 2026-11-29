package com.comp2042.view;

/**
 * The game's sound effects. An interface so the controller can be tested with a silent fake,
 * and so a different sound player could be swapped in without touching the controller.
 */
public interface Sounds {

    /** Plays the coin sound, unless muted. */
    void coin();

    /**
     * Switches the sound off or back on (M).
     *
     * @return true if the sound is now off
     */
    boolean toggleMute();

    /**
     * Tells whether the sound is off.
     *
     * @return true if the sound is off
     */
    boolean isMuted();
}
