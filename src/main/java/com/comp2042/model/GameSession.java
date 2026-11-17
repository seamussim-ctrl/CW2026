package com.comp2042.model;

import com.comp2042.model.coin.BlueCoin;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.GoldCoin;
import com.comp2042.model.coin.RainbowCoin;
import com.comp2042.model.coin.SilverCoin;

import java.util.Random;

/**
 * One round of Snake: the snake, the coin, the obstacles, the direction the player chose and
 * the {@link GameState}. {@link #tick()} plays one step of the game.
 * <p>
 * This logic used to live in a lambda inside {@code GameController}'s Timeline, mixed with
 * drawing and key handling, so it could not be tested without running JavaFX. Here it is
 * plain Java: the controller turns keys into calls on this class and the view draws it.
 */
public class GameSession {

    /** How much faster than the difficulty's speed the snake moves after a rainbow coin. */
    static final double RAINBOW_SPEED_BONUS = 5;

    private final Game game;
    private final Obstacle obstacle;
    private final Random rnd;

    private Snake snake;
    private Coin coin;
    private Direction direction;
    private boolean turnedThisTick;
    private double speedBonus;
    private GameState state;

    /**
     * Starts a round, waiting for the first arrow key.
     *
     * @param game     board size, difficulty and score
     * @param obstacle the obstacle set for this board
     * @param rnd      random generator for coins and obstacles (tests pass a seeded one)
     */
    public GameSession(Game game, Obstacle obstacle, Random rnd) {
        this.game = game;
        this.obstacle = obstacle;
        this.rnd = rnd;
        reset();
    }

    /** Starts the round again: new snake and coin, no obstacles, score 0, waiting for a key (TAB). */
    public void reset() {
        obstacle.reset();
        game.resetScore();
        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);
        direction = Direction.LEFT;
        turnedThisTick = false;
        speedBonus = 0;
        state = GameState.READY;
    }

    /**
     * The player pressed an arrow key. It starts (or un-pauses) the game, and turns the snake
     * unless that would reverse it into itself. Only one turn counts per tick, otherwise two
     * quick presses (e.g. UP then RIGHT while moving LEFT) could still reverse it within one step.
     *
     * @param requested the direction of the arrow key
     */
    public void steer(Direction requested) {
        if (state.isFinished()) {
            return;
        }
        state = GameState.RUNNING;
        if (!turnedThisTick && direction.canTurnTo(requested)) {
            direction = requested;
            turnedThisTick = true;
        }
    }

    /** Stops the snake until the next arrow key (P). Does nothing unless the game is running. */
    public void pause() {
        if (state == GameState.RUNNING) {
            state = GameState.PAUSED;
        }
    }

    /**
     * Plays one step: move the snake, then eat the coin if the head reached it.
     * Does nothing unless the game is running.
     */
    public void tick() {
        if (state != GameState.RUNNING) {
            return;
        }
        turnedThisTick = false;
        snake.move(direction);
        if (snake.getDead()) {
            state = GameState.OVER;
            return;
        }
        if (snake.ateCoin(coin)) {
            applyCoin();
            game.incScore();
            if (game.gameWon()) {
                state = GameState.WON;
                return;
            }
            newCoin();
        }
    }

    private void applyCoin() {
        speedBonus = 0;
        snake.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            speedBonus = RAINBOW_SPEED_BONUS;
        } else if (coin.getClass().equals(SilverCoin.class)) {
            obstacle.newObstacles(snake, coin, rnd.nextInt(game.getWidth() * game.getHeight() / 20) + 3);
            game.decMaxScore(obstacle.getObstacles().size());
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snake.ignoreBorders(true);
        }
        game.addPoints(coin.getPoints());
    }

    /** The kinds of coin that can spawn. */
    enum CoinType { RED, GOLD, RAINBOW, BLUE, SILVER }

    /** Number of equally likely rolls the power-up coin choice is made from. */
    static final int COIN_ROLLS = 12;

    /**
     * Chooses which coin to spawn from a random roll.
     *
     * @param roll             a roll in the range 0 to {@link #COIN_ROLLS} - 1
     * @param obstaclesOnBoard true if obstacles are already on the board (no second silver coin then)
     * @return the type of coin to spawn
     */
    static CoinType chooseCoinType(int roll, boolean obstaclesOnBoard) {
        if (roll == 1) {
            return CoinType.GOLD;
        } else if (roll == 2) {
            return CoinType.RAINBOW;
        } else if (roll == 3) {
            return CoinType.BLUE;
        } else if (roll == 4 && !obstaclesOnBoard) {
            return CoinType.SILVER;
        }
        return CoinType.RED;
    }

    private void newCoin() {
        CoinType type = CoinType.RED;
        if (game.isPowerUp()) {
            type = chooseCoinType(rnd.nextInt(COIN_ROLLS), !obstacle.getObstacles().isEmpty());
        }
        int w = game.getWidth();
        int h = game.getHeight();
        switch (type) {
            case GOLD:
                coin = new GoldCoin(w, h, snake, obstacle);
                break;
            case RAINBOW:
                coin = new RainbowCoin(w, h, snake, obstacle);
                break;
            case BLUE:
                coin = new BlueCoin(w, h, snake, obstacle);
                break;
            case SILVER:
                coin = new SilverCoin(w, h, snake, obstacle);
                break;
            default:
                coin = new Coin(w, h, snake, obstacle);
        }
    }

    /** @return moves per second right now: the difficulty's speed plus any rainbow bonus */
    public double currentSpeed() {
        return game.getSpeed() + speedBonus;
    }

    public GameState getState() {
        return state;
    }

    public Direction getDirection() {
        return direction;
    }

    public Snake getSnake() {
        return snake;
    }

    public Coin getCoin() {
        return coin;
    }

    public Obstacle getObstacle() {
        return obstacle;
    }

    public Game getGame() {
        return game;
    }
}
