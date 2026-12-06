package bg.sofia.uni.fmi.mjt.vibe.entity;

public record FleetStatistics(int totalModels, Capability mostCommonCapability, Capability mostDemandedCapability,
                              String cheapestModelId, double averageContextWindow) {
}
