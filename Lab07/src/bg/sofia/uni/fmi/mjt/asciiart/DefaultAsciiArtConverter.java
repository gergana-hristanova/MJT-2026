package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;

import java.awt.image.BufferedImage;

public class DefaultAsciiArtConverter implements AsciiArtConverter {
    private static final int R_BIT_OFFSET = 16;
    private static final int G_BIT_OFFSET = 8;
    private static final int B_BIT_OFFSET = 0;

    private static final int BIT_MASK = 0x000000FF;

    private static final int MAX_BRIGHTNESS = 255;

    private static final int ASPECT_CORRECTION = 2;

    private final BrightnessConverter brightnessConverter;
    private final CharacterRamp ramp;
    private final CellRenderer renderer;

    public DefaultAsciiArtConverter(BrightnessConverter brightnessConverter,
                                    CharacterRamp ramp,
                                    CellRenderer renderer) {
        if (brightnessConverter == null) {
            throw new IllegalArgumentException("BrightnessConverter cannot be null");
        }

        if (ramp == null) {
            throw new IllegalArgumentException("Ramp cannot be null");
        }

        if (renderer == null) {
            throw new IllegalArgumentException("CellRenderer cannot be null");
        }

        this.brightnessConverter = brightnessConverter;
        this.ramp = ramp;
        this.renderer = renderer;
    }

    @Override
    public String convert(BufferedImage image, int outputWidth) {
        validateConvertInput(image, outputWidth);

        int cellWidth = image.getWidth() / outputWidth;
        int cellHeight = cellWidth * ASPECT_CORRECTION;
        int cellCols = image.getWidth() / cellWidth;
        int cellRows = image.getHeight() / cellHeight;

        int[][] cellsRGB = new int[cellRows][cellCols];
        int[][] cellsBrightness = new int[cellRows][cellCols];

        int[] brightnessBounds = findMinAndMaxBrightness(image,
                cellRows, cellCols, cellHeight, cellWidth,
                cellsRGB, cellsBrightness);

        StringBuilder output = new StringBuilder();

        renderCells(image,
                cellRows, cellHeight, cellCols, cellWidth,
                cellsRGB, cellsBrightness,
                brightnessBounds[0], brightnessBounds[1],
                output);

        return output.toString();
    }

    private void renderCells(BufferedImage image,
                             int cellRows, int cellHeight, int cellCols, int cellWidth,
                             int[][] cellsRGB, int[][] cellsBrightness,
                             int minBrightness, int maxBrightness,
                             StringBuilder output) {
        for (int row = 0; row < cellRows; row++) {
            for (int col = 0; col < cellCols; col++) {
                int brightness = stretchBrightness(cellsBrightness[row][col], minBrightness, maxBrightness);
                char symbol = ramp.charFor(brightness);
                renderer.appendCell(output, symbol, cellsRGB[row][col]);
            }
            renderer.endRow(output);
            if (row < cellRows - 1) {
                output.append('\n');
            }
        }
    }

    private int stretchBrightness(int brightness, int minBrightness, int maxBrightness) {
        if (minBrightness == maxBrightness) {
            return brightness;
        }

        return (brightness - minBrightness) * MAX_BRIGHTNESS / (maxBrightness - minBrightness);
    }

    private int[] findMinAndMaxBrightness(BufferedImage image,
                                          int cellRows, int cellCols, int cellHeight, int cellWidth,
                                          int[][] cellRgb, int[][] cellBrightness) {
        int minBrightness = Integer.MAX_VALUE;
        int maxBrightness = Integer.MIN_VALUE;

        for (int row = 0; row < cellRows; row++) {
            for (int col = 0; col < cellCols; col++) {
                int avgRgb = averageCellRGB(image, row * cellHeight, cellHeight, col * cellWidth, cellWidth);
                int brightness = brightnessConverter.brightness(avgRgb);

                cellRgb[row][col] = avgRgb;
                cellBrightness[row][col] = brightness;

                minBrightness = Math.min(minBrightness, brightness);
                maxBrightness = Math.max(maxBrightness, brightness);
            }
        }

        return new int[] {minBrightness, maxBrightness};
    }

    private static int averageCellRGB(BufferedImage image,
                                      int startY, int cellHeight,
                                      int startX, int cellWidth) {
        int totalR = 0;
        int totalG = 0;
        int totalB = 0;
        int pixelsCount = cellWidth * cellHeight;

        for (int y = startY; y < startY + cellHeight; y++) {
            for (int x = startX; x < startX + cellWidth; x++) {
                int rgb = image.getRGB(x, y);

                totalR += (rgb >> R_BIT_OFFSET) & BIT_MASK;
                totalG += (rgb >> G_BIT_OFFSET) & BIT_MASK;
                totalB += (rgb >> B_BIT_OFFSET) & BIT_MASK;
            }
        }

        int avgR = totalR / pixelsCount;
        int avgG = totalG / pixelsCount;
        int avgB = totalB / pixelsCount;

        return ((avgR & BIT_MASK) << R_BIT_OFFSET)
                | ((avgG & BIT_MASK) << G_BIT_OFFSET)
                | ((avgB & BIT_MASK) << B_BIT_OFFSET);
    }

    private void validateConvertInput(BufferedImage image, int outputWidth) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }

        if (outputWidth <= 0) {
            throw new IllegalArgumentException("OutputWidth must be positive");
        }

        if (outputWidth > image.getWidth()) {
            throw new IllegalArgumentException("OutputWidth must be less than image width");
        }
    }
}
