package com.comp2042.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for {@link HighScores}, each in its own temporary folder. */
class HighScoresTest {

    @TempDir
    Path dir;

    private Path file() {
        return dir.resolve("scores").resolve("highscores.properties");
    }

    @Test
    void noFileMeansNoBestScores() {
        assertEquals(0, new HighScores(file()).best("NORMAL.classic"));
    }

    @Test
    void aBetterScoreIsSavedAndLoadedNextTime() {
        HighScores scores = new HighScores(file());
        assertTrue(scores.submit("NORMAL.classic", 40));
        assertEquals(40, new HighScores(file()).best("NORMAL.classic"));
    }

    @Test
    void equalOrLowerScoresAreNotANewBest() {
        HighScores scores = new HighScores(file());
        scores.submit("HARD.level1", 40);
        assertFalse(scores.submit("HARD.level1", 40));
        assertFalse(scores.submit("HARD.level1", 39));
        assertTrue(scores.submit("HARD.level1", 41));
    }

    @Test
    void zeroIsNeverABest() {
        assertFalse(new HighScores(file()).submit("EASY.classic", 0));
    }

    @Test
    void eachKindOfGameHasItsOwnBest() {
        HighScores scores = new HighScores(file());
        scores.submit("EASY.classic", 10);
        scores.submit("HARD.classic", 20);
        assertEquals(10, scores.best("EASY.classic"));
        assertEquals(20, scores.best("HARD.classic"));
    }

    @Test
    void aDamagedValueCountsAsNoBest() throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), "NORMAL.classic=lots\nHARD.classic=-5\n");
        HighScores scores = new HighScores(file());
        assertEquals(0, scores.best("NORMAL.classic"));
        assertEquals(0, scores.best("HARD.classic"));
        assertTrue(scores.submit("NORMAL.classic", 5));
    }

    @Test
    void aFileThatCannotBeWrittenDoesNotCrashTheGame() throws IOException {
        // a folder where the file should be: saving fails, the score is still kept in memory
        Files.createDirectories(file());
        HighScores scores = new HighScores(file());
        assertTrue(scores.submit("NORMAL.classic", 30));
        assertEquals(30, scores.best("NORMAL.classic"));
    }
}
