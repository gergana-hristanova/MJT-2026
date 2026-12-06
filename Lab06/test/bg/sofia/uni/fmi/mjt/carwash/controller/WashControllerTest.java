package bg.sofia.uni.fmi.mjt.carwash.controller;

import bg.sofia.uni.fmi.mjt.carwash.WashRequest;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WashControllerTest {

    @Test
    public void submitConsumesSuppliesForEveryStepAndRecordsAcceptedRequest() {
        InMemoryWashController controller = new InMemoryWashController(new WashSupplies(30, 50, 20));
        WashRequest request = request(WashStep.SHAMPOO, WashStep.SHAMPOO, WashStep.WAX, WashStep.RINSE);

        assertTrue(controller.submit(request));
        assertEquals(new WashSupplies(5, 10, 10), controller.getSupplies());
        assertEquals(List.of(request), controller.getAcceptedWashes());
    }

    @Test
    public void submitDoesNotConsumeSuppliesOrRecordRequestWhenPlanCannotBeCovered() {
        InMemoryWashController controller = new InMemoryWashController(new WashSupplies(12, 20, 0));
        WashRequest request = request(WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE);

        assertFalse(controller.submit(request));
        assertEquals(new WashSupplies(12, 20, 0), controller.getSupplies());
        assertTrue(controller.getAcceptedWashes().isEmpty());
    }

    @Test
    public void submitThrowsWhenControllerIsOfflineWithoutChangingState() {
        InMemoryWashController controller = new InMemoryWashController(new WashSupplies(20, 20, 0));
        controller.setOperational(false);

        assertThrows(WashUnavailableException.class, () -> controller.submit(request(WashStep.SHAMPOO)));
        assertEquals(new WashSupplies(20, 20, 0), controller.getSupplies());
        assertTrue(controller.getAcceptedWashes().isEmpty());
    }

    @Test
    public void submitRejectsNullRequestBeforeCheckingOperationalStatus() {
        InMemoryWashController controller = new InMemoryWashController(new WashSupplies(0, 0, 0));
        controller.setOperational(false);

        assertThrows(IllegalArgumentException.class, () -> controller.submit(null));
    }

    @Test
    public void refillAddsSuppliesAndSnapshotsCannotBeModified() {
        InMemoryWashController controller = new InMemoryWashController(new WashSupplies(1, 2, 3));
        controller.setOperational(false);

        controller.refill(new WashSupplies(4, 5, 6));

        assertEquals(new WashSupplies(5, 7, 9), controller.getSupplies());
        assertThrows(WashUnavailableException.class, () -> controller.submit(request(WashStep.DRY)));
        assertThrows(UnsupportedOperationException.class,
            () -> controller.getAcceptedWashes().add(request(WashStep.DRY)));
        assertThrows(IllegalArgumentException.class, () -> controller.refill(null));
    }

    private WashRequest request(WashStep... steps) {
        return new WashRequest(new Vehicle("AB1234CD", VehicleType.CAR),
            new WashPlan("Test", 100, List.of(steps)));
    }
}
