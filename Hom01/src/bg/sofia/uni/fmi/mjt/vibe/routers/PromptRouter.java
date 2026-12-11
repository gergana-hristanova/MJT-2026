package bg.sofia.uni.fmi.mjt.vibe.routers;

import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

public interface PromptRouter<P, O> {
    O route(P promptInput, ScoringStrategy strategy);
}
