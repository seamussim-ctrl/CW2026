package com.comp2042.view;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link PixelFonts}.
 * Bug B17: the stylesheet loaded the pixel fonts with {@code @font-face url(...)}, which JavaFX
 * cannot follow when the project's folder name has a space in it (the URL holds "%20"), so the
 * menu fell back to the system font. The fonts are now loaded from the classpath in code.
 */
class PixelFontsTest {

    @Test
    void bothPixelFontsLoadFromTheClasspath() {
        List<String> families = PixelFonts.load();
        assertTrue(families.contains("SF Pixelate"), "loaded: " + families);
        assertTrue(families.contains("SF Pixelate Shaded"), "loaded: " + families);
    }
}
