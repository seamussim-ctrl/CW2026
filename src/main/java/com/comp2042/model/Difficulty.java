package com.comp2042.model;

/**
 * How hard a game is: how fast the snake moves and whether the board edges are walls.
 * Replaces the 'E' / 'N' / 'H' characters, so an unknown difficulty (bug B11) cannot be
 * written down any more: the compiler only accepts these three values.
 */
public enum Difficulty {
    EASY("Easy", 8.5, true),
    NORMAL("Normal", 8.5, false),
    HARD("Hard", 13, false);

    private final String label;
    private final double speed;
    private final boolean wrapsAround;

    Difficulty(String label, double speed, boolean wrapsAround) {
        this.label = label;
        this.speed = speed;
        this.wrapsAround = wrapsAround;
    }

    /** @return moves per second */
    public double speed() {
        return speed;
    }

    /** @return true if the snake leaves one edge and comes back on the opposite one instead of dying */
    public boolean wrapsAround() {
        return wrapsAround;
    }

    /** @return the name shown to the player */
    @Override
    public String toString() {
        return label;
    }
}
