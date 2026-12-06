package bg.sofia.uni.fmi.mjt.asciiart;

import java.awt.image.BufferedImage;

/**
 * Converts an image into ASCII art: a String with one text row per cell row,
 * rows separated by '\n', and no trailing newline.
 */
public interface AsciiArtConverter {

    /**
     * Converts the given image into ASCII art.
     *
     * @param image       the image to convert
     * @param outputWidth the desired output width, in characters
     * @return the ASCII art representation of the image
     * @throws IllegalArgumentException if image is null, or if outputWidth is not
     *                                  positive, or is greater than the image width
     */
    String convert(BufferedImage image, int outputWidth);
}