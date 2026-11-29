package com.comp2042.model.level;

import java.awt.Point;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * One level: its name, its walls, and how many coins the player must eat to move on.
 * Levels are read from text files by {@link LevelLoader}.
 *
 * @param name   shown to the player when the level starts
 * @param target coins to eat to finish the level; 0 means endless (the original game)
 * @param walls  cells that are walls for the whole level
 */
public record Level(String name, int target, Set<Point> walls) {

    /** The original game: no walls, no target, play until the board is full. */
    public static final Level CLASSIC = new Level("Classic", 0, Set.of());

    /** Copies the walls so changing the caller's set cannot change the level. */
    public Level {
        Objects.requireNonNull(name, "name");
        if (target < 0) {
            throw new IllegalArgumentException("target must not be negative: " + target);
        }
        walls = Set.copyOf(new HashSet<>(walls));
    }

    /**
     * Tells whether the level never ends by target (only by filling the board).
     *
     * @return true if the level never ends by target (only by filling the board)
     */
    public boolean isEndless() {
        return target == 0;
    }

    /**
     * Tells whether the level is finished.
     *
     * @param coinsEaten coins eaten on this level so far
     * @return true once the target is reached (never for an endless level)
     */
    public boolean isComplete(int coinsEaten) {
        return !isEndless() && coinsEaten >= target;
    }
}
