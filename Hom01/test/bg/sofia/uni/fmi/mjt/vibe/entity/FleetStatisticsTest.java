package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FleetStatisticsTest {

    @Test
    public void testConstructorAllowsNullableStatistics() {
        FleetStatistics statistics = new FleetStatistics(0, null, null, null, 0.0);

        assertNull(statistics.mostCommonCapability(),
                "Expected most common capability to allow null");
        assertNull(statistics.mostDemandedCapability(),
                "Expected most demanded capability to allow null");
        assertNull(statistics.cheapestModelId(),
                "Expected cheapest model id to allow null");
        assertEquals(0.0, statistics.averageContextWindow(), 1e-10,
                "Expected zero average context window to be valid");
    }

    @Test
    public void testConstructorThrowsWithNegativeModelCountOrBlankCheapestId() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetStatistics(-1, null, null, null, 0.0),
                "Expected constructor to reject a negative model count");
        assertThrows(IllegalArgumentException.class,
                () -> new FleetStatistics(1, null, null, " ", 0.0),
                "Expected constructor to reject a blank cheapest model id");
    }

    @Test
    public void testConstructorThrowsWithInvalidAverageContextWindow() {
        assertThrows(IllegalArgumentException.class,
                () -> new FleetStatistics(0, null, null, null, -1.0),
                "Expected constructor to reject a negative average context window");
        assertThrows(IllegalArgumentException.class,
                () -> new FleetStatistics(0, null, null, null, Double.NaN),
                "Expected constructor to reject NaN average context window");
        assertThrows(IllegalArgumentException.class,
                () -> new FleetStatistics(0, null, null, null, Double.POSITIVE_INFINITY),
                "Expected constructor to reject an infinite average context window");
    }
}
