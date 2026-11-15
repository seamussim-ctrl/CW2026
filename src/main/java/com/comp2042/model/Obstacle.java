package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class Obstacle {
    private Color color = Color.BLACK;
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;
    private final Random rnd;

    public Obstacle(int x, int y) {
       this(x, y, new Random());
    }

    /**
     * Creates the obstacle set for a board, using the given random generator to place them.
     *
     * @param x   board width in cells
     * @param y   board height in cells
     * @param rnd random generator (tests pass a seeded one so results repeat)
     */
    Obstacle(int x, int y, Random rnd) {
       this.x = x;
       this.y = y;
       this.rnd = rnd;
    }

    public void newObstacles(Snake snek, Coin coin, int amount) {
        if (obstacles.size() > 50) {
            return;
        }
        // never ask for more obstacles than there are free cells, or the loop below never ends
        int head = 1, coinCell = 1;
        int freeCells = x * y - snek.getBody().size() - head - coinCell - obstacles.size();
        amount = Math.min(amount, freeCells);

        Point p;
        for (int i=0; i<amount; i++) {
            do {
                p = new Point(rnd.nextInt(x), rnd.nextInt(y));
            } while (coin.getPos().equals(p) || snek.getBody().contains(p) || snek.getHead().equals(p)
                    || obstacles.contains(p));
            obstacles.add(p);
        }
    }

    public Color getColor() {
        return color;
    }

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
