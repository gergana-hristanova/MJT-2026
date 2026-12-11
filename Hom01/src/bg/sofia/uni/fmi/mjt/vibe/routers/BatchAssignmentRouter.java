package bg.sofia.uni.fmi.mjt.vibe.routers;

import bg.sofia.uni.fmi.mjt.vibe.EligibilityPolicy;
import bg.sofia.uni.fmi.mjt.vibe.ModelFleet;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BatchAssignmentRouter implements PromptRouter<List<Prompt>, BatchAssignment> {
    private final ModelFleet modelFleet;
    private final EligibilityPolicy eligibilityPolicy;

    record PromptModelScore(Model model, Prompt prompt, double score) {
    }

    public BatchAssignmentRouter(ModelFleet modelFleet, EligibilityPolicy eligibilityPolicy) {
        this.modelFleet = modelFleet;
        this.eligibilityPolicy = eligibilityPolicy;
    }

    @Override
    public BatchAssignment route(List<Prompt> prompts, ScoringStrategy strategy) {
        validateInput(prompts, strategy);

        List<Model> models = modelFleet.copyOfModels();
        List<PromptModelScore> pairs = new ArrayList<>();
        pairPromptsToModels(prompts, strategy, models, pairs);

        rank(pairs);

        Map<String, String> assignments = new HashMap<>();
        Map<String, Integer> remainingCapacity = new HashMap<>();
        for (Model model : models) {
            remainingCapacity.put(model.id(), model.capacity());
        }

        double totalScore = getTotalScore(pairs, remainingCapacity, assignments);

        List<String> unassignedPromptIds = new ArrayList<>();
        for (Prompt prompt : prompts) {
            if (!assignments.containsKey(prompt.id())) {
                unassignedPromptIds.add(prompt.id());
            }
        }

        return new BatchAssignment(assignments, unassignedPromptIds, totalScore);
    }

    private void pairPromptsToModels(List<Prompt> prompts,
                                     ScoringStrategy strategy,
                                     List<Model> models,
                                     List<PromptModelScore> pairs) {
        for (Prompt prompt : prompts) {
            for (Model model : models) {
                if (eligibilityPolicy.isEligible(model, prompt)) {
                    pairs.add(new PromptModelScore(model, prompt, strategy.score(model, prompt)));
                }
            }
        }
    }

    private static double getTotalScore(List<PromptModelScore> pairs,
                                        Map<String, Integer> remainingCapacity,
                                        Map<String, String> assignments) {
        double totalScore = 0;

        for (PromptModelScore pair : pairs) {
            String promptId = pair.prompt().id();
            String modelId = pair.model().id();
            int capacity = remainingCapacity.get(modelId);

            if (!assignments.containsKey(promptId) && capacity > 0) {
                assignments.put(promptId, modelId);
                remainingCapacity.put(modelId, capacity - 1);
                totalScore += pair.score();
            }
        }

        return totalScore;
    }

    private static void validateInput(List<Prompt> prompts, ScoringStrategy strategy) {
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

    private static void rank(List<PromptModelScore> pairs) {
        // not using lambda since it is not allowed
        pairs.sort(new Comparator<>() {
            @Override
            public int compare(PromptModelScore first, PromptModelScore second) {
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
}
