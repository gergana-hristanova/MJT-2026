package bg.sofia.uni.fmi.mjt.asciiart.ramp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DensityRampTest {
    @Test
    public void testDefaultRampMapsBrightnessEndpoints() {
        DensityRamp ramp = new DensityRamp();

        assertEquals('@', ramp.charFor(0));
        assertEquals(' ', ramp.charFor(255));
    }

    @Test
    public void testDefaultRampMapsMiddleBrightness() {
        assertEquals('=', new DensityRamp().charFor(128));
    }

    @Test
    public void testInvertedRampReversesEndpoints() {
        DensityRamp ramp = new DensityRamp(true);

        assertEquals(' ', ramp.charFor(0));
        assertEquals('@', ramp.charFor(255));
    }

    @Test
    public void testBrightnessOutsideRangeThrows() {
        DensityRamp ramp = new DensityRamp();

        assertThrows(IllegalArgumentException.class, () -> ramp.charFor(-1));
        assertThrows(IllegalArgumentException.class, () -> ramp.charFor(256));
    }
}
