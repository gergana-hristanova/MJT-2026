package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Cotton;

public class CottonProgram implements WashProgram<Cotton> {
    private static final int COTTON_PROGRAM_TEMP = 90;

    @Override
    public int getTemperature() {
        return COTTON_PROGRAM_TEMP;
    }

    @Override
    public void wash(Cotton garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Cotton garment is null");
        }

        garment.markClean();
    }
}
