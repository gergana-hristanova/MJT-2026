package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.analyzers.CapabilityGapAnalyzer;
import bg.sofia.uni.fmi.mjt.vibe.analyzers.FleetStatisticsAnalyzer;
import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.routers.BatchAssignmentRouter;
import bg.sofia.uni.fmi.mjt.vibe.routers.SinglePromptRouter;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.List;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    private final ModelFleet modelFleet;
    private final SinglePromptRouter singlePromptRouter;
    private final BatchAssignmentRouter batchAssignmentRouter;
    private final CapabilityGapAnalyzer capabilityGapAnalyzer;
    private final FleetStatisticsAnalyzer fleetStatisticsAnalyzer;

    public VibeOrchestrator() {
        modelFleet = new ModelFleet();
        EligibilityPolicy eligibilityPolicy = new EligibilityPolicy();
        singlePromptRouter = new SinglePromptRouter(modelFleet, eligibilityPolicy);
        batchAssignmentRouter = new BatchAssignmentRouter(modelFleet, eligibilityPolicy);
        capabilityGapAnalyzer = new CapabilityGapAnalyzer(modelFleet, eligibilityPolicy);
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
        return singlePromptRouter.findEligibleModels(prompt);
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        return batchAssignmentRouter.route(prompts, strategy);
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
