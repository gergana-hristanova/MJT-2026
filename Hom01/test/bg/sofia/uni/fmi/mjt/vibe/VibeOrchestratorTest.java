package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.CheapestScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VibeOrchestratorTest {
    private final ScoringStrategy strategy = new CheapestScoringStrategy();

    private final Prompt prompt = createPrompt(
            "p1",
            Set.of(Capability.CODING),
            1000,
            "5",
            1000);

    private final Model cheapModel = createModel(
            "z-model",
            Set.of(Capability.CODING),
            "1",
            100,
            5000,
            0.8,
            1);

    private final Model moreExpensiveModel = createModel(
            "a-model",
            Set.of(Capability.CODING),
            "2",
            200,
            6000,
            0.9,
            1);

    private final Model overCostModel = createModel(
            "over-cost",
            Set.of(Capability.CODING),
            "6",
            100,
            5000,
            0.8,
            1);

    @Test
    public void testRegisterAndDeregisterModel() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();

        assertSame(cheapModel, orchestrator.registerModel(cheapModel),
                "Expected registerModel to return the same model instance");
        assertSame(cheapModel, orchestrator.deregisterModel(cheapModel.id()),
                "Expected deregisterModel to return the removed model");
        assertTrue(orchestrator.findEligibleModels(prompt).isEmpty(),
                "Expected deregistered model not to remain in the fleet");
    }

    @Test
    public void testRegisterModelThrowsForDuplicateId() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        orchestrator.registerModel(cheapModel);
        Model duplicateIdModel = createModel(
                cheapModel.id(),
                Set.of(Capability.VISION),
                "2",
                300,
                4000,
                0.7,
                2);

        assertThrows(ModelAlreadyExistsException.class,
                () -> orchestrator.registerModel(duplicateIdModel),
                "Expected registerModel to reject duplicate ids");
    }

    @Test
    public void testRouteSelectsBestEligibleModelAndRanksAlternatives() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        orchestrator.registerModel(moreExpensiveModel);
        orchestrator.registerModel(cheapModel);
        orchestrator.registerModel(overCostModel);

        RoutingResult result = orchestrator.route(prompt, strategy);

        assertEquals(cheapModel, result.chosenModel(),
                "Expected cheapest eligible model to be selected");
        assertEquals(0.5, result.score(), 1e-10,
                "Expected selected model score to be returned");
        assertEquals(List.of(moreExpensiveModel), result.alternatives(),
                "Expected remaining eligible models to be ranked as alternatives");
    }

    @Test
    public void testRouteThrowsForInvalidInputsOrNoEligibleModel() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();

        assertThrows(IllegalArgumentException.class,
                () -> orchestrator.route(null, strategy),
                "Expected route to reject a null prompt");
        assertThrows(IllegalArgumentException.class,
                () -> orchestrator.route(prompt, null),
                "Expected route to reject a null strategy");
        assertThrows(NoEligibleModelException.class,
                () -> orchestrator.route(prompt, strategy),
                "Expected route to fail when no model is eligible");
    }

    @Test
    public void testFindEligibleModelsReturnsUnmodifiableModelsSortedById() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        orchestrator.registerModel(cheapModel);
        orchestrator.registerModel(moreExpensiveModel);
        orchestrator.registerModel(overCostModel);

        List<Model> eligibleModels = orchestrator.findEligibleModels(prompt);

        assertEquals(List.of(moreExpensiveModel, cheapModel), eligibleModels,
                "Expected eligible models to be ordered by id, excluding ineligible models");
        assertThrows(UnsupportedOperationException.class,
                () -> eligibleModels.add(overCostModel),
                "Expected returned eligible models to be unmodifiable");
        assertThrows(IllegalArgumentException.class,
                () -> orchestrator.findEligibleModels(null),
                "Expected findEligibleModels to reject a null prompt");
    }

    @Test
    public void testRouteBatchRespectsCapacityAndPromptIdTieBreaking() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        Model capacityLimitedModel = createModel(
                "batch-model",
                Set.of(Capability.CODING),
                "1",
                100,
                5000,
                0.8,
                1);
        Prompt secondPrompt = createPrompt("p2", Set.of(Capability.CODING), 1000, "5", 1000);
        orchestrator.registerModel(capacityLimitedModel);

        BatchAssignment assignment = orchestrator.routeBatch(List.of(secondPrompt, prompt), strategy);

        assertEquals(Map.of("p1", "batch-model"), assignment.promptToModel(),
                "Expected prompt id tie-breaking to assign p1 first");
        assertEquals(List.of("p2"), assignment.unassignedPromptIds(),
                "Expected excess prompts to be unassigned");
        assertEquals(0.5, assignment.totalScore(), 1e-10,
                "Expected total score to include the assigned prompt");
    }

    @Test
    public void testRouteBatchRanksAllPairsByScoreBeforePromptId() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        Model modelA = createModel("a-model", Set.of(Capability.CODING), "1", 100, 5000, 0.8, 1);
        Model modelB = createModel("b-model", Set.of(Capability.CODING), "1", 100, 5000, 0.8, 1);
        Prompt firstPrompt = createPrompt("p1", Set.of(Capability.CODING), 1000, "5", 1000);
        Prompt secondPrompt = createPrompt("p2", Set.of(Capability.CODING), 1000, "5", 1000);
        orchestrator.registerModel(modelB);
        orchestrator.registerModel(modelA);
        ScoringStrategy pairScoringStrategy = new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                if (prompt.id().equals("p1")) {
                    return model.id().equals("a-model") ? 0.6 : 0.5;
                }
                return model.id().equals("a-model") ? 0.9 : 0.8;
            }
        };

        BatchAssignment assignment =
                orchestrator.routeBatch(List.of(firstPrompt, secondPrompt), pairScoringStrategy);

        assertEquals(Map.of("p1", "b-model", "p2", "a-model"), assignment.promptToModel(),
                "Expected the highest-scoring pair to be assigned first");
        assertEquals(1.4, assignment.totalScore(), 1e-10,
                "Expected total score to sum the selected pair scores");
    }

    @Test
    public void testRouteBatchBreaksEqualPairScoresByModelId() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        Model modelB = createModel("b-model", Set.of(Capability.CODING),
                "1", 100, 5000, 0.8, 1);
        Model modelA = createModel("a-model", Set.of(Capability.CODING),
                "1", 100, 5000, 0.8, 1);

        orchestrator.registerModel(modelB);
        orchestrator.registerModel(modelA);
        
        ScoringStrategy equalScoringStrategy = new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                return 0.5;
            }
        };

        BatchAssignment assignment = orchestrator.routeBatch(List.of(prompt), equalScoringStrategy);

        assertEquals(Map.of("p1", "a-model"), assignment.promptToModel(),
                "Expected equal scores to be broken by ascending model id");
    }

    @Test
    public void testRouteBatchThrowsForInvalidInputs() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();

        assertThrows(IllegalArgumentException.class,
                () -> orchestrator.routeBatch(null, strategy),
                "Expected routeBatch to reject a null prompt list");
        assertThrows(IllegalArgumentException.class,
                () -> orchestrator.routeBatch(Arrays.asList(prompt, null), strategy),
                "Expected routeBatch to reject a null prompt");
        assertThrows(IllegalArgumentException.class,
                () -> orchestrator.routeBatch(List.of(prompt), null),
                "Expected routeBatch to reject a null strategy");
    }

    @Test
    public void testAnalyzeCapabilityGapsReturnsMissingCapability() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        Model codingModel = createModel(
                "coding-model",
                Set.of(Capability.CODING),
                "1",
                100,
                5000,
                0.8,
                1);
        Prompt visionPrompt = createPrompt("vision", Set.of(Capability.VISION), 1000, "5", 1000);
        orchestrator.registerModel(codingModel);

        assertEquals(List.of(new CapabilityGap(Capability.VISION, 1)),
                orchestrator.analyzeCapabilityGaps(List.of(visionPrompt), 5),
                "Expected analysis to report the missing vision capability");
    }

    @Test
    public void testGetFleetStatisticsReturnsAggregateStatistics() {
        VibeOrchestrator orchestrator = new VibeOrchestrator();
        orchestrator.registerModel(cheapModel);

        FleetStatistics expected = new FleetStatistics(
                1,
                Capability.CODING,
                Capability.CODING,
                cheapModel.id(),
                cheapModel.contextWindowTokens());

        assertEquals(expected, orchestrator.getFleetStatistics(List.of(prompt)),
                "Expected fleet and prompt statistics to be returned");
    }

    private static Prompt createPrompt(String id,
                                       Set<Capability> requiredCapabilities,
                                       int estimatedTokens,
                                       String maxCostPerKToken,
                                       int maxLatencyMillis) {
        return new Prompt(
                id,
                requiredCapabilities,
                estimatedTokens,
                new BigDecimal(maxCostPerKToken),
                maxLatencyMillis);
    }

    private static Model createModel(String id,
                                     Set<Capability> capabilities,
                                     String costPerKToken,
                                     int latencyMillis,
                                     int contextWindowTokens,
                                     double qualityScore,
                                     int capacity) {
        return new Model(
                id,
                capabilities,
                new BigDecimal(costPerKToken),
                latencyMillis,
                contextWindowTokens,
                qualityScore,
                capacity);
    }
}
