package com.comp2042.app;

/**
 * Entry point of the packaged jar.
 * <p>
 * When the jar's main class extends {@code Application}, Java refuses to start it from a
 * plain jar with "JavaFX runtime components are missing" (B14), even though JavaFX is
 * inside the jar. A main class that is not an Application avoids that check.
 */
public final class Launcher {

    /** Not used: only {@link #main} is called. */
    private Launcher() {
    }

    /**
     * Starts the game.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
