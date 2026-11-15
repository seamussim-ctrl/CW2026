package com.comp2042.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Tests for {@link Direction}.
 * Bug B2: pressing DOWN while moving UP was accepted, so the snake reversed into itself.
 */
class DirectionTest {

    /** Every pair of (current, next) directions: only the exact opposite is refused. */
    @ParameterizedTest(name = "moving {0}, pressing {1} -> {2}")
    @CsvSource({
            "LEFT,  LEFT,  true", "RIGHT, LEFT,  false", "UP,    LEFT,  true", "DOWN,  LEFT,  true",
            "LEFT,  RIGHT, false", "RIGHT, RIGHT, true", "UP,    RIGHT, true", "DOWN,  RIGHT, true",
            "LEFT,  UP,    true", "RIGHT, UP,    true", "UP,    UP,    true", "DOWN,  UP,    false",
            "LEFT,  DOWN,  true", "RIGHT, DOWN,  true", "UP,    DOWN,  false", "DOWN,  DOWN,  true",
    })
    void onlyTheOppositeDirectionIsRefused(Direction current, Direction next, boolean allowed) {
        assertEquals(allowed, current.canTurnTo(next));
    }

    @ParameterizedTest
    @EnumSource(Direction.class)
    void oppositeOfTheOppositeIsTheSameDirection(Direction d) {
        assertEquals(d, d.opposite().opposite());
        assertNotEquals(d, d.opposite());
    }

    @ParameterizedTest
    @EnumSource(Direction.class)
    void oppositeStepsCancelOut(Direction d) {
        assertEquals(0, d.dx() + d.opposite().dx());
        assertEquals(0, d.dy() + d.opposite().dy());
    }

    @Test
    void stepsMatchTheScreenAxes() {
        // y grows downwards on the canvas, so UP is -1
        assertEquals(-1, Direction.UP.dy());
        assertEquals(1, Direction.DOWN.dy());
        assertEquals(-1, Direction.LEFT.dx());
        assertEquals(1, Direction.RIGHT.dx());
    }
}
