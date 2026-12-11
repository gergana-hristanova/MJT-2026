package bg.sofia.uni.fmi.mjt.vibe.analysis;

import bg.sofia.uni.fmi.mjt.vibe.EligibilityPolicy;
import bg.sofia.uni.fmi.mjt.vibe.ModelFleet;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CapabilityGapAnalyzer {
    private final ModelFleet modelFleet;
    private final EligibilityPolicy eligibilityPolicy;

    public CapabilityGapAnalyzer(ModelFleet modelFleet, EligibilityPolicy eligibilityPolicy) {
        this.modelFleet = modelFleet;
        this.eligibilityPolicy = eligibilityPolicy;
    }

    public List<CapabilityGap> analyze(List<Prompt> prompts, int limit) {
        validateInput(prompts, limit);

        List<Model> models = modelFleet.copyOfModels();
        Set<Capability> providedCapabilities = new HashSet<>();
        for (Model model : models) {
            providedCapabilities.addAll(model.capabilities());
        }

        Map<Capability, Integer> unlockedCounts = new HashMap<>();
        for (Prompt prompt : prompts) {
            Set<Capability> unlockedCapabilities =
                    findUnlockedCapabilities(prompt, models, providedCapabilities);
            for (Capability capability : unlockedCapabilities) {
                unlockedCounts.putIfAbsent(capability, 0);
                unlockedCounts.put(capability, unlockedCounts.get(capability) + 1);
            }
        }

        List<CapabilityGap> gaps = findCompatibilityGaps(unlockedCounts);

        return List.copyOf(gaps.subList(0, Math.min(limit, gaps.size())));
    }

    private static List<CapabilityGap> findCompatibilityGaps(Map<Capability, Integer> unlockedCounts) {
        List<CapabilityGap> gaps = new ArrayList<>();
        for (Map.Entry<Capability, Integer> entry : unlockedCounts.entrySet()) {
            gaps.add(new CapabilityGap(entry.getKey(), entry.getValue()));
        }

        // not using lambda since it is not allowed
        gaps.sort(new Comparator<>() {
            @Override
            public int compare(CapabilityGap first, CapabilityGap second) {
                int result = Integer.compare(second.unlockedPromptCount(), first.unlockedPromptCount());
                if (result == 0) {
                    result = first.capability().compareTo(second.capability());
                }
                return result;
            }
        });
        return gaps;
    }

    private Set<Capability> findUnlockedCapabilities(Prompt prompt,
                                                     List<Model> models,
                                                     Set<Capability> providedCapabilities) {
        Set<Capability> unlockedCapabilities = new HashSet<>();
        boolean currentlyRoutable = false;

        for (Model model : models) {
            if (!eligibilityPolicy.satisfiesNonCapabilityConstraints(model, prompt)) {
                continue;
            }

            MissingCapabilityResult result = findSingleMissingCapability(prompt, model);
            if (result.hasMultipleMissingCapabilities()) {
                continue;
            }

            Capability missingCapability = result.capability();
            if (missingCapability == null) {
                currentlyRoutable = true;
                break;
            }
            if (!providedCapabilities.contains(missingCapability)) {
                unlockedCapabilities.add(missingCapability);
            }
        }

        if (currentlyRoutable) {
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

    private static void validateInput(List<Prompt> prompts, int limit) {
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

    private record MissingCapabilityResult(Capability capability, boolean hasMultipleMissingCapabilities) {
    }
}
