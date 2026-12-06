package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Wool;

public class WoolProgram implements WashProgram<Wool> {
    private static final int WOOL_PROGRAM_TEMP = 40;

    @Override
    public int getTemperature() {
        return WOOL_PROGRAM_TEMP;
    }

    @Override
    public void wash(Wool garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Wool garment is null");
        }

        garment.markClean();
    }
}
