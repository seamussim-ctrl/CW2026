package com.comp2042.model.level;

import java.awt.Point;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reads levels from text files in {@code resources/levels}, so new levels are added by
 * writing a file, not by changing code.
 * <p>
 * A level file is: the level's name on line 1, the coin target on line 2, then one line per
 * row of the board, {@code #} for a wall and {@code .} for an empty cell. {@code levels.txt}
 * lists the level files in the order they are played.
 * <pre>
 * Box
 * 8
 * ####################
 * #..................#
 * ...
 * </pre>
 */
public final class LevelLoader {

    /** Folder of the level files on the classpath. */
    static final String FOLDER = "/resources/levels/";
    /** The file listing the campaign's level files in order. */
    static final String INDEX = "levels.txt";

    private static final char WALL = '#';
    private static final char FLOOR = '.';
    private static final int HEADER_LINES = 2;

    /** Not used: every method is static. */
    private LevelLoader() {
    }

    /**
     * Loads every level listed in {@code levels.txt}, in order.
     *
     * @param size the board's width and height in cells
     * @return the campaign's levels
     * @throws LevelFormatException if the index or any level file is missing or invalid
     */
    public static List<Level> campaign(int size) throws LevelFormatException {
        List<Level> levels = new ArrayList<>();
        for (String file : readResource(INDEX)) {
            if (!file.isBlank()) {
                levels.add(parse(file.trim(), readResource(file.trim()), size));
            }
        }
        if (levels.isEmpty()) {
            throw new LevelFormatException(INDEX + " lists no levels");
        }
        return levels;
    }

    /**
     * Turns the lines of a level file into a level, checking everything about it.
     *
     * @param file  the file's name, used in error messages
     * @param lines the file's lines
     * @param size  the board's width and height in cells
     * @return the level
     * @throws LevelFormatException if the file is not a valid level for this board
     */
    static Level parse(String file, List<String> lines, int size) throws LevelFormatException {
        if (lines.size() < HEADER_LINES) {
            throw new LevelFormatException(file + ": needs a name and a target before the grid");
        }
        String name = lines.get(0).trim();
        if (name.isEmpty()) {
            throw new LevelFormatException(file + " line 1: the level has no name");
        }
        int target;
        try {
            target = Integer.parseInt(lines.get(1).trim());
        } catch (NumberFormatException e) {
            throw new LevelFormatException(file + " line 2: target '" + lines.get(1) + "' is not a number");
        }
        if (target < 1) {
            throw new LevelFormatException(file + " line 2: target must be at least 1, got " + target);
        }

        List<String> rows = lines.subList(HEADER_LINES, lines.size());
        if (rows.size() != size) {
            throw new LevelFormatException(file + ": expected " + size + " rows, found " + rows.size());
        }

        Set<Point> walls = new HashSet<>();
        for (int y = 0; y < size; y++) {
            String row = rows.get(y);
            int lineNumber = y + HEADER_LINES + 1;
            if (row.length() != size) {
                throw new LevelFormatException(file + " line " + lineNumber + ": expected " + size
                        + " cells, found " + row.length());
            }
            for (int x = 0; x < size; x++) {
                char c = row.charAt(x);
                if (c == WALL) {
                    walls.add(new Point(x, y));
                } else if (c != FLOOR) {
                    throw new LevelFormatException(file + " line " + lineNumber + ": unknown cell '" + c
                            + "' at column " + (x + 1) + " (use # or .)");
                }
            }
        }
        checkStartIsFree(file, walls, size);
        return new Level(name, target, walls);
    }

    /**
     * The snake starts in the middle facing left (head, one body part, and the cell it moves
     * into first), so those cells must not be walls or the level is lost before it starts.
     *
     * @param file  the file's name, for the error message
     * @param walls the level's walls
     * @param size  the board's width and height
     * @throws LevelFormatException if a wall is on a starting cell
     */
    private static void checkStartIsFree(String file, Set<Point> walls, int size) throws LevelFormatException {
        int x = size / 2;
        int y = size / 2;
        for (Point p : List.of(new Point(x - 1, y), new Point(x, y), new Point(x + 1, y))) {
            if (walls.contains(p)) {
                throw new LevelFormatException(file + ": wall at (" + p.x + "," + p.y
                        + ") is on the snake's starting cells");
            }
        }
    }

    /**
     * Reads a text file from the levels folder, line by line.
     *
     * @param file the file's name in the levels folder
     * @return its lines
     * @throws LevelFormatException if the file is missing or cannot be read
     */
    private static List<String> readResource(String file) throws LevelFormatException {
        InputStream in = LevelLoader.class.getResourceAsStream(FOLDER + file);
        if (in == null) {
            throw new LevelFormatException(file + ": file not found in " + FOLDER);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        } catch (IOException e) {
            throw new LevelFormatException(file + ": could not be read (" + e.getMessage() + ")");
        }
    }
}
