package bg.sofia.uni.fmi.mjt.asciiart.ramp;

/**
 * Maps a brightness value to a character from a fixed ramp of symbols,
 * ordered from the lightest to the darkest.
 */
public interface CharacterRamp {

    /**
     * Maps a brightness value to a ramp character.
     *
     * @param brightness a brightness value in the range [0, 255]
     * @return the ramp character for the given brightness
     * @throws IllegalArgumentException if brightness is outside [0, 255]
     */
    char charFor(int brightness);
}