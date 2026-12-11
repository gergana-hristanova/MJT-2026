package bg.sofia.uni.fmi.mjt.vibe.routers;

import bg.sofia.uni.fmi.mjt.vibe.EligibilityPolicy;
import bg.sofia.uni.fmi.mjt.vibe.ModelFleet;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class SinglePromptRouter implements PromptRouter<Prompt, RoutingResult> {
    private final ModelFleet modelFleet;
    private final EligibilityPolicy eligibilityPolicy;

    record ScoredModel(Model model, double score) {
    }

    public SinglePromptRouter(ModelFleet modelFleet, EligibilityPolicy eligibilityPolicy) {
        this.modelFleet = modelFleet;
        this.eligibilityPolicy = eligibilityPolicy;
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<ScoredModel> scoredModels = new ArrayList<>();
        for (Model model : modelFleet.copyOfModels()) {
            if (eligibilityPolicy.isEligible(model, prompt)) {
                scoredModels.add(new ScoredModel(model, strategy.score(model, prompt)));
            }
        }

        if (scoredModels.isEmpty()) {
            throw new NoEligibleModelException("No registered models satisfy prompt constraints");
        }

        rank(scoredModels);

        ScoredModel chosen = scoredModels.getFirst();
        List<Model> alternatives = new ArrayList<>();
        for (int i = 1; i < scoredModels.size(); i++) {
            alternatives.add(scoredModels.get(i).model());
        }

        return new RoutingResult(prompt, chosen.model(), chosen.score(), alternatives);
    }

    public List<Model> findEligibleModels(Prompt prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        List<Model> eligibleModels = new ArrayList<>();
        for (Model model : modelFleet.copyOfModels()) {
            if (eligibilityPolicy.isEligible(model, prompt)) {
                eligibleModels.add(model);
            }
        }

        Collections.sort(eligibleModels);
        return List.copyOf(eligibleModels);
    }

    private static void rank(List<ScoredModel> scoredModels) {
        // not using lambda since it is not allowed
        scoredModels.sort(new Comparator<>() {
            @Override
            public int compare(ScoredModel first, ScoredModel second) {
                int result = Double.compare(second.score(), first.score());
                if (result == 0) {
                    result = first.model().compareTo(second.model());
                }
                return result;
            }
        });
    }
}
