package bg.sofia.uni.fmi.mjt.carwash.plan;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class WashPlanTest {

    private static final ArrayList<WashStep> washSteps = new ArrayList<>();

    @BeforeAll
    static void setUp() {
        washSteps.add(WashStep.SHAMPOO);
        washSteps.add(WashStep.WAX);
        washSteps.add(WashStep.WAX);
        washSteps.add(WashStep.DRY);
    }

    @Test
    public void testConstructorCreatesValidWashPlan() {
        WashPlan washPlan = new WashPlan("Ultra Max Wash", 5099, washSteps);

        assertEquals("Ultra Max Wash", washPlan.packageName(),
                "Package name should match the one given to constructor");
        assertEquals(5099, washPlan.priceCents(),
                "Price cents should match the one given to constructor");

        ArrayList<WashStep> washStepsLocal = new ArrayList<>();
        washStepsLocal.add(WashStep.SHAMPOO);
        washStepsLocal.add(WashStep.WAX);
        washStepsLocal.add(WashStep.WAX);
        washStepsLocal.add(WashStep.DRY);

        assertIterableEquals(washStepsLocal, washPlan.steps(),
                "WashSteps list should match the one given to constructor");
    }

    @Test
    public void testConstructorThrowsWhenPackageNameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(
                        null,
                        1060,
                        washSteps),
                "Constructor should throw when packageName is null");
    }

    @Test
    public void testConstructorThrowsWhenPackageNameIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(
                        "   ",
                        1060,
                        washSteps),
                "Constructor should throw when packageName is blank");
    }

    @Test
    public void testConstructorThrowsWhenPriceCentsIsZero() {
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(
                        "Mega Ultra Max Wash",
                        0,
                        washSteps),
                "Constructor should throw when priceCents is zero");
    }

    @Test
    public void testConstructorThrowsWhenPriceCentsIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(
                        "Mega Ultra Max Wash",
                        -1,
                        washSteps),
                "Constructor should throw when priceCents is negative");
    }

    @Test
    public void testConstructorThrowsWhenWashStepsIsNull() {
        assertThrows(IllegalArgumentException.class, () -> new WashPlan(
                        "Mega Ultra Max Wash",
                        6100,
                        null),
                "Constructor should throw when washSteps is null");
    }

    @Test
    public void testConstructorThrowsWhenWashStepsIsEmpty() {
        ArrayList<WashStep> washStepsEmpty = new ArrayList<>();

        assertThrows(IllegalArgumentException.class, () -> new WashPlan(
                        "Mega Ultra Max Wash",
                        6100,
                        washStepsEmpty),
                "Constructor should throw when washSteps is empty");
    }

    @Test
    public void testConstructorThrowsWhenWashStepsContainsNull() {
        ArrayList<WashStep> washStepsWithNull = new ArrayList<>();
        washStepsWithNull.add(WashStep.PREWASH);
        washStepsWithNull.add(WashStep.SHAMPOO);
        washStepsWithNull.add(null);
        washStepsWithNull.add(WashStep.DRY);

        assertThrows(IllegalArgumentException.class, () -> new WashPlan(
                        "Mega Ultra Max Wash",
                        6100,
                        washStepsWithNull),
                "Constructor should throw when washSteps contains null");
    }

    @Test
    public void testWashStepsIsUnmodifiable() {
        WashPlan washPlan = new WashPlan("Giga Wash", 9000, washSteps);
        assertThrows(UnsupportedOperationException.class, () -> washPlan.steps().add(WashStep.PREWASH),
                "Should throw when washList is being modified");
    }

    @Test
    public void testChangesToConstructorInputDoNotChangeWashPlan() {
        ArrayList<WashStep> inputSteps = new ArrayList<>();
        inputSteps.add(WashStep.SHAMPOO);
        WashPlan washPlan = new WashPlan("Giga Wash", 9000, inputSteps);

        inputSteps.add(WashStep.WAX);

        assertIterableEquals(java.util.List.of(WashStep.SHAMPOO), washPlan.steps());
    }
}
