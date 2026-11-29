package com.comp2042.model.coin;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/**
 * Creates coins: chooses which kind spawns from a weighted table and puts it on a free cell
 * (Factory pattern). The rest of the game asks for "the next coin" and never names a coin class.
 * <p>
 * Replaces the switch on {@code CoinType} in the controller and the placement loop in the
 * old {@code Coin} constructor, which picked random cells until one was free and so never
 * finished on a full board.
 */
public class CoinFactory {

    /** One row of the spawn table: how likely a coin is, and how to make it. */
    private static final class Spawn {
        /** How many of the table's rolls give this coin. */
        final int weight;
        final Function<Point, Coin> make;
        final boolean onlyOnEmptyBoard;

        /**
         * @param weight           how many of the table's rolls give this coin
         * @param make             builds the coin on a cell
         * @param onlyOnEmptyBoard true if the coin may only spawn while no obstacles were added
         */
        Spawn(int weight, Function<Point, Coin> make, boolean onlyOnEmptyBoard) {
            this.weight = weight;
            this.make = make;
            this.onlyOnEmptyBoard = onlyOnEmptyBoard;
        }
    }

    /**
     * The power-up spawn table: out of every 12 coins, on average 8 are red and one of each
     * power-up (the same odds as the original game). A silver coin only spawns while the board
     * has no obstacles; otherwise its roll gives a red coin.
     */
    private static final List<Spawn> TABLE = List.of(
            new Spawn(8, RedCoin::new, false),
            new Spawn(1, GoldCoin::new, false),
            new Spawn(1, RainbowCoin::new, false),
            new Spawn(1, BlueCoin::new, false),
            new Spawn(1, SilverCoin::new, true));

    /** The sum of the weights: rolls run from 0 to this minus 1. */
    static final int TOTAL_WEIGHT = TABLE.stream().mapToInt(s -> s.weight).sum();

    private final boolean powerUps;
    private final Random rnd;

    /**
     * Creates a factory.
     *
     * @param powerUps false to only ever spawn red coins
     * @param rnd      random generator (tests pass a seeded one)
     */
    public CoinFactory(boolean powerUps, Random rnd) {
        this.powerUps = powerUps;
        this.rnd = rnd;
    }

    /**
     * Makes the next coin on a random free cell.
     *
     * @param width            board width in cells
     * @param height           board height in cells
     * @param occupied         cells the coin must not be on (snake, obstacles)
     * @param obstaclesOnBoard true if obstacles are on the board (no silver coin then)
     * @return the coin, or null if there is no free cell
     */
    public Coin next(int width, int height, Collection<Point> occupied, boolean obstaclesOnBoard) {
        Point cell = freeCell(width, height, occupied);
        if (cell == null) {
            return null;
        }
        if (!powerUps) {
            return new RedCoin(cell);
        }
        return choose(rnd.nextInt(TOTAL_WEIGHT), obstaclesOnBoard, cell);
    }

    /**
     * Makes a red coin on a random free cell (the first coin of a round is always red).
     *
     * @param width    board width in cells
     * @param height   board height in cells
     * @param occupied cells the coin must not be on
     * @return the coin, or null if there is no free cell
     */
    public Coin red(int width, int height, Collection<Point> occupied) {
        Point cell = freeCell(width, height, occupied);
        return cell == null ? null : new RedCoin(cell);
    }

    /**
     * Picks a cell that is not occupied, every free cell equally likely.
     *
     * @param width    board width in cells
     * @param height   board height in cells
     * @param occupied cells that are taken
     * @return a free cell, or null if the board is full
     */
    Point freeCell(int width, int height, Collection<Point> occupied) {
        Set<Point> taken = new HashSet<>(occupied);
        List<Point> free = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Point p = new Point(x, y);
                if (!taken.contains(p)) {
                    free.add(p);
                }
            }
        }
        return free.isEmpty() ? null : free.get(rnd.nextInt(free.size()));
    }

    /**
     * Chooses the coin for a roll by walking the spawn table.
     *
     * @param roll             0 to {@link #TOTAL_WEIGHT} - 1
     * @param obstaclesOnBoard true if obstacles are on the board
     * @param cell             where the coin goes
     * @return the coin
     */
    static Coin choose(int roll, boolean obstaclesOnBoard, Point cell) {
        if (roll < 0 || roll >= TOTAL_WEIGHT) {
            throw new IllegalArgumentException("roll " + roll + " is outside 0.." + (TOTAL_WEIGHT - 1));
        }
        int upTo = 0;
        for (Spawn spawn : TABLE) {
            upTo += spawn.weight;
            if (roll < upTo) {
                if (spawn.onlyOnEmptyBoard && obstaclesOnBoard) {
                    return new RedCoin(cell);
                }
                return spawn.make.apply(cell);
            }
        }
        throw new IllegalStateException("the spawn table's weights do not add up to TOTAL_WEIGHT");
    }
}
