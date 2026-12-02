package com.comp2042.view;

import javafx.scene.media.AudioClip;

import java.net.URL;

/**
 * Plays the game's sounds with JavaFX {@link AudioClip}s loaded from the classpath.
 * <p>
 * The original code kept a {@code coinSoundPath} file path and never played it (B12); a
 * plain file path would also not work once the game is packaged in a jar. A sound that cannot
 * be loaded (missing file, no audio device) leaves the game silent instead of crashing it.
 */
public class ClipSounds implements Sounds {

    private static final String COIN = "/resources/views/res/coinSound.wav";

    private final AudioClip coinClip = load(COIN);
    private boolean muted = false;

    /**
     * Loads the sounds; sound starts switched on. The coin clip is played once silently, because
     * the first play of an AudioClip starts the audio system and froze the game on the first coin.
     */
    public ClipSounds() {
        if (coinClip != null) {
            coinClip.play(0);
        }
    }

    /**
     * Loads a sound from the classpath.
     *
     * @param resource the sound's path on the classpath
     * @return the clip, or null if it cannot be loaded (the game then plays without it)
     */
    private static AudioClip load(String resource) {
        URL url = ClipSounds.class.getResource(resource);
        if (url == null) {
            System.err.println("Sound not found: " + resource);
            return null;
        }
        try {
            return new AudioClip(url.toExternalForm());
        } catch (RuntimeException e) {
            System.err.println("Sound could not be loaded, playing without it: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void coin() {
        if (!muted && coinClip != null) {
            coinClip.play();
        }
    }

    @Override
    public boolean toggleMute() {
        muted = !muted;
        return muted;
    }

    @Override
    public boolean isMuted() {
        return muted;
    }
}
