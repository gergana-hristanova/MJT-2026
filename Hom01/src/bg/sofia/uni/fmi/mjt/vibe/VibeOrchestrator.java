package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.analysis.CapabilityGapAnalyzer;
import bg.sofia.uni.fmi.mjt.vibe.analysis.FleetStatisticsAnalyzer;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;

import bg.sofia.uni.fmi.mjt.vibe.routers.BatchPromptRouter;
import bg.sofia.uni.fmi.mjt.vibe.routers.PromptRouter;
import bg.sofia.uni.fmi.mjt.vibe.routers.SinglePromptRouter;

import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    private final ModelFleet modelFleet;
    private final PromptRouter<Prompt, RoutingResult> singlePromptRouter;
    private final PromptRouter<List<Prompt>, BatchAssignment> batchPromptRouter;
    private final CapabilityGapAnalyzer capabilityGapAnalyzer;
    private final FleetStatisticsAnalyzer fleetStatisticsAnalyzer;

    public VibeOrchestrator() {
        modelFleet = new ModelFleet();
        singlePromptRouter = new SinglePromptRouter(modelFleet);
        batchPromptRouter = new BatchPromptRouter(modelFleet);
        capabilityGapAnalyzer = new CapabilityGapAnalyzer(modelFleet);
        fleetStatisticsAnalyzer = new FleetStatisticsAnalyzer(modelFleet);
    }

    @Override
    public Model registerModel(Model model) {
        return modelFleet.register(model);
    }

    @Override
    public Model deregisterModel(String modelId) {
        return modelFleet.deregister(modelId);
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        return singlePromptRouter.route(prompt, strategy);
    }

    @Override
    public List<Model> findEligibleModels(Prompt prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        List<Model> eligibleModels = new ArrayList<>();
        for (Model model : modelFleet.copyOfModels()) {
            if (EligibilityPolicy.isEligible(model, prompt)) {
                eligibleModels.add(model);
            }
        }

        Collections.sort(eligibleModels);
        return List.copyOf(eligibleModels);
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        return batchPromptRouter.route(prompts, strategy);
    }

    @Override
    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy) {
        throw new UnsupportedOperationException("routeBatchOptimal method is not implemented");
    }

    @Override
    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit) {
        return capabilityGapAnalyzer.analyze(prompts, limit);
    }

    @Override
    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts) {
        return fleetStatisticsAnalyzer.analyze(observedPrompts);
    }
}
