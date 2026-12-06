package bg.sofia.uni.fmi.mjt.asciiart.brightness;

/**
 * Converts a packed RGB pixel into a single brightness value in the range [0, 255].
 */
public interface BrightnessConverter {

    /**
     * Computes the brightness of a single pixel.
     *
     * @param rgb a pixel packing red, green, and blue in its low 24 bits
     *            (as returned by BufferedImage.getRGB)
     * @return the brightness of the pixel, in the range [0, 255]
     */
    int brightness(int rgb);
}