package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RoutingResultTest {
    private final Prompt prompt = new Prompt(
            "p1",
            Set.of(Capability.CODING),
            1000,
            new BigDecimal("2"),
            1000);

    private final Model chosenModel = new Model(
            "atlas",
            Set.of(Capability.CODING),
            new BigDecimal("1"),
            500,
            10000,
            0.9,
            1);

    private final Model alternativeModel = new Model(
            "bolt",
            Set.of(Capability.CODING),
            new BigDecimal("1.5"),
            300,
            10000,
            0.8,
            1);

    @Test
    public void testConstructorAllowsEmptyAlternativesAndBoundaryScores() {
        RoutingResult zeroScoreResult = new RoutingResult(prompt, chosenModel, 0.0, List.of());
        RoutingResult maximumScoreResult = new RoutingResult(prompt, chosenModel, 1.0, List.of());

        assertEquals(0.0, zeroScoreResult.score(), 1e-10,
                "Expected score zero to be valid");
        assertEquals(1.0, maximumScoreResult.score(), 1e-10,
                "Expected score one to be valid");
        assertEquals(List.of(), zeroScoreResult.alternatives(),
                "Expected an empty alternatives list to be valid");
    }

    @Test
    public void testConstructorThrowsWithNullPromptModelOrAlternatives() {
        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(null, chosenModel, 0.5, List.of()),
                "Expected constructor to reject a null prompt");
        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(prompt, null, 0.5, List.of()),
                "Expected constructor to reject a null chosen model");
        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(prompt, chosenModel, 0.5, null),
                "Expected constructor to reject null alternatives");
    }

    @Test
    public void testConstructorThrowsWithScoreOutsideValidRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(prompt, chosenModel, -0.1, List.of()),
                "Expected constructor to reject negative scores");
        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(prompt, chosenModel, 1.1, List.of()),
                "Expected constructor to reject scores above one");
        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(prompt, chosenModel, Double.NaN, List.of()),
                "Expected constructor to reject NaN scores");
        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(prompt, chosenModel, Double.POSITIVE_INFINITY, List.of()),
                "Expected constructor to reject infinite scores");
    }

    @Test
    public void testConstructorThrowsWhenAlternativesContainNull() {
        List<Model> alternatives = new ArrayList<>();
        alternatives.add(null);

        assertThrows(IllegalArgumentException.class,
                () -> new RoutingResult(prompt, chosenModel, 0.5, alternatives),
                "Expected constructor to reject alternatives with null element");
    }

    @Test
    public void testAlternativesAreDefensivelyCopiedAndUnmodifiable() {
        List<Model> mutableAlternatives = new ArrayList<>();
        mutableAlternatives.add(alternativeModel);
        RoutingResult result = new RoutingResult(prompt, chosenModel, 0.5, mutableAlternatives);
        mutableAlternatives.clear();

        assertEquals(List.of(alternativeModel), result.alternatives(),
                "Expected changes to the original list not to affect the result");
        assertThrows(UnsupportedOperationException.class,
                () -> result.alternatives().add(chosenModel),
                "Expected alternatives to be unmodifiable");
    }
}
