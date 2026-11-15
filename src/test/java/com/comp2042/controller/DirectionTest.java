package com.comp2042.controller;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests for {@link GameController#isValidTurn(KeyCode, KeyCode)}.
 * Bug B2: pressing DOWN while moving UP was accepted, so the snake reversed into itself.
 */
class DirectionTest {

    /** Every pair of (pressed, current) arrow keys: only the exact opposite is rejected. */
    @ParameterizedTest(name = "{0} while moving {1} -> {2}")
    @CsvSource({
            "LEFT,  LEFT,  true", "LEFT,  RIGHT, false", "LEFT,  UP,    true", "LEFT,  DOWN,  true",
            "RIGHT, LEFT,  false", "RIGHT, RIGHT, true", "RIGHT, UP,    true", "RIGHT, DOWN,  true",
            "UP,    LEFT,  true", "UP,    RIGHT, true", "UP,    UP,    true", "UP,    DOWN,  false",
            "DOWN,  LEFT,  true", "DOWN,  RIGHT, true", "DOWN,  UP,    false", "DOWN,  DOWN,  true",
    })
    void onlyTheOppositeDirectionIsRejected(KeyCode pressed, KeyCode current, boolean valid) {
        assertEquals(valid, GameController.isValidTurn(pressed, current));
    }

    @Test
    void nonArrowKeysNeverTurnTheSnake() {
        assertFalse(GameController.isValidTurn(KeyCode.W, KeyCode.LEFT));
        assertFalse(GameController.isValidTurn(KeyCode.SPACE, KeyCode.UP));
    }
}
