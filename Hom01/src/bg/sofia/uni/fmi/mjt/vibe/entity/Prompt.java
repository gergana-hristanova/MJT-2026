package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Prompt(String id,
                     Set<Capability> requiredCapabilities,
                     int estimatedTokens,
                     BigDecimal maxCostPerKToken,
                     int maxLatencyMillis)
        implements Comparable<Prompt> {

    public Prompt {
        if (id == null) {
            throw new IllegalArgumentException("Prompt id cannot be null");
        }

        if (id.isBlank()) {
            throw new IllegalArgumentException("Prompt id cannot be blank");
        }

        if (requiredCapabilities == null) {
            throw new IllegalArgumentException("Required capabilities set cannot be null");
        }

        if (requiredCapabilities.isEmpty()) {
            throw new IllegalArgumentException("Required capabilities set cannot be empty");
        }
        for (Capability capability : requiredCapabilities) {
            if (capability == null) {
                throw new IllegalArgumentException("Required capabilities cannot contain null");
            }
        }

        if (estimatedTokens <= 0) {
            throw new IllegalArgumentException("Estimated tokens must be positive");
        }

        if (maxCostPerKToken == null) {
            throw new IllegalArgumentException("Max cost per k token cannot be null");
        }

        if (maxCostPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Max cost per k token cannot be negative");
        }

        if (maxLatencyMillis < 0) {
            throw new IllegalArgumentException("Max latency millis cannot be negative");
        }

        requiredCapabilities = Set.copyOf(requiredCapabilities);
    }

    @Override
    public int compareTo(Prompt other) {
        return id.compareTo(other.id);
    }
}
