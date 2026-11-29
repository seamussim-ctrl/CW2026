package com.comp2042.model;

import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.CoinEffects;
import com.comp2042.model.coin.CoinFactory;
import com.comp2042.model.level.Level;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * One game of Snake: the snake, the coin, the obstacles, the direction the player chose, the
 * level being played and the {@link GameState}. {@link #tick()} plays one step of the game.
 * <p>
 * A game plays its levels in order: reaching a level's coin target starts the next one
 * (score kept, new snake, the next walls), and finishing the last level wins. The Classic
 * level has no target, so it is played until the board is full, like the original game.
 * <p>
 * This logic used to live in a lambda inside {@code GameController}'s Timeline, mixed with
 * drawing and key handling, so it could not be tested without running JavaFX. Here it is
 * plain Java: the controller turns keys into calls on this class and the view draws it.
 */
public class GameSession {

    private final Game game;
    private final Obstacle obstacle;
    private final Random rnd;
    private final CoinFactory coins;
    private final List<Level> levels;
    /** Flip mode: every coin eaten turns the snake around. */
    private final boolean flipOnEat;

    private int levelIndex;
    private int coinsThisLevel;
    private Snake snake;
    private Coin coin;
    private Direction direction;
    private boolean turnedThisTick;
    private double speedBonus;
    private GameState state;
    private final List<GameListener> listeners = new ArrayList<>();

    /**
     * Starts a Classic game (no walls, no target), waiting for the first arrow key.
     *
     * @param game     board size, difficulty and score
     * @param obstacle the obstacle set for this board
     * @param rnd      random generator for coins and obstacles (tests pass a seeded one)
     */
    public GameSession(Game game, Obstacle obstacle, Random rnd) {
        this(game, obstacle, rnd, List.of(Level.CLASSIC));
    }

    /**
     * Starts a game that plays the given levels in order, waiting for the first arrow key.
     *
     * @param game     board size, difficulty and score
     * @param obstacle the obstacle set for this board
     * @param rnd      random generator for coins and obstacles (tests pass a seeded one)
     * @param levels   the levels to play, at least one
     */
    public GameSession(Game game, Obstacle obstacle, Random rnd, List<Level> levels) {
        this(game, obstacle, rnd, levels, false);
    }

    /**
     * Starts a game that plays the given levels in order, optionally in Flip mode.
     *
     * @param game      board size, difficulty and score
     * @param obstacle  the obstacle set for this board
     * @param rnd       random generator for coins and obstacles (tests pass a seeded one)
     * @param levels    the levels to play, at least one
     * @param flipOnEat true for Flip mode: each coin eaten swaps the snake's head and tail
     */
    public GameSession(Game game, Obstacle obstacle, Random rnd, List<Level> levels, boolean flipOnEat) {
        this.flipOnEat = flipOnEat;
        if (levels.isEmpty()) {
            throw new IllegalArgumentException("a game needs at least one level");
        }
        this.game = game;
        this.obstacle = obstacle;
        this.rnd = rnd;
        this.coins = new CoinFactory(game.isPowerUp(), rnd);
        this.levels = List.copyOf(levels);
        reset();
    }

    /** Starts the game again from its first level with score 0, waiting for a key (TAB). */
    public void reset() {
        game.resetScore();
        levelIndex = 0;
        startLevel();
    }

    /** Sets up the current level: its walls, a new snake and coin, waiting for an arrow key. */
    private void startLevel() {
        obstacle.setWalls(getLevel().walls());
        game.startLevel(getLevel().walls().size());
        coinsThisLevel = 0;
        snake = new Snake(game.getWidth(), game.getHeight(), game.wrapsAround(), obstacle);
        coin = coins.red(game.getWidth(), game.getHeight(), occupiedCells());
        direction = Direction.LEFT;
        turnedThisTick = false;
        speedBonus = 0;
        setState(GameState.READY);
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
        setState(GameState.RUNNING);
        if (!turnedThisTick && direction.canTurnTo(requested)) {
            direction = requested;
            turnedThisTick = true;
        }
    }

    /**
     * P: pauses a running game, or carries on with a paused one (an arrow key also carries on).
     * Does nothing before the game starts or after it ends.
     */
    public void togglePause() {
        if (state == GameState.RUNNING) {
            setState(GameState.PAUSED);
        } else if (state == GameState.PAUSED) {
            setState(GameState.RUNNING);
        }
    }

    /**
     * Registers a listener to be told about coins eaten and state changes.
     *
     * @param listener the listener
     */
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    /**
     * Changes the state and tells the listeners, if it really changed.
     *
     * @param newState the state to move to
     */
    private void setState(GameState newState) {
        if (newState != state) {
            state = newState;
            listeners.forEach(l -> l.stateChanged(newState));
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
        if (snake.isDead()) {
            setState(GameState.OVER);
            return;
        }
        if (snake.ateCoin(coin)) {
            applyCoin();
            Coin eaten = coin;
            listeners.forEach(l -> l.coinEaten(eaten));
            game.incScore();
            coinsThisLevel++;
            if (flipOnEat) {
                flip();
            }
            if (getLevel().isComplete(coinsThisLevel) || game.gameWon()) {
                finishLevel();
                return;
            }
            newCoin();
        }
    }

    /**
     * Flip mode: the snake turns around and carries on from its old tail. The direction is
     * set to the new heading, so the next arrow key is checked against the way it now goes.
     */
    private void flip() {
        snake.reverse();
        direction = snake.getHeading();
    }

    /**
     * Tells whether this game is in Flip mode.
     *
     * @return true if this game is in Flip mode
     */
    public boolean isFlipOnEat() {
        return flipOnEat;
    }

    /** Moves on to the next level, or wins the game after the last one. */
    private void finishLevel() {
        if (levelIndex + 1 < levels.size()) {
            levelIndex++;
            startLevel();
        } else {
            setState(GameState.WON);
        }
    }

    /**
     * Applies the eaten coin. Each coin's {@link Coin#applyEffect} decides what it does; the
     * session only offers the effects. Effects of the previous power-up end first.
     */
    private void applyCoin() {
        speedBonus = 0;
        snake.ignoreBorders(false);
        coin.applyEffect(effects);
    }

    /** Puts the next coin on a free cell; a full board means the round is won. */
    private void newCoin() {
        coin = coins.next(game.getWidth(), game.getHeight(), occupiedCells(),
                obstacle.hasPlacedObstacles());
        if (coin == null) {
            setState(GameState.WON);
        }
    }

    /**
     * Returns every cell the snake or an obstacle is on.
     *
     * @return every cell the snake or an obstacle is on
     */
    private List<Point> occupiedCells() {
        List<Point> cells = snake.getBody();
        cells.add(snake.getHead());
        cells.addAll(obstacle.getObstacles());
        return cells;
    }

    /**
     * The effects a coin may have, applied to this session. A private class, so coins can use
     * them but nothing else can call e.g. addPoints on the session from outside.
     */
    private final CoinEffects effects = new CoinEffects() {
        @Override
        public void addPoints(int points) {
            game.addPoints(points);
        }

        @Override
        public void boostSpeed(double bonus) {
            speedBonus = bonus;
        }

        @Override
        public void letSnakeWrap() {
            snake.ignoreBorders(true);
        }

        @Override
        public void addObstacles() {
            int before = obstacle.getObstacles().size();
            obstacle.newObstacles(snake, coin, rnd.nextInt(game.getWidth() * game.getHeight() / 20) + 3);
            game.decMaxScore(obstacle.getObstacles().size() - before);
        }
    };

    /**
     * Replaces the coin on the board, so tests can choose which coin the snake eats next.
     *
     * @param coin the coin to put on the board
     */
    void placeCoin(Coin coin) {
        this.coin = coin;
    }

    /**
     * Returns moves per second right now: the difficulty's speed plus any rainbow bonus.
     *
     * @return moves per second right now: the difficulty's speed plus any rainbow bonus
     */
    public double currentSpeed() {
        return game.getSpeed() + speedBonus;
    }

    /**
     * Returns the level being played.
     *
     * @return the level being played
     */
    public Level getLevel() {
        return levels.get(levelIndex);
    }

    /**
     * Returns the level's position in this game, from 1.
     *
     * @return the level's position in this game, from 1
     */
    public int getLevelNumber() {
        return levelIndex + 1;
    }

    /**
     * Returns coins eaten on the current level.
     *
     * @return coins eaten on the current level
     */
    public int getCoinsThisLevel() {
        return coinsThisLevel;
    }

    /**
     * Returns the state.
     *
     * @return the stage the game is in
     */
    public GameState getState() {
        return state;
    }

    /**
     * Returns the direction for the next move.
     *
     * @return the direction the snake moves in on the next tick
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Returns the snake.
     *
     * @return the snake (a new one each level and reset)
     */
    public Snake getSnake() {
        return snake;
    }

    /**
     * Returns the coin on the board.
     *
     * @return the coin to eat next
     */
    public Coin getCoin() {
        return coin;
    }

    /**
     * Returns the walls and obstacles.
     *
     * @return the blocked cells
     */
    public Obstacle getObstacle() {
        return obstacle;
    }

    /**
     * Returns the game's settings and score.
     *
     * @return the game
     */
    public Game getGame() {
        return game;
    }
}
