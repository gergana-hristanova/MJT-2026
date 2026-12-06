package bg.sofia.uni.fmi.mjt.carwash.controller;

import bg.sofia.uni.fmi.mjt.carwash.WashRequest;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;

import java.util.ArrayList;
import java.util.List;

public class InMemoryWashController implements WashController {

    private WashSupplies supplies;
    private boolean operational = true;

    private final List<WashRequest> acceptedWashes = new ArrayList<>();

    public InMemoryWashController(WashSupplies initialSupplies) {
        if (initialSupplies == null) {
            throw new IllegalArgumentException("Initial supplies must not be null");
        }

        supplies = initialSupplies;
    }

    @Override
    public boolean submit(WashRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null");
        }

        if (!operational) {
            throw new WashUnavailableException("Controller is not operational");
        }

        long waterRequired = 0;
        long shampooRequired = 0;
        long waxRequired = 0;
        for (WashStep step : request.plan().steps()) {
            waterRequired += step.getWaterLitres();
            shampooRequired += step.getShampooMl();
            waxRequired += step.getWaxMl();
        }

        if (waterRequired > supplies.waterLitres() || shampooRequired > supplies.shampooMl()
            || waxRequired > supplies.waxMl()) {
            return false;
        }

        supplies = new WashSupplies(
            supplies.waterLitres() - (int) waterRequired,
            supplies.shampooMl() - (int) shampooRequired,
            supplies.waxMl() - (int) waxRequired);
        acceptedWashes.add(request);
        return true;
    }

    public void refill(WashSupplies additionalSupplies) {
        if (additionalSupplies == null) {
            throw new IllegalArgumentException("Additional supplies must not be null");
        }

        supplies = new WashSupplies(
            Math.addExact(supplies.waterLitres(), additionalSupplies.waterLitres()),
            Math.addExact(supplies.shampooMl(), additionalSupplies.shampooMl()),
            Math.addExact(supplies.waxMl(), additionalSupplies.waxMl()));
    }

    public void setOperational(boolean operational) {
        this.operational = operational;
    }

    public WashSupplies getSupplies() {
        return supplies;
    }

    public List<WashRequest> getAcceptedWashes() {
        return List.copyOf(acceptedWashes);
    }

}
