package com.comp2042.model;

import java.util.Objects;

/**
 * What the player picked in the menu. The menu used to start every game with hard-coded
 * constants (Normal, power-ups on); now it builds one of these from the player's choices.
 *
 * @param difficulty speed and walls
 * @param powerUps   true if power-up coins can spawn
 */
public record GameSettings(Difficulty difficulty, boolean powerUps) {

    /** Board size in cells; every level is this size so the window never changes size. */
    public static final int BOARD_SIZE = 20;

    /** Rejects a missing difficulty, so a game can never start with an unknown one (B11). */
    public GameSettings {
        Objects.requireNonNull(difficulty, "difficulty");
    }

    /** @return Normal with power-ups on: what the game always used before the menu had options */
    public static GameSettings defaults() {
        return new GameSettings(Difficulty.NORMAL, true);
    }

    /** @return a new game on a {@link #BOARD_SIZE} square board with these settings */
    public Game newGame() {
        return new Game(BOARD_SIZE, BOARD_SIZE, powerUps, difficulty);
    }
}
