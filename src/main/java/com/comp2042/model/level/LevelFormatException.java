package com.comp2042.model.level;

/**
 * A level file could not be read: missing, wrong size, or an unknown character. The message
 * names the file and line, so a broken level is easy to fix.
 * <p>
 * Checked on purpose: whoever loads levels has to decide what to do when one is broken.
 */
public class LevelFormatException extends Exception {

    /**
     * Creates the exception.
     *
     * @param message what is wrong and where
     */
    public LevelFormatException(String message) {
        super(message);
    }
}
