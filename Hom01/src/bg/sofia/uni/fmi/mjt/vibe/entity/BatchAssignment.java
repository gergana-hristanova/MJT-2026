package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;
import java.util.Map;

public record BatchAssignment(Map<String, String> promptToModel,
                              List<String> unassignedPromptIds,
                              double totalScore) {
}
