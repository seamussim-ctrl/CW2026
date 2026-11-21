package com.comp2042.model.level;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for {@link Level}: targets, the endless Classic level, and copied walls. */
class LevelTest {

    @Test
    void levelIsCompleteFromItsTargetOn() {
        Level level = new Level("Test", 3, Set.of());
        assertFalse(level.isComplete(2));
        assertTrue(level.isComplete(3));
        assertTrue(level.isComplete(4));
    }

    @Test
    void classicNeverCompletes() {
        assertTrue(Level.CLASSIC.isEndless());
        assertFalse(Level.CLASSIC.isComplete(1000));
        assertTrue(Level.CLASSIC.walls().isEmpty());
    }

    @Test
    void negativeTargetIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Level("Bad", -1, Set.of()));
    }

    @Test
    void changingTheCallersWallsDoesNotChangeTheLevel() {
        Set<Point> walls = new HashSet<>(Set.of(new Point(1, 1)));
        Level level = new Level("Test", 1, walls);
        walls.add(new Point(2, 2));
        assertEquals(1, level.walls().size());
    }
}
