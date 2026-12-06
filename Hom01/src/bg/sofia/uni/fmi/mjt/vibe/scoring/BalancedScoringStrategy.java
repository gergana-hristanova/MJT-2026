package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class BalancedScoringStrategy implements ScoringStrategy {
    @Override
    public double score(Model model, Prompt prompt) {
        return 0;
    }
}
