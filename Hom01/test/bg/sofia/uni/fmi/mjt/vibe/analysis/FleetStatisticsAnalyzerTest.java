package bg.sofia.uni.fmi.mjt.vibe.analysis;

import bg.sofia.uni.fmi.mjt.vibe.ModelFleet;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FleetStatisticsAnalyzerTest {
    @Test
    public void testAnalyzeThrowsWithNullObservedPrompts() {
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(new ModelFleet());

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(null),
                "Expected analyze to reject a null observed prompts list");
    }

    @Test
    public void testAnalyzeThrowsWhenObservedPromptsContainNull() {
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(new ModelFleet());

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(Collections.singletonList(null)),
                "Expected analyze to reject observed prompts list with null element");
    }

    @Test
    public void testCheapestModelIsSelectedByCost() {
        ModelFleet modelFleet = new ModelFleet();
        Model cheapModel = createModel("z-cheap", "1.0");
        Model expensiveModel = createModel("a-expensive", "2.0");
        modelFleet.register(expensiveModel);
        modelFleet.register(cheapModel);
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(modelFleet);

        assertEquals(cheapModel.id(), analyzer.analyze(List.of()).cheapestModelId(),
                "Expected cheapest model to be selected regardless of id order");
    }

    @Test
    public void testCheapestModelTieIsBrokenById() {
        ModelFleet modelFleet = new ModelFleet();
        Model laterIdModel = createModel("z-model", "1.0");
        Model earlierIdModel = createModel("a-model", "1.00");
        modelFleet.register(laterIdModel);
        modelFleet.register(earlierIdModel);
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(modelFleet);

        FleetStatistics statistics = analyzer.analyze(List.of());

        assertEquals(earlierIdModel.id(), statistics.cheapestModelId(),
                "Expected equal costs to be broken by ascending model id");
    }

    @Test
    public void testCapabilityTiesUseDeclarationOrderAndAverageContextIsCalculated() {
        ModelFleet modelFleet = new ModelFleet();
        modelFleet.register(createModel(
                "vision-model", Set.of(Capability.VISION), "1", 30000));
        modelFleet.register(createModel(
                "coding-vision-model", Set.of(Capability.CODING, Capability.VISION), "2", 10000));
        modelFleet.register(createModel(
                "coding-model", Set.of(Capability.CODING), "0.5", 20000));
        FleetStatisticsAnalyzer analyzer = new FleetStatisticsAnalyzer(modelFleet);

        FleetStatistics statistics = analyzer.analyze(List.of(
                createPrompt("coding-request", Capability.CODING),
                createPrompt("vision-request", Capability.VISION)));

        assertEquals(Capability.CODING, statistics.mostCommonCapability(),
                "Expected offered-capability ties to use enum declaration order");
        assertEquals(Capability.CODING, statistics.mostDemandedCapability(),
                "Expected demanded-capability ties to use enum declaration order");
        assertEquals("coding-model", statistics.cheapestModelId());
        assertEquals(20000.0, statistics.averageContextWindow(), 1e-10);
    }

    @Test
    public void testModelAndPromptStatisticsHaveIndependentEmptyConditions() {
        ModelFleet populatedFleet = new ModelFleet();
        populatedFleet.register(createModel("coding-model", "1"));
        FleetStatisticsAnalyzer populatedAnalyzer = new FleetStatisticsAnalyzer(populatedFleet);

        assertEquals(new FleetStatistics(
                        1, Capability.CODING, null, "coding-model", 10000.0),
                populatedAnalyzer.analyze(List.of()),
                "Expected empty observations not to affect model statistics");

        FleetStatisticsAnalyzer emptyAnalyzer = new FleetStatisticsAnalyzer(new ModelFleet());
        FleetStatistics statistics = emptyAnalyzer.analyze(List.of(
                createPrompt("vision-1", Capability.VISION),
                createPrompt("vision-2", Capability.VISION),
                createPrompt("coding-1", Capability.CODING)));

        assertEquals(new FleetStatistics(
                        0, null, Capability.VISION, null, 0.0),
                statistics,
                "Expected an empty fleet not to affect demanded-capability statistics");
    }

    private static Model createModel(String id, String costPerKToken) {
        return new Model(
                id,
                Set.of(Capability.CODING),
                new BigDecimal(costPerKToken),
                500,
                10000,
                0.8,
                1);
    }

    private static Model createModel(String id,
                                     Set<Capability> capabilities,
                                     String costPerKToken,
                                     int contextWindowTokens) {
        return new Model(
                id,
                capabilities,
                new BigDecimal(costPerKToken),
                500,
                contextWindowTokens,
                0.8,
                1);
    }

    private static Prompt createPrompt(String id, Capability capability) {
        return new Prompt(id, Set.of(capability), 1000, new BigDecimal("5"), 1000);
    }
}
