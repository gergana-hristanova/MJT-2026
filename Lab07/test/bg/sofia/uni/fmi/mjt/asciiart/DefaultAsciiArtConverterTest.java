package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DefaultAsciiArtConverterTest {
    private static final int OUTPUT_WIDTH = 5;

    @Test
    public void testConstructorRejectsNullDependencies() {
        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(null, new DensityRamp(), new PlainCellRenderer()));
        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(new LuminanceBrightness(), null, new PlainCellRenderer()));
        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(new LuminanceBrightness(), new DensityRamp(), null));
    }

    @Test
    public void testConvertRejectsInvalidImageAndWidth() {
        DefaultAsciiArtConverter converter = plainConverter();
        BufferedImage image = solidImage(0xFFFFFF);

        assertThrows(IllegalArgumentException.class, () -> converter.convert(null, OUTPUT_WIDTH));
        assertThrows(IllegalArgumentException.class, () -> converter.convert(image, 0));
        assertThrows(IllegalArgumentException.class, () -> converter.convert(image, -1));
        assertThrows(IllegalArgumentException.class, () -> converter.convert(image, 11));
    }

    @Test
    public void testConvertBlackImageProducesDenseCellsAndCorrectDimensions() {
        String result = plainConverter().convert(solidImage(0x000000), OUTPUT_WIDTH);

        assertEquals("@@@@@\n@@@@@", result);
        assertEquals(2, result.split("\n", -1).length);
        assertEquals(5, result.split("\n")[0].length());
        assertFalse(result.endsWith("\n"));
    }

    @Test
    public void testConvertWhiteImageProducesSpaces() {
        assertEquals("     \n     ", plainConverter().convert(solidImage(0xFFFFFF), OUTPUT_WIDTH));
    }

    @Test
    public void testConvertConstantBrightnessDoesNotDivideByZero() {
        assertEquals("=====\n=====", plainConverter().convert(solidImage(0x808080), OUTPUT_WIDTH));
    }

    @Test
    public void testConvertContrastStretchUsesFullRamp() {
        BufferedImage image = new BufferedImage(10, 4, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < image.getWidth(); x++) {
            int color = x < 2 ? 0x000000 : 0xFFFFFF;
            for (int y = 0; y < image.getHeight(); y++) {
                image.setRGB(x, y, color);
            }
        }

        String result = plainConverter().convert(image, OUTPUT_WIDTH);

        assertEquals(5, result.length());
        assertEquals('@', result.charAt(0));
        assertEquals(' ', result.charAt(4));
    }

    @Test
    public void testConvertColoredRowsHaveResetAndNoTrailingNewline() {
        DefaultAsciiArtConverter converter = new DefaultAsciiArtConverter(
                new LuminanceBrightness(), new DensityRamp(), new AnsiColorCellRenderer());

        String result = converter.convert(solidImage(0x123456), OUTPUT_WIDTH);

        assertTrue(result.startsWith("\u001B[38;2;18;52;86m"));
        assertTrue(result.contains("\u001B[0m\n"));
        assertTrue(result.endsWith("\u001B[0m"));
        assertFalse(result.endsWith("\n"));
    }

    private static DefaultAsciiArtConverter plainConverter() {
        return new DefaultAsciiArtConverter(
                new LuminanceBrightness(), new DensityRamp(), new PlainCellRenderer());
    }

    private static BufferedImage solidImage(int color) {
        BufferedImage image = new BufferedImage(10, 8, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 10; x++) {
                image.setRGB(x, y, color);
            }
        }
        return image;
    }
}
