package bg.sofia.uni.fmi.mjt.carwash.vehicle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VehicleTest {

    @Test
    public void testConstructorCreatesValidVehicle() {
        Vehicle v = new Vehicle("AB1234CD", VehicleType.CAR);

        assertEquals("AB1234CD", v.registrationNumber(),
                "If registration number is valid, create valid vehicle");
        assertEquals(VehicleType.CAR, v.type(),
                "If vehicle type is valid, create valid vehicle");
    }

    @Test
    public void testConstructorThrowsWhenRegNumberIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(
                        null,
                        VehicleType.CAR),
                "If registration number is null, throw IllegalArgumentException");
    }

    @Test
    public void testConstructorThrowsWhenRegNumberIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(
                        "  ",
                        VehicleType.CAR),
                "If registration number is blank, throw IllegalArgumentException");
    }

    @Test
    public void testConstructorThrowsWhenVehicleTypeIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle(
                        "AB1234CD",
                        null),
                "If vehicle type is null, throw IllegalArgumentException");
    }
}
