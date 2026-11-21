package com.comp2042.view;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.Obstacle;
import com.comp2042.model.level.Level;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests for the text {@link GameView} shows under the board and before a level starts. */
class StatusTextTest {

    private static GameSession session(List<Level> levels) {
        Game game = new Game(20, 20, false, Difficulty.NORMAL);
        return new GameSession(game, new Obstacle(20, 20), new Random(1), levels);
    }

    @Test
    void classicShowsOnlyTheScore() {
        GameSession s = session(List.of(Level.CLASSIC));
        assertEquals("Score: 0", GameView.statusText(s));
        assertEquals("Press an arrow key", GameView.readyText(s));
    }

    @Test
    void campaignShowsTheLevelsProgress() {
        GameSession s = session(List.of(new Level("Box", 8, Set.of())));
        assertEquals("Score: 0   Box 0/8", GameView.statusText(s));
        assertEquals("Box - press an arrow key", GameView.readyText(s));
    }
}
