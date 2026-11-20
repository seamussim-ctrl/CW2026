package com.comp2042.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Decision table for {@link GameState#isFinished()}: only OVER and WON end a round. */
class GameStateTest {

    @ParameterizedTest
    @CsvSource({"READY, false", "RUNNING, false", "PAUSED, false", "OVER, true", "WON, true"})
    void onlyOverAndWonAreFinished(GameState state, boolean finished) {
        assertEquals(finished, state.isFinished());
    }
}
