package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public record BatchAssignment(Map<String, String> promptToModel,
                              List<String> unassignedPromptIds,
                              double totalScore) {

    // promptToModel and unassignedPromptIds can be deliberately empty
    public BatchAssignment {
        if (promptToModel == null) {
            throw new IllegalArgumentException("Prompt to model map cannot be null");
        }

        if (unassignedPromptIds == null) {
            throw new IllegalArgumentException("Unassigned prompt ids list cannot be null");
        }

        if (!Double.isFinite(totalScore) || totalScore < 0) {
            throw new IllegalArgumentException("Total score must be finite and non-negative");
        }

        for (Entry<String, String> assignment : promptToModel.entrySet()) {
            if (assignment.getKey() == null || assignment.getKey().isBlank()) {
                throw new IllegalArgumentException("Prompt ids cannot be null or blank");
            }
            if (assignment.getValue() == null || assignment.getValue().isBlank()) {
                throw new IllegalArgumentException("Model ids cannot be null or blank");
            }
        }
        
        for (String promptId : unassignedPromptIds) {
            if (promptId == null || promptId.isBlank()) {
                throw new IllegalArgumentException("Unassigned prompt ids cannot be null or blank");
            }
        }

        promptToModel = Map.copyOf(promptToModel);
        unassignedPromptIds = List.copyOf(unassignedPromptIds);
    }
}
