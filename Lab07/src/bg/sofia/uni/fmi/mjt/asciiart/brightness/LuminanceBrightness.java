package bg.sofia.uni.fmi.mjt.asciiart.brightness;

public class LuminanceBrightness implements BrightnessConverter {
    private static final int R_BIT_OFFSET = 16;
    private static final int G_BIT_OFFSET = 8;
    private static final int B_BIT_OFFSET = 0;

    private static final int BIT_MASK = 0x000000FF;

    private static final double R_WEIGHT = 0.299;
    private static final double G_WEIGHT = 0.587;
    private static final double B_WEIGHT = 0.114;

    private static final int MIN_BRIGHTNESS = 0;
    private static final int MAX_BRIGHTNESS = 255;

    public LuminanceBrightness() {
    }

    @Override
    public int brightness(int rgb) {
        int r = (rgb >> R_BIT_OFFSET) & BIT_MASK;
        int g = (rgb >> G_BIT_OFFSET) & BIT_MASK;
        int b = (rgb >> B_BIT_OFFSET) & BIT_MASK;
        // shifting b with 0 does nothing, but it's here for consistency

        long brightness = Math.round(R_WEIGHT * r + G_WEIGHT * g + B_WEIGHT * b);

        return Math.clamp((int) brightness, MIN_BRIGHTNESS, MAX_BRIGHTNESS);
    }
}
