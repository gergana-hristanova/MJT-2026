package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.List;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    @Override
    public Model registerModel(Model model) {
        return null;
    }

    @Override
    public Model deregisterModel(String modelId) {
        return null;
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        return null;
    }

    @Override
    public List<Model> findEligibleModels(Prompt prompt) {
        return List.of();
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        return null;
    }

    @Override
    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy) {
        return null;
    }

    @Override
    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit) {
        return List.of();
    }

    @Override
    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts) {
        return null;
    }
}
