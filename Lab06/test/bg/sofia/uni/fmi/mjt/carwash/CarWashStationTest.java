package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.InMemoryWashController;
import bg.sofia.uni.fmi.mjt.carwash.controller.WashController;
import bg.sofia.uni.fmi.mjt.carwash.controller.WashSupplies;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.BasicWashPackage;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CarWashStationTest {

    @Test
    public void addCreditIncreasesBalanceWithoutChangingHistory() {
        CarWashStation station = new CarWashStation(500, request -> true);

        station.addCredit(250);

        assertEquals(750, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> station.addCredit(0));
        assertThrows(IllegalArgumentException.class, () -> station.addCredit(-1));
        assertEquals(750, station.getCreditCents());
    }

    @Test
    public void acceptedWashIsChargedAndRecordedWithRealController() {
        InMemoryWashController controller = new InMemoryWashController(new WashSupplies(20, 20, 0));
        CarWashStation station = new CarWashStation(1200, controller);

        assertTrue(station.requestWash(car(), new BasicWashPackage()));
        assertEquals(600, station.getCreditCents());
        assertEquals(1, station.getAcceptedWashes().size());
        assertEquals(station.getAcceptedWashes(), controller.getAcceptedWashes());
        assertEquals(new WashSupplies(0, 0, 0), controller.getSupplies());
    }

    @Test
    public void eachAcceptedRequestIsRecordedEvenWhenRequestsAreEqual() {
        CarWashStation station = new CarWashStation(1200, request -> true);

        assertTrue(station.requestWash(car(), new BasicWashPackage()));
        assertTrue(station.requestWash(car(), new BasicWashPackage()));

        assertEquals(0, station.getCreditCents());
        assertEquals(2, station.getAcceptedWashes().size());
    }

    @Test
    public void unsupportedVehicleAndInsufficientCreditDoNotSubmit() {
        AtomicInteger submissions = new AtomicInteger();
        CarWashStation station = new CarWashStation(500, request -> {
            submissions.incrementAndGet();
            return true;
        });

        assertFalse(station.requestWash(car(), new BasicWashPackage()));
        assertEquals(0, submissions.get());
        assertEquals(500, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        CarWashStation stationWithEnoughCredit = new CarWashStation(2000, request -> {
            submissions.incrementAndGet();
            return true;
        });
        assertFalse(stationWithEnoughCredit.requestWash(
            new Vehicle("AB1234CD", VehicleType.VAN), new BasicWashPackage()));
        assertEquals(0, submissions.get());
        assertEquals(2000, stationWithEnoughCredit.getCreditCents());
        assertTrue(stationWithEnoughCredit.getAcceptedWashes().isEmpty());
    }

    @Test
    public void refusedRequestDoesNotChargeOrRecord() {
        CarWashStation station = new CarWashStation(1000, request -> false);

        assertFalse(station.requestWash(car(), new BasicWashPackage()));

        assertEquals(1000, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());
    }

    @Test
    public void controllerExceptionIsPropagatedWithoutChangingStationState() {
        AtomicBoolean failSubmission = new AtomicBoolean(false);
        WashController controller = request -> {
            if (failSubmission.get()) {
                throw new WashUnavailableException("offline");
            }
            return true;
        };
        CarWashStation station = new CarWashStation(1200, controller);

        assertTrue(station.requestWash(car(), new BasicWashPackage()));
        failSubmission.set(true);

        assertThrows(WashUnavailableException.class,
            () -> station.requestWash(car(), new BasicWashPackage()));
        assertEquals(600, station.getCreditCents());
        assertEquals(1, station.getAcceptedWashes().size());
    }

    @Test
    public void acceptedWashHistoryIsAnUnmodifiableSnapshot() {
        CarWashStation station = new CarWashStation(600, request -> true);

        assertTrue(station.requestWash(car(), new BasicWashPackage()));
        var history = station.getAcceptedWashes();
        assertThrows(UnsupportedOperationException.class, history::clear);
    }

    private Vehicle car() {
        return new Vehicle("AB1234CD", VehicleType.CAR);
    }
}
