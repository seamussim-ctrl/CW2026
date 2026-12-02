package com.comp2042.view;

import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads the game's pixel fonts so the stylesheet can use them by family name.
 * <p>
 * They used to be loaded by {@code @font-face} in {@code styling.css}. JavaFX turns that into a
 * file URL, and when the project's folder has a space in its name the URL holds "%20" and the
 * font is not found, so every label fell back to the system font (B17). Reading the font files
 * as classpath streams works wherever the project or the jar is.
 */
public final class PixelFonts {

    /** The font files, inside the resources folder. */
    private static final String[] FILES = {
            "/resources/views/res/SFPixelate.ttf",
            "/resources/views/res/SFPixelateShaded-Bold.ttf",
    };

    private PixelFonts() {
    }

    /**
     * Loads both pixel fonts. Call it once before the first window is shown.
     *
     * @return the family names that were loaded, e.g. "SF Pixelate"
     */
    public static List<String> load() {
        List<String> families = new ArrayList<>();
        for (String file : FILES) {
            try (InputStream in = PixelFonts.class.getResourceAsStream(file)) {
                if (in == null) {
                    throw new IllegalStateException("missing font " + file);
                }
                Font font = Font.loadFont(in, 12);
                if (font != null) {
                    families.add(font.getFamily());
                }
            } catch (IOException exception) {
                throw new UncheckedIOException("could not read font " + file, exception);
            }
        }
        return families;
    }
}
