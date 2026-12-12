package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Model(String id,
                    Set<Capability> capabilities,
                    BigDecimal costPerKToken,
                    int latencyMillis,
                    int contextWindowTokens,
                    double qualityScore,
                    int capacity)
        implements Comparable<Model> {

    public Model {
        if (id == null) {
            throw new IllegalArgumentException("Model id cannot be null");
        }

        if (id.isBlank()) {
            throw new IllegalArgumentException("Model id cannot be blank");
        }

        if (capabilities == null) {
            throw new IllegalArgumentException("Model capabilities set cannot be null");
        }

        if (capabilities.isEmpty()) {
            throw new IllegalArgumentException("Model capabilities set cannot be empty");
        }
        for (Capability capability : capabilities) {
            if (capability == null) {
                throw new IllegalArgumentException("Model capabilities cannot contain null");
            }
        }

        if (costPerKToken == null) {
            throw new IllegalArgumentException("Cost per K token cannot be null");
        }

        if (costPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost per K token cannot be negative");
        }

        if (latencyMillis < 0) {
            throw new IllegalArgumentException("Latency millis cannot be negative");
        }

        if (contextWindowTokens <= 0) {
            throw new IllegalArgumentException("Context window tokens cannot be zero or negative");
        }

        if (!(0 <= qualityScore && qualityScore <= 1)) {
            throw new IllegalArgumentException("Quality score must be between 0 and 1");
        }

        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity cannot be less than 1");
        }

        capabilities = Set.copyOf(capabilities);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Model other = (Model) o;

        return id.equals(other.id);
    }

    @Override
    public int compareTo(Model other) {
        return id.compareTo(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
