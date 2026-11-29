package com.comp2042.model;

/**
 * How hard a game is: how fast the snake moves and whether the board edges are walls.
 * Replaces the 'E' / 'N' / 'H' characters, so an unknown difficulty (bug B11) cannot be
 * written down any more: the compiler only accepts these three values.
 */
public enum Difficulty {
    /** Normal speed, and the snake wraps around the edges instead of dying. */
    EASY("Easy", 8.5, true),
    /** Normal speed, walls at the edges (the original game's setting). */
    NORMAL("Normal", 8.5, false),
    /** Faster, walls at the edges. */
    HARD("Hard", 13, false);

    private final String label;
    private final double speed;
    private final boolean wrapsAround;

    /**
     * @param label       the name shown to the player
     * @param speed       moves per second
     * @param wrapsAround true if the edges wrap around
     */
    Difficulty(String label, double speed, boolean wrapsAround) {
        this.label = label;
        this.speed = speed;
        this.wrapsAround = wrapsAround;
    }

    /**
     * Returns moves per second.
     *
     * @return moves per second
     */
    public double speed() {
        return speed;
    }

    /**
     * Tells whether the snake leaves one edge and comes back on the opposite one instead of dying.
     *
     * @return true if the snake leaves one edge and comes back on the opposite one instead of dying
     */
    public boolean wrapsAround() {
        return wrapsAround;
    }

    /**
     * Returns the name shown to the player.
     *
     * @return the name shown to the player
     */
    @Override
    public String toString() {
        return label;
    }
}
