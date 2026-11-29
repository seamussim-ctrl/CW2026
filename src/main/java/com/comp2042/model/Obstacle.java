package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Random;

/**
 * The cells that kill the snake: the level's walls, plus any obstacles a silver coin adds.
 * Walls stay for the whole level; {@link #reset()} only removes the added obstacles.
 */
public class Obstacle {

    /** No more batches are added once the board has more obstacles than this. */
    private static final int MAX_OBSTACLES = 50;

    private final List<Point> obstacles = new ArrayList<>();
    private final Set<Point> walls = new HashSet<>();
    private final int width;
    private final int height;
    private final Random rnd;

    /**
     * Creates an empty obstacle set.
     *
     * @param width  board width in cells
     * @param height board height in cells
     */
    public Obstacle(int width, int height) {
        this(width, height, new Random());
    }

    /**
     * Creates the obstacle set for a board, using the given random generator to place them.
     *
     * @param width  board width in cells
     * @param height board height in cells
     * @param rnd    random generator (tests pass a seeded one so results repeat)
     */
    Obstacle(int width, int height, Random rnd) {
        this.width = width;
        this.height = height;
        this.rnd = rnd;
    }

    /**
     * Adds obstacles on random free cells: never on the snake, the coin or another obstacle,
     * and never more than there are free cells (B5).
     *
     * @param snake  the snake
     * @param coin   the coin
     * @param amount how many obstacles to add
     */
    public void newObstacles(Snake snake, Coin coin, int amount) {
        if (obstacles.size() - walls.size() > MAX_OBSTACLES) {
            return;
        }
        // never ask for more obstacles than there are free cells, or the loop below never ends
        int head = 1, coinCell = 1;
        int freeCells = width * height - snake.getBody().size() - head - coinCell - obstacles.size();
        amount = Math.min(amount, freeCells);

        Point p;
        for (int i = 0; i < amount; i++) {
            do {
                p = new Point(rnd.nextInt(width), rnd.nextInt(height));
            } while (coin.getPos().equals(p) || snake.getBody().contains(p) || snake.getHead().equals(p)
                    || obstacles.contains(p));
            obstacles.add(p);
        }
    }

    /**
     * Replaces the walls with a level's walls and removes every added obstacle.
     *
     * @param levelWalls the new level's walls
     */
    public void setWalls(Collection<Point> levelWalls) {
        walls.clear();
        walls.addAll(levelWalls);
        reset();
    }

    /**
     * Tells whether a cell is a level wall.
     *
     * @param cell a cell on the board
     * @return true if the cell is one of the level's walls (drawn differently from obstacles)
     */
    public boolean isWall(Point cell) {
        return walls.contains(cell);
    }

    /**
     * Tells whether a silver coin has added obstacles on top of the walls.
     *
     * @return true if a silver coin has added obstacles on top of the walls
     */
    public boolean hasPlacedObstacles() {
        return obstacles.size() > walls.size();
    }

    /**
     * Returns every blocked cell, walls included (the list itself, so tests can place obstacles by hand).
     *
     * @return every blocked cell, walls included (the list itself, so tests can place obstacles by hand)
     */
    public List<Point> getObstacles() {
        return obstacles;
    }

    /** Removes every added obstacle; the walls stay. */
    public void reset() {
        obstacles.clear();
        obstacles.addAll(walls);
    }
}
