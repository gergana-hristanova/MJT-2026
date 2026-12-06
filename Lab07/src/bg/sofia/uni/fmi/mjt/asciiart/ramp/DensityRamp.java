package bg.sofia.uni.fmi.mjt.asciiart.ramp;

public class DensityRamp implements CharacterRamp {
    private static final int MAX_BRIGHTNESS = 255;
    private static final String RAMP = " .:-=+*#%@";

    private boolean inverted = false;

    public DensityRamp() {
    }

    public DensityRamp(boolean inverted) {
        this.inverted = inverted;
    }

    @Override
    public char charFor(int brightness) {
        if (brightness < 0 || brightness > MAX_BRIGHTNESS) {
            throw new IllegalArgumentException("Brightness must be in [0, 255]");
        }

        double value = inverted ? brightness : (MAX_BRIGHTNESS - brightness) * 1.0;
        int index = (int) Math.round((value / MAX_BRIGHTNESS * (RAMP.length() - 1)));

        return RAMP.charAt(index);
    }
}