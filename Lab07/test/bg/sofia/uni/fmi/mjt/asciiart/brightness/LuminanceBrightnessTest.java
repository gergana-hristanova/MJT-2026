package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LuminanceBrightnessTest {
    private final LuminanceBrightness converter = new LuminanceBrightness();

    @Test
    public void testBlackPixelHasZeroBrightness() {
        assertEquals(0, converter.brightness(0x000000));
    }

    @Test
    public void testWhitePixelHasMaximumBrightness() {
        assertEquals(255, converter.brightness(0xFFFFFF));
    }

    @Test
    public void testPrimaryColorsUseLuminanceWeights() {
        assertEquals(76, converter.brightness(0xFF0000));
        assertEquals(150, converter.brightness(0x00FF00));
        assertEquals(29, converter.brightness(0x0000FF));
    }

    @Test
    public void testMixedColorBrightnessIsRounded() {
        assertEquals(141, converter.brightness(0x6496C8));
    }
}
