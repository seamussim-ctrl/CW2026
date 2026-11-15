package com.comp2042.view;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for how {@link GameView} sizes snake sprites.
 * Bug B9: the sprite size used scale * scale while positions used scale, so in
 * fullscreen each sprite was bigger than its cell and overlapped its neighbours.
 */
class ScalingTest {

    /** Windowed (1), and fullscreen scales for a few screen sizes. */
    @ParameterizedTest
    @ValueSource(doubles = {1.0, 1.5, 2.16, 3.0})
    void spritesExactlyFillTheirCellAtAnyScale(double scale) {
        double multiplier = 20;
        double cellWidth = GameView.cellOrigin(6, multiplier, scale) - GameView.cellOrigin(5, multiplier, scale);
        assertEquals(cellWidth, GameView.spriteSize(multiplier, scale), 1e-9);
    }
}
