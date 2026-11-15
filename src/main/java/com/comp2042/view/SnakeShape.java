package com.comp2042.view;

import com.comp2042.model.Direction;

import java.awt.Point;
import java.util.EnumSet;
import java.util.Set;

/**
 * Works out which sprite each snake part uses and how far to rotate it, from nothing but
 * the cells the snake is on.
 * <p>
 * The original code remembered turns in a {@code turnArray} that the controller filled in on
 * every key press; that array went stale after a reset (bug B7) and tied the view to the
 * controller's static keys. A part's shape follows from its two neighbours, so nothing has to
 * be remembered. Pure maths, no JavaFX, so it is unit tested directly.
 */
final class SnakeShape {

    private SnakeShape() {
    }

    /**
     * The direction of a one-cell step from {@code from} to {@code to}, counting a step
     * across the board edge (when the snake wraps) as one cell too.
     *
     * @param from   the starting cell
     * @param to     a cell next to it, possibly on the other side of the board
     * @param width  board width in cells
     * @param height board height in cells
     * @return the direction of the step, or null if the cells are not neighbours
     */
    static Direction step(Point from, Point to, int width, int height) {
        int dx = wrapDelta(to.x - from.x, width);
        int dy = wrapDelta(to.y - from.y, height);
        for (Direction d : Direction.values()) {
            if (d.dx() == dx && d.dy() == dy) {
                return d;
            }
        }
        return null;
    }

    /** Turns a difference of {@code size - 1} (a wrap across the edge) into a step of 1. */
    private static int wrapDelta(int delta, int size) {
        if (delta == size - 1) {
            return -1;
        }
        if (delta == -(size - 1)) {
            return 1;
        }
        return delta;
    }

    /**
     * Rotation of the tail sprite: it points at the part in front of it.
     *
     * @param tail the tail's cell
     * @param next the cell of the part in front of the tail (the head if the body is one part)
     * @return clockwise rotation in degrees
     */
    static int tailAngle(Point tail, Point next, int width, int height) {
        Direction d = step(tail, next, width, height);
        return d == null ? 0 : d.degrees();
    }

    /**
     * Whether a middle part is a bend (its neighbours are not in a straight line).
     *
     * @param towardTail the neighbour on the tail side
     * @param part       the part itself
     * @param towardHead the neighbour on the head side
     * @return true if the part is drawn with the turn sprite
     */
    static boolean isTurn(Point towardTail, Point part, Point towardHead, int width, int height) {
        Direction in = step(towardTail, part, width, height);
        Direction out = step(part, towardHead, width, height);
        return in != null && out != null && in != out;
    }

    /**
     * Rotation of a straight body sprite: the sprite is vertical when unrotated.
     *
     * @return 0 for a vertical part, 270 for a horizontal one
     */
    static int bodyAngle(Point towardTail, Point part, int width, int height) {
        Direction d = step(towardTail, part, width, height);
        boolean horizontal = d == Direction.LEFT || d == Direction.RIGHT;
        return horizontal ? 270 : 0;
    }

    /**
     * Rotation of the turn sprite. Unrotated, the sprite joins the cell below (DOWN) to the
     * cell on the left (LEFT); each 90 degrees clockwise moves both joins round by one side.
     *
     * @return clockwise rotation in degrees
     */
    static int turnAngle(Point towardTail, Point part, Point towardHead, int width, int height) {
        Set<Direction> joins = EnumSet.of(
                step(part, towardTail, width, height),
                step(part, towardHead, width, height));
        if (joins.equals(EnumSet.of(Direction.DOWN, Direction.LEFT))) {
            return 0;
        } else if (joins.equals(EnumSet.of(Direction.UP, Direction.LEFT))) {
            return 90;
        } else if (joins.equals(EnumSet.of(Direction.UP, Direction.RIGHT))) {
            return 180;
        } else {
            return 270;
        }
    }
}
