package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The obstacle cells on the board. A silver coin adds a batch; the snake dies if it hits one. */
public class Obstacle {

    /** No more batches are added once the board has more obstacles than this. */
    private static final int MAX_OBSTACLES = 50;

    private final List<Point> obstacles = new ArrayList<>();
    private final int width;
    private final int height;
    private final Random rnd;

    /**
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
        if (obstacles.size() > MAX_OBSTACLES) {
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

    /** @return the obstacle cells (the list itself, so tests can place obstacles by hand) */
    public List<Point> getObstacles() {
        return obstacles;
    }

    /** Removes every obstacle (new round). */
    public void reset() {
        obstacles.clear();
    }
}
