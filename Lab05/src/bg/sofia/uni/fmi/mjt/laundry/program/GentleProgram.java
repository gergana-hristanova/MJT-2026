package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

public class GentleProgram implements WashProgram<Garment> {
    private static final int GENTLE_PROGRAM_TEMP = 30;

    @Override
    public int getTemperature() {
        return GENTLE_PROGRAM_TEMP;
    }

    @Override
    public void wash(Garment garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Garment is null");
        }

        garment.markClean();
    }
}
