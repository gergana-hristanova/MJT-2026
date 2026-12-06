package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;

public record RoutingResult(Prompt prompt, Model chosenModel,
                            double score, List<Model> alternatives) {
}
