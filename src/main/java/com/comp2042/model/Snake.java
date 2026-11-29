package com.comp2042.model;

import com.comp2042.model.coin.Coin;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * The snake: where its head and body parts are, which way it is heading, and whether it
 * has died. It knows nothing about how it is drawn; {@code view.SnakeShape} works out the
 * sprites from the cells.
 * <p>
 * {@code body} runs from the tail ({@code body.get(0)}) to the part just behind the head.
 */
public class Snake {
    private final Point head = new Point();
    private final List<Point> body = new ArrayList<>();
    private final int width;
    private final int height;
    private final boolean wrapsAround;
    private final Obstacle obstacle;
    private boolean ignoreBorders = false;
    private boolean dead = false;
    private Direction heading = Direction.LEFT;

    /**
     * Places a two-cell snake in the middle of the board, facing left.
     *
     * @param width       board width in cells
     * @param height      board height in cells
     * @param wrapsAround true if the board edges wrap around (Easy) instead of being walls
     * @param obstacle    the obstacles the snake can crash into
     */
    public Snake(int width, int height, boolean wrapsAround, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.wrapsAround = wrapsAround;
        this.head.setLocation(width / 2, height / 2);
        this.body.add(new Point(width / 2 + 1, height / 2));
        this.width = width;
        this.height = height;
    }

    /**
     * Moves the snake one cell. The head first steps in {@code dir}; if that leaves the board it
     * either wraps to the opposite edge (Easy mode or a blue coin) or the snake dies at the wall.
     * Only after the head's final cell is known is it checked against the obstacles.
     * A move into a wall or an obstacle is undone, so the dead snake stays where it was.
     * The tail is not removed here: {@link #ateCoin} does that unless the snake grows.
     *
     * @param dir the direction to step in
     */
    public void move(Direction dir) {
        Point previous = new Point(head);
        body.add(new Point(head));
        heading = dir;
        head.translate(dir.dx(), dir.dy());

        if (isOffBoard()) {
            if (ignoreBorders || wrapsAround) {
                head.setLocation((head.x + width) % width, (head.y + height) % height);
            } else {
                undoMove(previous);
                return;
            }
        }

        if (obstacle.getObstacles().contains(head)) {
            undoMove(previous);
            return;
        }

        // the tail cell is still in the body list, but it is leaving this tick, so moving into it is safe
        if (body.contains(head) && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    /**
     * Puts the head back and drops the body part {@link #move} added: the snake dies where it was.
     *
     * @param previous the head's cell before the move
     */
    private void undoMove(Point previous) {
        head.setLocation(previous);
        body.remove(body.size() - 1);
        dead = true;
    }

    /**
     * Finishes a move: if the head is on the coin the snake keeps its tail (it grows by one),
     * otherwise the tail moves up.
     *
     * @param coin the coin on the board
     * @return true if the coin was eaten
     */
    public boolean ateCoin(Coin coin) {
        boolean eaten = head.equals(coin.getPos());
        if (!eaten) {
            body.remove(0);
        }
        return eaten;
    }

    /**
     * Turns the snake around: the tail becomes the head and the head becomes the tail, and the
     * snake now heads away from its old tail (the Flip mode's twist). Body parts keep their
     * cells, so the snake does not move; only which end leads changes.
     */
    public void reverse() {
        // the whole snake from tail to head is body[0..n-1] then head; read it backwards
        Point oldHead = new Point(head);
        Point newHead = body.get(0);
        Point behindNewHead = body.size() > 1 ? body.get(1) : oldHead;

        List<Point> reversed = new ArrayList<>();
        reversed.add(oldHead);
        for (int i = body.size() - 1; i >= 1; i--) {
            reversed.add(body.get(i));
        }
        body.clear();
        body.addAll(reversed);
        head.setLocation(newHead);

        Direction away = Direction.between(behindNewHead, newHead, width, height);
        if (away != null) {
            heading = away;
        }
    }

    /**
     * Tells whether the head has left the board.
     *
     * @return true if the head is outside the board
     */
    private boolean isOffBoard() {
        return head.x < 0 || head.y < 0 || head.x >= width || head.y >= height;
    }

    /**
     * Returns a copy of the body parts, tail first.
     *
     * @return a copy of the body parts, tail first
     */
    public List<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Returns a copy of the head's cell.
     *
     * @return a copy of the head's cell
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Tells whether the snake has hit a wall, an obstacle or itself.
     *
     * @return true once the snake has hit a wall, an obstacle or itself
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Lets the snake pass through the walls, or stops it.
     *
     * @param ignore true to let the snake pass through walls (blue coin)
     */
    public void ignoreBorders(boolean ignore) {
        ignoreBorders = ignore;
    }

    /**
     * Returns the direction of the last move (LEFT before the first move).
     *
     * @return the direction of the last move (LEFT before the first move)
     */
    public Direction getHeading() {
        return heading;
    }
}
