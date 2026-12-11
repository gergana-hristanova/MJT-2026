package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class CheapestScoringStrategy implements ScoringStrategy {
    @Override
    public double score(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        return 1 / (1 + model.costPerKToken().doubleValue());
    }
}
