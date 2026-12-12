package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class PromptTest {
    private final Set<Capability> requiredCapabilities =
            Set.of(Capability.CODING, Capability.REASONING);
    private final Prompt prompt = createPrompt(
            "p1",
            requiredCapabilities,
            40000,
            new BigDecimal("5"),
            3000);

    @Test
    public void testConstructorThrowsWithInvalidIdOrCapabilities() {
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt(null, requiredCapabilities, 40000, new BigDecimal("5"), 3000),
                "Expected constructor to reject a null id");
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt(" ", requiredCapabilities, 40000, new BigDecimal("5"), 3000),
                "Expected constructor to reject a blank id");
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt("p1", null, 40000, new BigDecimal("5"), 3000),
                "Expected constructor to reject null required capabilities");
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt("p1", Set.of(), 40000, new BigDecimal("5"), 3000),
                "Expected constructor to reject empty required capabilities");

        Set<Capability> capabilitiesWithNull = new HashSet<>();
        capabilitiesWithNull.add(Capability.CODING);
        capabilitiesWithNull.add(null);
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt("p1", capabilitiesWithNull, 40000, new BigDecimal("5"), 3000),
                "Expected constructor to reject capability entries with null");
    }

    @Test
    public void testConstructorThrowsWithInvalidNumericValues() {
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt("p1", requiredCapabilities, 0, new BigDecimal("5"), 3000),
                "Expected constructor to reject non-positive estimated tokens");
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt("p1", requiredCapabilities, 40000, null, 3000),
                "Expected constructor to reject null maximum cost");
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt("p1", requiredCapabilities, 40000, new BigDecimal("-1"), 3000),
                "Expected constructor to reject negative maximum cost");
        assertThrows(IllegalArgumentException.class,
                () -> createPrompt("p1", requiredCapabilities, 40000, new BigDecimal("5"), -1),
                "Expected constructor to reject negative maximum latency");
    }

    @Test
    public void testConstructorAcceptsInclusiveNumericBoundaries() {
        Prompt boundaryPrompt = createPrompt(
                "boundary",
                Set.of(Capability.CODING),
                1,
                new BigDecimal("0"),
                0);

        assertEquals(1, boundaryPrompt.estimatedTokens(),
                "Expected one estimated token to be valid");
        assertEquals(0, boundaryPrompt.maxLatencyMillis(),
                "Expected zero maximum latency to be valid");
    }

    @Test
    public void testRequiredCapabilitiesAreDefensivelyCopiedAndUnmodifiable() {
        Set<Capability> mutableCapabilities = new HashSet<>();
        mutableCapabilities.add(Capability.CODING);
        Prompt promptWithMutableCapabilities = createPrompt(
                "mutable",
                mutableCapabilities,
                1000,
                new BigDecimal("1"),
                1000);
        mutableCapabilities.add(Capability.VISION);

        assertEquals(Set.of(Capability.CODING), promptWithMutableCapabilities.requiredCapabilities(),
                "Expected changes to the original set not to affect the prompt");
        assertThrows(UnsupportedOperationException.class,
                () -> promptWithMutableCapabilities.requiredCapabilities().add(Capability.AUDIO),
                "Expected required capabilities to be unmodifiable");
    }

    @Test
    public void testCompareToUsesPromptId() {
        Prompt sameIdPrompt = createPrompt(
                prompt.id(),
                Set.of(Capability.VISION),
                1000,
                new BigDecimal("1"),
                1000);
        Prompt earlierIdPrompt = createPrompt(
                "a-prompt",
                requiredCapabilities,
                40000,
                new BigDecimal("5"),
                3000);

        assertEquals(0, prompt.compareTo(sameIdPrompt),
                "Expected prompts with the same id to compare as equal");
        assertTrue(prompt.compareTo(earlierIdPrompt) > 0,
                "Expected prompts to be ordered alphabetically by id");
    }

    private static Prompt createPrompt(String id,
                                       Set<Capability> requiredCapabilities,
                                       int estimatedTokens,
                                       BigDecimal maxCostPerKToken,
                                       int maxLatencyMillis) {
        return new Prompt(id, requiredCapabilities, estimatedTokens, maxCostPerKToken, maxLatencyMillis);
    }
}
