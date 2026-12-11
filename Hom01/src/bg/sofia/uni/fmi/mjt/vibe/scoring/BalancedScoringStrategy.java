package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class BalancedScoringStrategy implements ScoringStrategy {
    private final ScoringStrategy cheapestScoringStrategy = new CheapestScoringStrategy();
    private final ScoringStrategy fastestScoringStrategy = new FastestScoringStrategy();

    private static final double COST_SCORE_WEIGHT = 0.3;
    private static final double SPEED_SCORE_WEIGHT = 0.2;
    private static final double QUALITY_SCORE_WEIGHT = 0.3;
    private static final double HEADROOM_SCORE_WEIGHT = 0.2;

    @Override
    public double score(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        double costScore = cheapestScoringStrategy.score(model, prompt);
        double speedScore = fastestScoringStrategy.score(model, prompt);
        double qualityScore = model.qualityScore();

        double headroomScore = Math.min(
                1.0,
                (double) model.contextWindowTokens() / (2.0 * prompt.estimatedTokens())
        );

        return COST_SCORE_WEIGHT * costScore
                + SPEED_SCORE_WEIGHT * speedScore
                + QUALITY_SCORE_WEIGHT * qualityScore
                + HEADROOM_SCORE_WEIGHT * headroomScore;
    }
}
