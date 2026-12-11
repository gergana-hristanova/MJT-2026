package bg.sofia.uni.fmi.mjt.vibe.entity;

public record FleetStatistics(int totalModels,
                              Capability mostCommonCapability,
                              Capability mostDemandedCapability,
                              String cheapestModelId,
                              double averageContextWindow) {

    // cheapestModelId, mostCommonCapability, and mostDemandedCapability are deliberately nullable
    public FleetStatistics {
        if (totalModels < 0) {
            throw new IllegalArgumentException("Total models cannot be negative");
        }

        if (cheapestModelId != null && cheapestModelId.isBlank()) {
            throw new IllegalArgumentException("Cheapest model id cannot be blank");
        }

        if (!Double.isFinite(averageContextWindow) || averageContextWindow < 0) {
            throw new IllegalArgumentException("Average context window must be finite and non-negative");
        }
    }
}
