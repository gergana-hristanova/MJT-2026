package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ModelTest {
    private final Set<Capability> capabilities = Set.of(Capability.CODING, Capability.REASONING);
    private final Model model = createModel(
            "atlas",
            capabilities,
            new BigDecimal("1.5"),
            500,
            100000,
            0.9,
            2);

    @Test
    public void testConstructorThrowsWithInvalidIdOrCapabilities() {
        assertThrows(IllegalArgumentException.class,
                () -> createModel(null, capabilities, new BigDecimal("1"), 500, 100000, 0.8, 1),
                "Expected constructor to reject a null id");
        assertThrows(IllegalArgumentException.class,
                () -> createModel(" ", capabilities, new BigDecimal("1"), 500, 100000, 0.8, 1),
                "Expected constructor to reject a blank id");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", null, new BigDecimal("1"), 500, 100000, 0.8, 1),
                "Expected constructor to reject null capabilities");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", Set.of(), new BigDecimal("1"), 500, 100000, 0.8, 1),
                "Expected constructor to reject empty capabilities");

        Set<Capability> capabilitiesWithNull = new HashSet<>();
        capabilitiesWithNull.add(Capability.CODING);
        capabilitiesWithNull.add(null);
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilitiesWithNull, new BigDecimal("1"), 500, 100000, 0.8, 1),
                "Expected constructor to reject capabilities with null element");
    }

    @Test
    public void testConstructorThrowsWithInvalidCostLatencyOrContext() {
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, null, 500, 100000, 0.8, 1),
                "Expected constructor to reject null cost");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, new BigDecimal("-1"), 500, 100000, 0.8, 1),
                "Expected constructor to reject negative cost");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, new BigDecimal("1"), -1, 100000, 0.8, 1),
                "Expected constructor to reject negative latency");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, new BigDecimal("1"), 500, 0, 0.8, 1),
                "Expected constructor to reject a non-positive context window");
    }

    @Test
    public void testConstructorThrowsWithInvalidQualityOrCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, new BigDecimal("1"), 500, 100000, -0.1, 1),
                "Expected constructor to reject quality below zero");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, new BigDecimal("1"), 500, 100000, 1.1, 1),
                "Expected constructor to reject quality above one");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, new BigDecimal("1"), 500, 100000, Double.NaN, 1),
                "Expected constructor to reject NaN quality");
        assertThrows(IllegalArgumentException.class,
                () -> createModel("m1", capabilities, new BigDecimal("1"), 500, 100000, 0.8, 0),
                "Expected constructor to reject capacity below one");
    }

    @Test
    public void testConstructorAcceptsInclusiveNumericBoundaries() {
        Model boundaryModel = createModel(
                "boundary",
                Set.of(Capability.CODING),
                new BigDecimal("0"),
                0,
                1,
                0,
                1);
        Model maximumQualityModel = createModel(
                "maximum-quality",
                Set.of(Capability.CODING),
                new BigDecimal("0"),
                0,
                1,
                1,
                1);

        assertEquals(0.0, boundaryModel.qualityScore(), 1e-10,
                "Expected quality score zero to be valid");
        assertEquals(1.0, maximumQualityModel.qualityScore(), 1e-10,
                "Expected quality score one to be valid");
    }

    @Test
    public void testCapabilitiesAreDefensivelyCopiedAndUnmodifiable() {
        Set<Capability> mutableCapabilities = new HashSet<>();
        mutableCapabilities.add(Capability.CODING);
        Model modelWithMutableCapabilities = createModel(
                "mutable",
                mutableCapabilities,
                new BigDecimal("1"),
                500,
                100000,
                0.8,
                1);
        mutableCapabilities.add(Capability.VISION);

        assertEquals(Set.of(Capability.CODING), modelWithMutableCapabilities.capabilities(),
                "Expected changes to the original set not to affect the model");
        assertThrows(UnsupportedOperationException.class,
                () -> modelWithMutableCapabilities.capabilities().add(Capability.AUDIO),
                "Expected model capabilities to be unmodifiable");
    }

    @Test
    public void testEqualityAndHashCodeUseModelId() {
        Model sameIdModel = createModel(
                model.id(),
                Set.of(Capability.VISION),
                new BigDecimal("9"),
                1000,
                50000,
                0.5,
                1);
        Model differentIdModel = createModel(
                "different",
                capabilities,
                new BigDecimal("1.5"),
                500,
                100000,
                0.9,
                2);

        assertEquals(model, sameIdModel,
                "Expected models with the same id to be equal");
        assertEquals(model.hashCode(), sameIdModel.hashCode(),
                "Expected equal models to have the same hash code");
        assertNotEquals(model, differentIdModel,
                "Expected models with different ids not to be equal");
    }

    @Test
    public void testCompareToUsesModelId() {
        Model sameIdModel = createModel(
                model.id(),
                Set.of(Capability.VISION),
                new BigDecimal("9"),
                1000,
                50000,
                0.5,
                1);
        Model earlierIdModel = createModel(
                "a-model",
                capabilities,
                new BigDecimal("1.5"),
                500,
                100000,
                0.9,
                2);

        assertEquals(0, model.compareTo(sameIdModel),
                "Expected models with the same id to compare as equal");
        assertTrue(model.compareTo(earlierIdModel) > 0,
                "Expected models to be ordered alphabetically by id");
    }

    private static Model createModel(String id,
                                     Set<Capability> capabilities,
                                     BigDecimal costPerKToken,
                                     int latencyMillis,
                                     int contextWindowTokens,
                                     double qualityScore,
                                     int capacity) {
        return new Model(
                id,
                capabilities,
                costPerKToken,
                latencyMillis,
                contextWindowTokens,
                qualityScore,
                capacity);
    }
}
