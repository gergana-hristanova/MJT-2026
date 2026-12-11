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
    private final Set<Model> fleet = new HashSet<>();

    private record ScoredModel(Model model, double score) {
    }

    private record PromptToModelToScore(Model model, Prompt prompt, double score) {
    }

    private record MissingCapabilityResult(Capability capability, boolean hasMultipleMissingCapabilities) {
    }

    private record FleetModelStatistics(int[] capabilityCounts, Model cheapestModel,
                                        double averageContextWindow) {
    }

    @Override
    public Model registerModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (!fleet.add(model)) {
            throw new ModelAlreadyExistsException("Model with the given id already exists");
        }

        return model;
    }

    @Override
    public Model deregisterModel(String modelId) {
        if (modelId == null) {
            throw new IllegalArgumentException("Model id cannot be null");
        }

        if (modelId.isBlank()) {
            throw new IllegalArgumentException("Model id cannot be blank");
        }

        for (Model model : fleet) {
            if (model.id().equals(modelId)) {
                fleet.remove(model);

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

        List<ScoredModel> scoredModels = new ArrayList<>();
        for (Model model : fleet) {
            if (isEligibleModel(model, prompt)) {
                scoredModels.add(new ScoredModel(model, strategy.score(model, prompt)));
            }
        }

        if (scoredModels.isEmpty()) {
            throw new NoEligibleModelException("No registered models satisfy prompt constraints");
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

        for (Model model : fleet) {
            if (isEligibleModel(model, prompt)) {
                eligibleModels.add(model);
            }
        }

        Collections.sort(eligibleModels);

        return List.copyOf(eligibleModels);
    }

    private static boolean isEligibleModel(Model model, Prompt prompt) {
        return isSatisfactoryModel(model, prompt) && isCapableModel(model, prompt);
    }

    private static boolean isSatisfactoryModel(Model model, Prompt prompt) {
        return model.contextWindowTokens() >= prompt.estimatedTokens()
                && model.costPerKToken().compareTo(prompt.maxCostPerKToken()) <= 0
                && model.latencyMillis() <= prompt.maxLatencyMillis();
    }

    private static boolean isCapableModel(Model model, Prompt prompt) {
        for (Capability capability : prompt.requiredCapabilities()) {
            if (!model.capabilities().contains(capability)) {
                return false;
            }
        }

        return true;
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
        Map<String, Integer> modelIdsToCapacity = new HashMap<>();
        for (Model model : fleet) {
            modelIdsToCapacity.put(model.id(), model.capacity());
        }

        double totalScore = 0;
        for (PromptToModelToScore pms : promptToModelToScores) {
            String promptId = pms.prompt().id();
            String modelId = pms.model().id();
            int remainingCapacity = modelIdsToCapacity.get(modelId);

            if (!assignedPromptToModel.containsKey(promptId) && remainingCapacity > 0) {
                assignedPromptToModel.put(promptId, modelId);
                modelIdsToCapacity.put(modelId, remainingCapacity - 1);
                totalScore += pms.score();
            }
        }

        for (Prompt prompt : prompts) {
            if (!assignedPromptToModel.containsKey(prompt.id())) {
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
            for (Model model : fleet) {
                if (isEligibleModel(model, prompt)) {
                    promptToModelToScores.add(
                            new PromptToModelToScore(model, prompt, strategy.score(model, prompt))
                    );
                }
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
        throw new UnsupportedOperationException("routeBatchOptimal method is not implemented");
    }

    @Override
    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit) {
        validateAnalyzeCapabilityGapsInput(prompts, limit);

        Map<Capability, Integer> capabilityGapsMap = new HashMap<>();
        Set<Capability> providedCapabilities = new HashSet<>();
        for (Model model : fleet) {
            providedCapabilities.addAll(model.capabilities());
        }

        fillCompatibilityGapsMap(prompts, providedCapabilities, capabilityGapsMap);

        List<CapabilityGap> capabilityGaps = createCapabilityGaps(capabilityGapsMap);

        int resultSize = Math.min(limit, capabilityGaps.size());

        return List.copyOf(capabilityGaps.subList(0, resultSize));
    }

    private void fillCompatibilityGapsMap(List<Prompt> prompts,
                                          Set<Capability> providedCapabilities,
                                          Map<Capability, Integer> capabilityGapsMap) {
        for (Prompt prompt : prompts) {
            Set<Capability> unlockedCapabilities
                    = findUnlockedCapabilitiesForPrompt(prompt, providedCapabilities);
            for (Capability capability : unlockedCapabilities) {
                capabilityGapsMap.putIfAbsent(capability, 0);
                capabilityGapsMap.put(capability, capabilityGapsMap.get(capability) + 1);
            }
        }
    }

    private Set<Capability> findUnlockedCapabilitiesForPrompt(Prompt prompt,
                                                              Set<Capability> providedCapabilities) {
        boolean isCurrentlyRoutable = false;
        Set<Capability> unlockedCapabilities = new HashSet<>();

        for (Model model : fleet) {
            if (!isSatisfactoryModel(model, prompt)) {
                continue;
            }

            MissingCapabilityResult missingCapabilityResult = findSingleMissingCapability(prompt, model);
            if (missingCapabilityResult.hasMultipleMissingCapabilities()) {
                continue;
            }

            Capability missingCapability = missingCapabilityResult.capability();
            if (missingCapability == null) {
                isCurrentlyRoutable = true;
                break;
            }
            if (!providedCapabilities.contains(missingCapability)) {
                unlockedCapabilities.add(missingCapability);
            }
        }

        if (isCurrentlyRoutable) {
            return Set.of();
        }

        return unlockedCapabilities;
    }

    private static MissingCapabilityResult findSingleMissingCapability(Prompt prompt, Model model) {
        Capability singleMissingCapability = null;
        for (Capability capability : prompt.requiredCapabilities()) {
            if (!model.capabilities().contains(capability)) {
                if (singleMissingCapability != null) {
                    return new MissingCapabilityResult(null, true);
                }

                singleMissingCapability = capability;
            }
        }

        return new MissingCapabilityResult(singleMissingCapability, false);
    }

    private static List<CapabilityGap> createCapabilityGaps(Map<Capability, Integer> capabilityGapsMap) {
        List<CapabilityGap> capabilityGaps = new ArrayList<>();
        for (Map.Entry<Capability, Integer> capabilityPair : capabilityGapsMap.entrySet()) {
            capabilityGaps.add(new CapabilityGap(capabilityPair.getKey(), capabilityPair.getValue()));
        }

        capabilityGaps.sort(new Comparator<CapabilityGap>() {
            @Override
            public int compare(CapabilityGap first, CapabilityGap second) {
                int result = Integer.compare(second.unlockedPromptCount(), first.unlockedPromptCount());
                if (result == 0) {
                    result = first.capability().compareTo(second.capability());
                }
                return result;
            }
        });
        return capabilityGaps;
    }

    private static void validateAnalyzeCapabilityGapsInput(List<Prompt> prompts, int limit) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts list cannot be null");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Prompts list cannot contain null");
            }
        }

        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
    }

    @Override
    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts) {
        validateObservedPrompts(observedPrompts);

        FleetModelStatistics modelStatistics = calculateFleetModelStatistics();
        int[] demandedCapabilityCounts = countDemandedCapabilities(observedPrompts);
        Model cheapestModel = modelStatistics.cheapestModel();
        String cheapestModelId = null;
        if (cheapestModel != null) {
            cheapestModelId = cheapestModel.id();
        }

        return new FleetStatistics(
                fleet.size(),
                mostFrequentCapability(modelStatistics.capabilityCounts()),
                mostFrequentCapability(demandedCapabilityCounts),
                cheapestModelId,
                modelStatistics.averageContextWindow());
    }

    private FleetModelStatistics calculateFleetModelStatistics() {
        int[] capabilityCounts = new int[Capability.values().length];
        Model cheapestModel = null;
        double totalContextWindow = 0;

        for (Model model : fleet) {
            totalContextWindow += model.contextWindowTokens();
            for (Capability capability : model.capabilities()) {
                capabilityCounts[capability.ordinal()]++;
            }

            if (isCheaperThan(model, cheapestModel)) {
                cheapestModel = model;
            }
        }

        double averageContextWindow = 0.0;
        if (!fleet.isEmpty()) {
            averageContextWindow = totalContextWindow / fleet.size();
        }

        return new FleetModelStatistics(capabilityCounts, cheapestModel, averageContextWindow);
    }

    private static boolean isCheaperThan(Model model, Model currentCheapest) {
        if (currentCheapest == null) {
            return true;
        }

        int costComparison = model.costPerKToken().compareTo(currentCheapest.costPerKToken());
        if (costComparison < 0) {
            return true;
        }
        if (costComparison > 0) {
            return false;
        }

        return model.id().compareTo(currentCheapest.id()) < 0;
    }

    private static int[] countDemandedCapabilities(List<Prompt> observedPrompts) {
        int[] capabilityCounts = new int[Capability.values().length];

        for (Prompt prompt : observedPrompts) {
            for (Capability capability : prompt.requiredCapabilities()) {
                capabilityCounts[capability.ordinal()]++;
            }
        }

        return capabilityCounts;
    }

    private static Capability mostFrequentCapability(int[] capabilityCounts) {
        Capability mostFrequent = null;
        int highestCount = 0;

        for (Capability capability : Capability.values()) {
            int count = capabilityCounts[capability.ordinal()];
            if (count > highestCount) {
                mostFrequent = capability;
                highestCount = count;
            }
        }

        return mostFrequent;
    }

    private static void validateObservedPrompts(List<Prompt> observedPrompts) {
        if (observedPrompts == null) {
            throw new IllegalArgumentException("Observed prompts list cannot be null");
        }
        for (Prompt prompt : observedPrompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Observed prompts list cannot contain null");
            }
        }
    }
}
