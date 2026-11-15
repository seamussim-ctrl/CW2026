package com.comp2042.controller;

import com.comp2042.model.Direction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Tests for how {@link GameController} turns keys into directions. */
class KeyMappingTest {

    @Test
    void arrowKeysMapToTheirDirection() {
        assertEquals(Direction.UP, GameController.directionFor(KeyCode.UP));
        assertEquals(Direction.DOWN, GameController.directionFor(KeyCode.DOWN));
        assertEquals(Direction.LEFT, GameController.directionFor(KeyCode.LEFT));
        assertEquals(Direction.RIGHT, GameController.directionFor(KeyCode.RIGHT));
    }

    @Test
    void otherKeysDoNotSteer() {
        assertNull(GameController.directionFor(KeyCode.W));
        assertNull(GameController.directionFor(KeyCode.SPACE));
        assertNull(GameController.directionFor(KeyCode.P));
    }
}
