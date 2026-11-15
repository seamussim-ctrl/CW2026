package com.comp2042.model;

import javafx.scene.paint.Color;

import java.util.Objects;

public class Game {
    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int score;
    private int maxScore;
    private double multiplier;
    private int scorePoints;
    private final Difficulty difficulty;
    private boolean powerUp;

    /**
     * @param x          board width in cells
     * @param y          board height in cells
     * @param powerUp    true if power-up coins can spawn
     * @param difficulty speed and walls; must not be null
     */
    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        width = x;
        height = y;
        maxScore = x * y - 2;
        this.powerUp = powerUp;
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    public boolean gameWon() {
        return score == maxScore;
    }

    public void incScore() {
        score++;
    }

    public void decMaxScore(int num) {
        this.maxScore -= num;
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
        score = 0;
        scorePoints = 0;
        maxScore = width * height - 2;
    }

    public Color getColor() {
        return color;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void addPoints(int n) {
        scorePoints += n;
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public double getSpeed() {
        return difficulty.speed();
    }

    public boolean isNoBorder() {
        return difficulty.wrapsAround();
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
