package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public final class EligibilityPolicy {
    private EligibilityPolicy() {
    }

    public static boolean isEligible(Model model, Prompt prompt) {
        return satisfiesNonCapabilityConstraints(model, prompt)
                && hasRequiredCapabilities(model, prompt);
    }

    public static boolean satisfiesNonCapabilityConstraints(Model model, Prompt prompt) {
        return model.contextWindowTokens() >= prompt.estimatedTokens()
                && model.costPerKToken().compareTo(prompt.maxCostPerKToken()) <= 0
                && model.latencyMillis() <= prompt.maxLatencyMillis();
    }

    public static boolean hasRequiredCapabilities(Model model, Prompt prompt) {
        for (Capability capability : prompt.requiredCapabilities()) {
            if (!model.capabilities().contains(capability)) {
                return false;
            }
        }

        return true;
    }
}
