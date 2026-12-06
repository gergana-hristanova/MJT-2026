package bg.sofia.uni.fmi.mjt.carwash.controller;

public record WashSupplies(int waterLitres, int shampooMl, int waxMl) {

    public WashSupplies {
        if (waterLitres < 0) {
            throw new IllegalArgumentException("Water litres must not be negative");
        }

        if (shampooMl < 0) {
            throw new IllegalArgumentException("Shampoo ml must not be negative");
        }

        if (waxMl < 0) {
            throw new IllegalArgumentException("Wax ml must not be negative");
        }
    }
}
