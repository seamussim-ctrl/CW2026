package com.comp2042.model;

import java.awt.Point;

/**
 * The four directions the snake can move in.
 * Replaces the 'U' / 'D' / 'L' / 'R' characters and the static {@code KeyCode} fields the
 * original code used, so a direction can never be an unknown character and the model no
 * longer depends on JavaFX key codes.
 */
public enum Direction {
    /** Towards row 0. */
    UP(0, -1, 0),
    /** Towards the last column. */
    RIGHT(1, 0, 90),
    /** Towards the last row. */
    DOWN(0, 1, 180),
    /** Towards column 0. */
    LEFT(-1, 0, 270);

    private final int dx;
    private final int dy;
    private final int degrees;

    /**
     * @param dx      step along x
     * @param dy      step along y
     * @param degrees sprite rotation
     */
    Direction(int dx, int dy, int degrees) {
        this.dx = dx;
        this.dy = dy;
        this.degrees = degrees;
    }

    /**
     * Returns how far one step moves along x (-1, 0 or 1).
     *
     * @return how far one step moves along x (-1, 0 or 1)
     */
    public int dx() {
        return dx;
    }

    /**
     * Returns how far one step moves along y (-1, 0 or 1; y grows downwards).
     *
     * @return how far one step moves along y (-1, 0 or 1; y grows downwards)
     */
    public int dy() {
        return dy;
    }

    /**
     * Returns the clockwise rotation, in degrees, of a sprite that faces up when unrotated.
     *
     * @return the clockwise rotation, in degrees, of a sprite that faces up when unrotated
     */
    public int degrees() {
        return degrees;
    }

    /**
     * Returns the direction pointing the other way.
     *
     * @return the direction pointing the other way
     */
    public Direction opposite() {
        switch (this) {
            case UP:
                return DOWN;
            case DOWN:
                return UP;
            case LEFT:
                return RIGHT;
            default:
                return LEFT;
        }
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
    public static Direction between(Point from, Point to, int width, int height) {
        int dx = wrapDelta(to.x - from.x, width);
        int dy = wrapDelta(to.y - from.y, height);
        for (Direction d : values()) {
            if (d.dx == dx && d.dy == dy) {
                return d;
            }
        }
        return null;
    }

    /**
     * Turns a difference of {@code size - 1} (a wrap across the edge) into a step of 1.
     *
     * @param delta difference between two cells along one axis
     * @param size  board size along that axis
     * @return the difference, with a wrap counted as one step
     */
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
     * Checks whether a snake moving this way may turn to {@code next}.
     * Only a full reversal is refused, because it would drive the head into the body (bug B2).
     *
     * @param next the direction the player asked for
     * @return true unless {@code next} is the opposite of this direction
     */
    public boolean canTurnTo(Direction next) {
        return next != opposite();
    }
}
