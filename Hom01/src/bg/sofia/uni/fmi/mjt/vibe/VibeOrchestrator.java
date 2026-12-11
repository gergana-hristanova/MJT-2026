package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    private final Set<Model> registeredModels = new HashSet<>();

    private record ScoredModel(Model model, double score) {
    }

    private record PromptToModelToScore(Model model, Prompt prompt, double score) {
    }

    @Override
    public Model registerModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (registeredModels.contains(model)) {
            throw new ModelAlreadyExistsException("Model with the given id already exists");
        }

        registeredModels.add(model);

        return model;
    }

    @Override
    public Model deregisterModel(String modelId) {
        if (modelId == null) {
            throw new IllegalArgumentException("Model id cannot be null");
        }

        for (Model model : registeredModels) {
            if (model.id().equals(modelId)) {
                registeredModels.remove(model);

                return model;
            }
        }

        throw new ModelNotFoundException("Model with the given id does not exist");
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<Model> eligibleModels = findEligibleModels(prompt);

        if (eligibleModels.isEmpty()) {
            throw new NoEligibleModelException("No registered models satisfy prompt constraints");
        }

        List<ScoredModel> scoredModels = new ArrayList<>();
        for (Model model : eligibleModels) {
            scoredModels.add(new ScoredModel(model, strategy.score(model, prompt)));
        }

        rankEligibleModels(scoredModels);

        ScoredModel chosen = scoredModels.getFirst();
        List<Model> alternatives = new ArrayList<>();
        for (int i = 1; i < scoredModels.size(); i++) {
            alternatives.add(scoredModels.get(i).model());
        }

        return new RoutingResult(prompt, chosen.model(), chosen.score(), alternatives);
    }

    private static void rankEligibleModels(List<ScoredModel> scoredModels) {
        // not using lambda since it is not allowed
        scoredModels.sort(new Comparator<>() {
            @Override
            public int compare(ScoredModel first, ScoredModel second) {
                int result = Double.compare(second.score(), first.score());

                if (result == 0) {
                    result = first.model().compareTo(second.model());
                }

                return result;
            }
        });
    }

    @Override
    public List<Model> findEligibleModels(Prompt prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        List<Model> eligibleModels = new ArrayList<>();

        for (Model model : registeredModels) {
            boolean capabilitiesAreCovered = true;

            for (Capability c : prompt.requiredCapabilities()) {
                if (!model.capabilities().contains(c)) {
                    capabilitiesAreCovered = false;
                    break;
                }
            }

            if (capabilitiesAreCovered
                    && model.contextWindowTokens() >= prompt.estimatedTokens()
                    && model.costPerKToken().compareTo(prompt.maxCostPerKToken()) <= 0
                    && model.latencyMillis() <= prompt.maxLatencyMillis()) {
                eligibleModels.add(model);
            }
        }

        Collections.sort(eligibleModels);

        return List.copyOf(eligibleModels);
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        validateBatchAssignmentInput(prompts, strategy);

        List<PromptToModelToScore> promptToModelToScores = new ArrayList<>();
        pairPromptsAndModels(prompts, strategy, promptToModelToScores);

        rankPromptToModelToScores(promptToModelToScores);

        Map<String, String> promptToModel = new HashMap<>();
        List<String> unassignedPromptIds = new ArrayList<>();
        double totalScore = assignPromptsToModels(
                prompts,
                unassignedPromptIds,
                promptToModelToScores,
                promptToModel);

        return new BatchAssignment(promptToModel, unassignedPromptIds, totalScore);
    }

    private double assignPromptsToModels(List<Prompt> prompts,
                                         List<String> unassignedPromptIds,
                                         List<PromptToModelToScore> promptToModelToScores,
                                         Map<String, String> assignedPromptToModel) {
        Set<String> assignedPromptIds = new HashSet<>();
        Map<String, Integer> modelIdsToCapacity = new HashMap<>();
        for (Model model : registeredModels) {
            modelIdsToCapacity.put(model.id(), model.capacity());
        }

        double totalScore = 0;
        for (PromptToModelToScore pms : promptToModelToScores) {
            String promptId = pms.prompt().id();
            String modelId = pms.model().id();
            int remainingCapacity = modelIdsToCapacity.get(modelId);

            if (!assignedPromptIds.contains(promptId) && remainingCapacity > 0) {
                assignedPromptIds.add(promptId);
                assignedPromptToModel.put(promptId, modelId);
                modelIdsToCapacity.put(modelId, remainingCapacity - 1);
                totalScore += pms.score();
            }
        }

        for (Prompt prompt : prompts) {
            if (!assignedPromptIds.contains(prompt.id())) {
                unassignedPromptIds.add(prompt.id());
            }
        }

        return totalScore;
    }

    private static void rankPromptToModelToScores(List<PromptToModelToScore> promptToModelToScores) {
        promptToModelToScores.sort(new Comparator<>() {
            @Override
            public int compare(PromptToModelToScore first, PromptToModelToScore second) {
                int result = Double.compare(second.score(), first.score());

                if (result == 0) {
                    result = first.prompt().compareTo(second.prompt());
                }

                if (result == 0) {
                    result = first.model().compareTo(second.model());
                }

                return result;
            }
        });
    }

    private void pairPromptsAndModels(List<Prompt> prompts,
                                      ScoringStrategy strategy,
                                      List<PromptToModelToScore> promptToModelToScores) {
        for (Prompt prompt : prompts) {
            List<Model> eligibleModels = findEligibleModels(prompt);
            for (Model model : eligibleModels) {
                promptToModelToScores.add(
                        new PromptToModelToScore(model, prompt, strategy.score(model, prompt))
                );
            }
        }
    }

    private static void validateBatchAssignmentInput(List<Prompt> prompts, ScoringStrategy strategy) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts list cannot be null");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Prompts list cannot contain null");
            }
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Scoring strategy cannot be null");
        }
    }

    @Override
    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy) {
        throw new UnsupportedOperationException("Method not implemented");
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
