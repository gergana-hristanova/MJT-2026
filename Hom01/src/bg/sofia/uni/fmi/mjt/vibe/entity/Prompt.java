package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Prompt(String id, Set<Capability> requiredCapabilities,
                     int estimatedTokens, BigDecimal maxCostPerKToken,
                     int maxLatencyMillis) {
}
