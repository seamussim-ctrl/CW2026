package com.comp2042.controller;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the fullscreen keys in {@link GameController}.
 * Bug B10: only KeyCode.PLUS switched to fullscreen, but the "+/=" key on most
 * keyboards sends EQUALS and the number pad sends ADD, so fullscreen was unreachable.
 */
class ZoomKeyTest {

    @ParameterizedTest
    @EnumSource(value = KeyCode.class, names = {"PLUS", "EQUALS", "ADD"})
    void everyPlusKeySwitchesToFullscreen(KeyCode code) {
        assertTrue(GameController.isZoomInKey(code));
    }

    @ParameterizedTest
    @EnumSource(value = KeyCode.class, names = {"MINUS", "SUBTRACT"})
    void everyMinusKeySwitchesBackToTheWindow(KeyCode code) {
        assertTrue(GameController.isZoomOutKey(code));
    }

    @Test
    void otherKeysDoNotChangeTheWindow() {
        assertFalse(GameController.isZoomInKey(KeyCode.LEFT));
        assertFalse(GameController.isZoomOutKey(KeyCode.P));
    }
}
