package com.comp2042.model;

import java.util.Objects;

/**
 * The settings and score of a game: board size, difficulty, whether power-ups spawn, how many
 * coins have been eaten and how many points they were worth.
 */
public class Game {

    /** Cells the snake covers at the start: the head and one body part. */
    private static final int START_LENGTH = 2;
    /** Boards taller than this are drawn with smaller cells so they fit on screen. */
    private static final int LARGE_BOARD_HEIGHT = 50;

    private final int width;
    private final int height;
    private final double cellSize;
    private final Difficulty difficulty;
    private final boolean powerUp;
    private int coinsEaten;
    private int coinsToWin;
    private int scorePoints;

    /**
     * @param width      board width in cells
     * @param height     board height in cells
     * @param powerUp    true if power-up coins can spawn
     * @param difficulty speed and walls; must not be null
     */
    public Game(int width, int height, boolean powerUp, Difficulty difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.width = width;
        this.height = height;
        this.powerUp = powerUp;
        this.coinsToWin = width * height - START_LENGTH;
        this.cellSize = height > LARGE_BOARD_HEIGHT ? 10 : 20;
    }

    /** @return true once every free cell has been eaten */
    public boolean gameWon() {
        return coinsEaten == coinsToWin;
    }

    /** Counts one more coin eaten. */
    public void incScore() {
        coinsEaten++;
    }

    /**
     * Lowers the number of coins needed to win, because cells were filled with obstacles.
     *
     * @param cells how many cells were filled
     */
    public void decMaxScore(int cells) {
        this.coinsToWin -= cells;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /**
     * Starts the score again for a new round: no coins eaten, no points, and the winning
     * score back to a full empty board (obstacles from the last round are gone).
     */
    public void resetScore() {
        coinsEaten = 0;
        scorePoints = 0;
        coinsToWin = width * height - START_LENGTH;
    }

    /**
     * Starts counting a new level: no coins eaten on it yet, and the board is full once every
     * cell that is not a wall or the starting snake has been eaten. The score is kept.
     *
     * @param wallCells how many cells are walls on this level
     */
    public void startLevel(int wallCells) {
        coinsEaten = 0;
        coinsToWin = width * height - START_LENGTH - wallCells;
    }

    /** @return the side of one cell in pixels when windowed */
    public double getCellSize() {
        return cellSize;
    }

    /** @param points points to add to the score */
    public void addPoints(int points) {
        scorePoints += points;
    }

    /** @return the score shown to the player */
    public int getScorePoints() {
        return scorePoints;
    }

    /** @return true if power-up coins can spawn */
    public boolean isPowerUp() {
        return powerUp;
    }

    /** @return moves per second */
    public double getSpeed() {
        return difficulty.speed();
    }

    /** @return true if the board edges wrap around instead of being walls */
    public boolean wrapsAround() {
        return difficulty.wrapsAround();
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
