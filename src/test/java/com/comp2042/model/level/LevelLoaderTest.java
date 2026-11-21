package com.comp2042.model.level;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link LevelLoader}: a valid file, every kind of broken file, and the real level
 * files shipped with the game. Uses a 5x5 board, whose snake starts on (1..3, 2).
 */
class LevelLoaderTest {

    private static final int SIZE = 5;

    private static List<String> file(String... lines) {
        return new ArrayList<>(List.of(lines));
    }

    /** A valid 5x5 level with walls in two corners. */
    private static List<String> valid() {
        return file("Corners", "3",
                "#....",
                ".....",
                ".....",
                ".....",
                "....#");
    }

    private static String errorFor(List<String> lines) {
        return assertThrows(LevelFormatException.class, () -> LevelLoader.parse("test.txt", lines, SIZE)).getMessage();
    }

    @Test
    void validFileGivesNameTargetAndWalls() throws LevelFormatException {
        Level level = LevelLoader.parse("test.txt", valid(), SIZE);
        assertEquals("Corners", level.name());
        assertEquals(3, level.target());
        assertEquals(2, level.walls().size());
        assertTrue(level.walls().contains(new Point(0, 0)));
        assertTrue(level.walls().contains(new Point(4, 4)));
    }

    @Test
    void emptyFileIsRejected() {
        assertTrue(errorFor(file()).contains("needs a name"));
    }

    @Test
    void blankNameIsRejected() {
        List<String> lines = valid();
        lines.set(0, "   ");
        assertTrue(errorFor(lines).contains("no name"));
    }

    @Test
    void targetThatIsNotANumberIsRejected() {
        List<String> lines = valid();
        lines.set(1, "lots");
        assertTrue(errorFor(lines).contains("line 2"));
    }

    @Test
    void targetOfZeroIsRejected() {
        // 0 is the boundary: endless is only for the built-in Classic level, not for files
        List<String> lines = valid();
        lines.set(1, "0");
        assertTrue(errorFor(lines).contains("at least 1"));
    }

    @Test
    void tooFewRowsAreRejected() {
        List<String> lines = valid();
        lines.remove(lines.size() - 1);
        assertTrue(errorFor(lines).contains("expected 5 rows, found 4"));
    }

    @Test
    void tooManyRowsAreRejected() {
        List<String> lines = valid();
        lines.add(".....");
        assertTrue(errorFor(lines).contains("expected 5 rows, found 6"));
    }

    @Test
    void rowOfTheWrongLengthIsRejectedWithItsLineNumber() {
        List<String> lines = valid();
        lines.set(3, "......"); // grid row 2 is file line 4
        assertTrue(errorFor(lines).contains("line 4"));
    }

    @Test
    void unknownCharacterIsRejected() {
        List<String> lines = valid();
        lines.set(2, "..X..");
        String message = errorFor(lines);
        assertTrue(message.contains("'X'") && message.contains("column 3"));
    }

    @Test
    void wallOnTheSnakesStartIsRejected() {
        List<String> lines = valid();
        lines.set(4, ".#..."); // row 2: the cell in front of the head at (1,2)
        assertTrue(errorFor(lines).contains("starting cells"));
    }

    @Test
    void theShippedCampaignLoads() throws LevelFormatException {
        List<Level> campaign = LevelLoader.campaign(20);
        assertEquals(4, campaign.size());
        for (Level level : campaign) {
            assertFalse(level.isEndless());
            assertFalse(level.walls().isEmpty(), level.name() + " has walls");
        }
    }
}
