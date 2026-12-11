package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class FastestScoringStrategy implements ScoringStrategy {
    private static final int MILLIS_PER_SECOND = 1000;

    @Override
    public double score(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        return 1 / (1 + model.latencyMillis() * 1.0 / MILLIS_PER_SECOND);
    }
}
