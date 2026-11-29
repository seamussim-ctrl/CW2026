package com.comp2042.model;

import com.comp2042.model.level.Level;

import java.util.List;
import java.util.Objects;

/**
 * What the player picked in the menu. The menu used to start every game with hard-coded
 * constants (Normal, power-ups on); now it builds one of these from the player's choices.
 *
 * @param difficulty speed and walls
 * @param powerUps   true if power-up coins can spawn
 * @param startLevel {@link #CLASSIC} for the original endless game, or the campaign level to
 *                   start from (1 = the first level)
 * @param flip       Flip mode: every coin eaten swaps the snake's head and tail
 */
public record GameSettings(Difficulty difficulty, boolean powerUps, int startLevel, boolean flip) {

    /** Board size in cells; every level is this size so the window never changes size. */
    public static final int BOARD_SIZE = 20;
    /** {@link #startLevel()} value for the Classic game: no walls, no levels. */
    public static final int CLASSIC = 0;

    /** Rejects a missing difficulty (B11) and a negative level. */
    public GameSettings {
        Objects.requireNonNull(difficulty, "difficulty");
        if (startLevel < 0) {
            throw new IllegalArgumentException("startLevel must not be negative: " + startLevel);
        }
    }

    /**
     * Returns Normal, power-ups on, Classic: what the game always used before the menu had options.
     *
     * @return Normal, power-ups on, Classic: what the game always used before the menu had options
     */
    public static GameSettings defaults() {
        return new GameSettings(Difficulty.NORMAL, true, CLASSIC, false);
    }

    /**
     * Which best score this game competes for: one per difficulty, level choice and mode,
     * because a Hard campaign score cannot be compared with an Easy Classic one.
     *
     * @return e.g. "NORMAL.classic", "HARD.level2" or "EASY.classic.flip"
     */
    public String scoreKey() {
        String levelPart = startLevel == CLASSIC ? "classic" : "level" + startLevel;
        return difficulty.name() + "." + levelPart + (flip ? ".flip" : "");
    }

    /**
     * Returns a new game on a {@link #BOARD_SIZE} square board with these settings.
     *
     * @return a new game on a {@link #BOARD_SIZE} square board with these settings
     */
    public Game newGame() {
        return new Game(BOARD_SIZE, BOARD_SIZE, powerUps, difficulty);
    }

    /**
     * The levels this game plays: just Classic, or the campaign from the chosen level to the end.
     *
     * @param campaign every campaign level in order
     * @return the levels to play, in order
     * @throws IllegalArgumentException if the chosen level is not in the campaign
     */
    public List<Level> levels(List<Level> campaign) {
        if (startLevel == CLASSIC) {
            return List.of(Level.CLASSIC);
        }
        if (startLevel > campaign.size()) {
            throw new IllegalArgumentException("level " + startLevel + " does not exist; the campaign has "
                    + campaign.size());
        }
        return campaign.subList(startLevel - 1, campaign.size());
    }
}
