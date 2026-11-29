package com.comp2042.model.coin;

/**
 * What a coin can do to the game when it is eaten. {@code GameSession} implements it, so a
 * coin changes the game only through these calls and never needs to know about the session,
 * the snake or the Timeline.
 */
public interface CoinEffects {

    /**
     * Adds points to the score.
     *
     * @param points points to add to the score
     */
    void addPoints(int points);

    /**
     * Speeds the snake up.
     *
     * @param bonus moves per second added to the difficulty's speed until the next coin
     */
    void boostSpeed(double bonus);

    /** Lets the snake pass through the walls until the next coin. */
    void letSnakeWrap();

    /** Drops a batch of obstacles on free cells. */
    void addObstacles();
}
