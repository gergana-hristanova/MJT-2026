package bg.sofia.uni.fmi.mjt.vibe.analysis;

import bg.sofia.uni.fmi.mjt.vibe.ModelFleet;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CapabilityGapAnalyzerTest {
    @Test
    public void testAnalyzeThrowsWithNullPrompts() {
        CapabilityGapAnalyzer analyzer = createAnalyzer();

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(null, 1),
                "Expected analyze to reject a null prompts list");
    }

    @Test
    public void testAnalyzeThrowsWhenPromptsContainNull() {
        CapabilityGapAnalyzer analyzer = createAnalyzer();

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(Collections.singletonList(null), 1),
                "Expected analyze to reject prompts list with null element");
    }

    @Test
    public void testAnalyzeThrowsWithNonPositiveLimit() {
        CapabilityGapAnalyzer analyzer = createAnalyzer();

        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(List.of(), 0),
                "Expected analyze to reject a zero limit");
        assertThrows(IllegalArgumentException.class,
                () -> analyzer.analyze(List.of(), -1),
                "Expected analyze to reject a negative limit");
    }

    @Test
    public void testAnalyzeSortsGapsByCountThenCapabilityOrder() {
        CapabilityGapAnalyzer analyzer = createAnalyzer();
        List<Prompt> prompts = List.of(
                createPrompt("vision-1", Capability.VISION),
                createPrompt("vision-2", Capability.VISION),
                createPrompt("audio-1", Capability.AUDIO),
                createPrompt("audio-2", Capability.AUDIO),
                createPrompt("function-1", Capability.FUNCTION_CALLING),
                createPrompt("function-2", Capability.FUNCTION_CALLING),
                createPrompt("function-3", Capability.FUNCTION_CALLING));

        assertEquals(
                List.of(
                        new CapabilityGap(Capability.FUNCTION_CALLING, 3),
                        new CapabilityGap(Capability.VISION, 2),
                        new CapabilityGap(Capability.AUDIO, 2)),
                analyzer.analyze(prompts, 10),
                "Expected gaps to sort by count descending and enum declaration order");
    }

    @Test
    public void testAnalyzeReturnsOnlyTheHighestRankedGapsUpToLimit() {
        CapabilityGapAnalyzer analyzer = createAnalyzer();
        List<Prompt> prompts = List.of(
                createPrompt("vision-1", Capability.VISION),
                createPrompt("vision-2", Capability.VISION),
                createPrompt("audio-1", Capability.AUDIO),
                createPrompt("audio-2", Capability.AUDIO),
                createPrompt("function-1", Capability.FUNCTION_CALLING),
                createPrompt("function-2", Capability.FUNCTION_CALLING),
                createPrompt("function-3", Capability.FUNCTION_CALLING));

        assertEquals(
                List.of(
                        new CapabilityGap(Capability.FUNCTION_CALLING, 3),
                        new CapabilityGap(Capability.VISION, 2)),
                analyzer.analyze(prompts, 2),
                "Expected result to contain only the highest-ranked gaps");
    }

    private static CapabilityGapAnalyzer createAnalyzer() {
        ModelFleet modelFleet = new ModelFleet();
        modelFleet.register(new Model(
                "coding-model",
                Set.of(Capability.CODING),
                new BigDecimal("1"),
                100,
                5000,
                0.8,
                1));
        return new CapabilityGapAnalyzer(modelFleet);
    }

    private static Prompt createPrompt(String id, Capability requiredCapability) {
        return new Prompt(
                id,
                Set.of(requiredCapability),
                1000,
                new BigDecimal("5"),
                1000);
    }
}
