package bg.sofia.uni.fmi.mjt.carwash.washpackage;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WashPackageTest {

    private static final Vehicle CAR = new Vehicle("AB1234CD", VehicleType.CAR);
    private static final Vehicle VAN = new Vehicle("AB1234CD", VehicleType.VAN);

    @Test
    public void basicPackageCreatesSpecifiedCarPlan() {
        WashPlan plan = new BasicWashPackage().createPlan(CAR);

        assertEquals(new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO, WashStep.RINSE)), plan);
        assertThrows(UnsupportedVehicleException.class, () -> new BasicWashPackage().createPlan(VAN));
    }

    @Test
    public void premiumPackageCreatesSpecifiedCarPlan() {
        WashPlan plan = new PremiumWashPackage().createPlan(CAR);

        assertEquals(new WashPlan("Premium", 1000, List.of(
            WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE, WashStep.WAX, WashStep.DRY)), plan);
        assertThrows(UnsupportedVehicleException.class, () -> new PremiumWashPackage().createPlan(VAN));
    }

    @Test
    public void vanPackageCreatesIndependentSpecifiedVanPlans() {
        VanWashPackage washPackage = new VanWashPackage();
        WashPlan firstPlan = washPackage.createPlan(VAN);
        WashPlan secondPlan = washPackage.createPlan(VAN);

        WashPlan expectedPlan = new WashPlan("Van", 1500, List.of(
            WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE, WashStep.DRY));
        assertEquals(expectedPlan, firstPlan);
        assertEquals(expectedPlan, secondPlan);
        assertThrows(UnsupportedVehicleException.class, () -> washPackage.createPlan(CAR));
    }

    @Test
    public void packagesRejectNullVehicle() {
        assertThrows(IllegalArgumentException.class, () -> new BasicWashPackage().createPlan(null));
        assertThrows(IllegalArgumentException.class, () -> new PremiumWashPackage().createPlan(null));
        assertThrows(IllegalArgumentException.class, () -> new VanWashPackage().createPlan(null));
    }
}
