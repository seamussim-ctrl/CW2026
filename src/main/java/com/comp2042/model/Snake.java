package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import java.awt.Point;
import java.util.ArrayList;

/**
 * The snake: where its head and body parts are, which way it is heading, and whether it
 * has died. It knows nothing about how it is drawn; {@code view.SnakeShape} works out the
 * sprites from the cells.
 * <p>
 * {@code body} runs from the tail ({@code body.get(0)}) to the part just behind the head.
 */
public class Snake {
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private Direction heading = Direction.LEFT;

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Moves the snake one cell. The head first steps in {@code dir}; if that leaves the board it
     * either wraps to the opposite edge (Easy mode or a blue coin) or the snake dies at the wall.
     * Only after the head's final cell is known is it checked against the obstacles.
     * A move into a wall or an obstacle is undone, so the dead snake stays where it was.
     *
     * @param dir the direction to step in
     */
    public void move(Direction dir) {
        Point previous = new Point(head);
        body.add(new Point(head));
        heading = dir;
        head.translate(dir.dx(), dir.dy());

        if (borderControl()) {
            if (ignoreBorders || noBorder) {
                head.setLocation((head.x + gx) % gx, (head.y + gy) % gy);
            } else {
                undoMove(previous);
                return;
            }
        }

        if (obstacle.getObstacles().contains(head)) {
            undoMove(previous);
            return;
        }

        if (hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    /** Puts the head back and drops the body part {@link #move} added: the snake dies where it was. */
    private void undoMove(Point previous) {
        head.setLocation(previous);
        body.remove(body.size() - 1);
        dead = true;
    }

    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    public boolean hitSelf() {
        return body.contains(head);
    }

    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    public Point getHead() {
        return new Point(head);
    }

    public boolean getDead() {
        return dead;
    }

    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /** @return the direction of the last move (LEFT before the first move) */
    public Direction getHeading() {
        return heading;
    }
}
