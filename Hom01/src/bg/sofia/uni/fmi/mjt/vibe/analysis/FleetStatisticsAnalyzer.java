package bg.sofia.uni.fmi.mjt.vibe.analysis;

import bg.sofia.uni.fmi.mjt.vibe.ModelFleet;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import java.util.List;

public final class FleetStatisticsAnalyzer {
    private final ModelFleet modelFleet;

    private record ModelStatistics(Capability mostCommonCapability,
                                   String cheapestModelId,
                                   double averageContextWindow) {
    }

    public FleetStatisticsAnalyzer(ModelFleet modelFleet) {
        this.modelFleet = modelFleet;
    }

    public FleetStatistics analyze(List<Prompt> observedPrompts) {
        validateObservedPrompts(observedPrompts);
        List<Model> models = modelFleet.copyOfModels();
        ModelStatistics modelStatistics = calculateModelStatistics(models);
        int[] demandedCapabilityCounts = countDemandedCapabilities(observedPrompts);

        return new FleetStatistics(
                models.size(),
                modelStatistics.mostCommonCapability(),
                mostFrequentCapability(demandedCapabilityCounts),
                modelStatistics.cheapestModelId(),
                modelStatistics.averageContextWindow());
    }

    private static ModelStatistics calculateModelStatistics(List<Model> models) {
        int[] providedCapabilityCounts = new int[Capability.values().length];
        Model cheapestModel = null;
        double totalContextWindow = 0;

        for (Model model : models) {
            totalContextWindow += model.contextWindowTokens();
            for (Capability capability : model.capabilities()) {
                providedCapabilityCounts[capability.ordinal()]++;
            }

            if (isCheaperThan(model, cheapestModel)) {
                cheapestModel = model;
            }
        }

        double averageContextWindow = models.isEmpty() ? 0.0 : totalContextWindow / models.size();
        String cheapestModelId = cheapestModel == null ? null : cheapestModel.id();
        return new ModelStatistics(
                mostFrequentCapability(providedCapabilityCounts),
                cheapestModelId,
                averageContextWindow);
    }

    private static int[] countDemandedCapabilities(List<Prompt> observedPrompts) {
        int[] demandedCapabilityCounts = new int[Capability.values().length];
        for (Prompt prompt : observedPrompts) {
            for (Capability capability : prompt.requiredCapabilities()) {
                demandedCapabilityCounts[capability.ordinal()]++;
            }
        }
        return demandedCapabilityCounts;
    }

    private static boolean isCheaperThan(Model model, Model currentCheapest) {
        if (currentCheapest == null) {
            return true;
        }

        int costComparison = model.costPerKToken().compareTo(currentCheapest.costPerKToken());
        if (costComparison != 0) {
            return costComparison < 0;
        }

        return model.id().compareTo(currentCheapest.id()) < 0;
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
