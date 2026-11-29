package com.comp2042.model;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * The best score for each kind of game (difficulty and level choice), kept in a small
 * properties file so it survives closing the game.
 * <p>
 * The file's location is passed in rather than hard-coded, so tests use a temporary folder
 * and the game uses the player's home folder ({@link #inUserHome()}). A missing or damaged
 * file just means no best scores yet, and a file that cannot be written only loses the
 * saving: the game never crashes over its high scores.
 */
public class HighScores {

    /** Folder in the player's home folder that holds the scores file. */
    static final String FOLDER = ".snake-cw2026";
    static final String FILE = "highscores.properties";

    private final Path file;
    private final Properties scores = new Properties();

    /**
     * Loads the scores saved in a file, if there are any.
     *
     * @param file where the scores are kept
     */
    public HighScores(Path file) {
        this.file = file;
        load();
    }

    /**
     * Returns the scores kept in {@code <home>/.snake-cw2026/highscores.properties}.
     *
     * @return the scores kept in {@code <home>/.snake-cw2026/highscores.properties}
     */
    public static HighScores inUserHome() {
        return new HighScores(Paths.get(System.getProperty("user.home"), FOLDER, FILE));
    }

    /** Reads the file into memory; a missing or damaged file leaves no scores. */
    private void load() {
        if (!Files.isRegularFile(file)) {
            return;
        }
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            scores.load(in);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("High scores could not be read, starting fresh: " + e.getMessage());
            scores.clear();
        }
    }

    /**
     * Returns the best score for a kind of game.
     *
     * @param key which kind of game, from {@link GameSettings#scoreKey()}
     * @return the best score for it, 0 if none (or if the saved value is not a number)
     */
    public int best(String key) {
        try {
            return Math.max(0, Integer.parseInt(scores.getProperty(key, "0").trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Records a finished game's score, saving it if it beats the best.
     *
     * @param key   which kind of game
     * @param score the game's score
     * @return true if it is a new best (a score of 0 never is)
     */
    public boolean submit(String key, int score) {
        if (score <= best(key)) {
            return false;
        }
        scores.setProperty(key, Integer.toString(score));
        save();
        return true;
    }

    /** Writes the scores to the file; a failure is reported but not thrown. */
    private void save() {
        try {
            Files.createDirectories(file.getParent());
            try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                scores.store(out, "Snake best scores");
            }
        } catch (IOException e) {
            System.err.println("High scores could not be saved: " + e.getMessage());
        }
    }
}
