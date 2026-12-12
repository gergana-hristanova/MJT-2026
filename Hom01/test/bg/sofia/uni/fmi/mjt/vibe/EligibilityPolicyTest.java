package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EligibilityPolicyTest {
    private final Prompt prompt = new Prompt(
            "p1",
            Set.of(Capability.CODING, Capability.REASONING),
            40000,
            new BigDecimal("5"),
            3000);

    private final Model eligibleModel = new Model(
            "atlas",
            Set.of(Capability.CODING, Capability.REASONING),
            new BigDecimal("4"),
            200,
            100000,
            0.9,
            2);

    private final Model modelMissingCapability = new Model(
            "bolt",
            Set.of(Capability.CODING),
            new BigDecimal("4"),
            200,
            100000,
            0.7,
            2);

    @Test
    public void testIsEligibleWhenAllRequirementsAreSatisfied() {
        assertTrue(EligibilityPolicy.isEligible(eligibleModel, prompt),
                "Expected model to be eligible when all requirements are satisfied");
    }

    @Test
    public void testIsNotEligibleWhenRequiredCapabilityIsMissing() {
        assertFalse(EligibilityPolicy.isEligible(modelMissingCapability, prompt),
                "Expected model to be ineligible when a required capability is missing");
    }

    @Test
    public void testSatisfiesNonCapabilityConstraintsWhenLimitsAreMet() {
        assertTrue(EligibilityPolicy.satisfiesNonCapabilityConstraints(eligibleModel, prompt),
                "Expected model to satisfy all non-capability constraints");
    }

    @Test
    public void testDoesNotSatisfyNonCapabilityConstraintsWhenLimitIsExceeded() {
        Model modelWithInsufficientContext = new Model(
                "small-context",
                Set.of(Capability.CODING, Capability.REASONING),
                new BigDecimal("4"),
                200,
                39999,
                0.7,
                2);

        Model modelOverCostLimit = new Model(
                "expensive",
                Set.of(Capability.CODING, Capability.REASONING),
                new BigDecimal("5.01"),
                200,
                100000,
                0.7,
                2);

        Model modelOverLatencyLimit = new Model(
                "slow",
                Set.of(Capability.CODING, Capability.REASONING),
                new BigDecimal("4"),
                3001,
                100000,
                0.7,
                2);

        assertFalse(EligibilityPolicy.satisfiesNonCapabilityConstraints(modelWithInsufficientContext, prompt),
                "Expected model to fail when its context window is too small");
        assertFalse(EligibilityPolicy.satisfiesNonCapabilityConstraints(modelOverCostLimit, prompt),
                "Expected model to fail when its cost exceeds the limit");
        assertFalse(EligibilityPolicy.satisfiesNonCapabilityConstraints(modelOverLatencyLimit, prompt),
                "Expected model to fail when its latency exceeds the limit");
    }

    @Test
    public void testHasRequiredCapabilitiesWhenAllCapabilitiesArePresent() {
        assertTrue(EligibilityPolicy.hasRequiredCapabilities(eligibleModel, prompt),
                "Expected model to have all required capabilities");
    }

    @Test
    public void testDoesNotHaveRequiredCapabilitiesWhenOneIsMissing() {
        assertFalse(EligibilityPolicy.hasRequiredCapabilities(modelMissingCapability, prompt),
                "Expected model to fail when a required capability is missing");
    }
}
