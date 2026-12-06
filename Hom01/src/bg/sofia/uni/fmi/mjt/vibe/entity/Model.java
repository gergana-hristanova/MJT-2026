package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Model(String id, Set<Capability> capabilities, BigDecimal costPerKToken,
                    int latencyMillis, int contextWindowTokens,
                    double qualityScore, int capacity) {
}
