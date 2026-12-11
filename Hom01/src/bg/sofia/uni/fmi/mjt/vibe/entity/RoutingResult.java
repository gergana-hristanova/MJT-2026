package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;

public record RoutingResult(Prompt prompt,
                            Model chosenModel,
                            double score,
                            List<Model> alternatives) {

    // alternatives can be deliberately empty
    public RoutingResult {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (chosenModel == null) {
            throw new IllegalArgumentException("Chosen model cannot be null");
        }

        if (!Double.isFinite(score) || score < 0 || score > 1) {
            throw new IllegalArgumentException("Score must be between 0 and 1");
        }

        if (alternatives == null) {
            throw new IllegalArgumentException("Alternative models list cannot be null");
        }
        
        for (Model alternative : alternatives) {
            if (alternative == null) {
                throw new IllegalArgumentException("Alternative models cannot contain null");
            }
        }

        alternatives = List.copyOf(alternatives);
    }
}
