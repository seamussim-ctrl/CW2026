package com.comp2042.app;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for how {@link ViewManager} sizes the menu in fullscreen.
 * Bug B15: the menu's hint line says "+/- fullscreen", but the menu ignored those keys,
 * so fullscreen only worked after a game had started. In fullscreen the 550 x 400 menu
 * is scaled up as far as it fits, keeping its shape.
 */
class MenuScaleTest {

    @ParameterizedTest
    @CsvSource({
            "550, 400, 1.0",     // a screen exactly the menu's size
            "1920, 1080, 2.7",   // height runs out first: 1080 / 400
            "2560, 1440, 3.6",   // 1440 / 400
            "1100, 1600, 2.0",   // a tall screen: width runs out first, 1100 / 550
    })
    void theMenuGrowsUntilOneSideFillsTheScreen(double width, double height, double expected) {
        assertEquals(expected, ViewManager.menuScale(width, height), 1e-9);
    }
}
